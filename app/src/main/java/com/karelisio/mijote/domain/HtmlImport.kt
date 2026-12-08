package com.karelisio.mijote.domain

import org.jsoup.Jsoup

/* HTML page → ImportedRecipe, as v1 (tag v1.2.0) `src/import/html/index.ts`. */

/** Fills blanks in `primary` from `fallback`; `primary`'s own non-empty values always win. */
fun mergeImported(primary: ImportedRecipe, fallback: ImportedRecipe) = ImportedRecipe(
    title = primary.title.ifEmpty { fallback.title },
    imageUrl = primary.imageUrl ?: fallback.imageUrl,
    servings = primary.servings ?: fallback.servings,
    prepMinutes = primary.prepMinutes ?: fallback.prepMinutes,
    cookMinutes = primary.cookMinutes ?: fallback.cookMinutes,
    category = primary.category ?: fallback.category,
    tags = primary.tags.ifEmpty { fallback.tags },
    sourceUrl = primary.sourceUrl ?: fallback.sourceUrl,
    sections = primary.sections.ifEmpty { fallback.sections },
    steps = primary.steps.ifEmpty { fallback.steps },
    notes = primary.notes.ifEmpty { fallback.notes },
)

/** Parses a recipe out of an HTML page: JSON-LD, then microdata, then site heuristics. */
fun parseRecipeHtml(html: String, url: String): ImportedRecipe? {
    val doc = Jsoup.parse(html)
    val jsonld = extractJsonLd(doc, url)
    var result = jsonld ?: extractMicrodata(doc, url) ?: extractHeuristics(doc, url) ?: return null

    if (result.imageUrl.isNullOrEmpty()) {
        val content = doc.metaProperty("og:image")
        if (content.isNotEmpty()) result = result.copy(imageUrl = resolveUrl(content, url))
    }

    // JSON-LD sometimes omits ingredients or instructions; the heuristics extractor reads the
    // same markup a person would, so use it to fill whatever is still missing.
    if (jsonld != null && (result.sections.isEmpty() || result.steps.isEmpty())) {
        extractHeuristics(doc, url)?.let { result = mergeImported(result, it) }
    }
    return result
}
