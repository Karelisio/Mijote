package com.karelisio.mijote.domain

import org.jsoup.nodes.Document
import org.jsoup.nodes.Element

/* Site selectors (Marmiton, 750g, CuisineAZ) and a generic heading/list walk, as v1 (tag v1.2.0) `src/import/html/heuristics.ts`. */

private fun textsOf(els: List<Element>): List<String> = els.map { cleanText(it.textContent()) }.filter { it.isNotEmpty() }

private fun extractTitle(doc: Document): String {
    doc.metaProperty("og:title").takeIf { it.isNotEmpty() }?.let { return cleanText(it) }
    doc.selectFirst("h1")?.let { h1 -> cleanText(h1.textContent()).takeIf { it.isNotEmpty() }?.let { return it } }
    return doc.selectFirst("title")?.let { cleanText(it.textContent()) }.orEmpty()
}

private fun extractOgImage(doc: Document, url: String): String? =
    doc.metaProperty("og:image").takeIf { it.isNotEmpty() }?.let { resolveUrl(it, url) }

private fun recipeOf(doc: Document, url: String, lines: List<String>, steps: List<String>): ImportedRecipe? {
    if (lines.isEmpty() && steps.isEmpty()) return null
    val sections = if (lines.isNotEmpty()) listOf(ImportedSection("", lines)) else emptyList()
    return ImportedRecipe(extractTitle(doc), extractOgImage(doc, url), sourceUrl = url, sections = sections, steps = steps)
}

private fun extractMarmiton(doc: Document, url: String): ImportedRecipe? {
    val lines = doc.select(".card-ingredient").mapNotNull { card ->
        listOf(".card-ingredient-quantity", ".ingredient-name", ".ingredient-complement")
            .map { sel -> card.select(sel).firstOrNull { it !== card }?.let { cleanText(it.textContent()) }.orEmpty() }
            .filter { it.isNotEmpty() }
            .takeIf { it.isNotEmpty() }
            ?.joinToString(" ")
    }
    val steps = textsOf(doc.select(".recipe-step-list__container")).ifEmpty { textsOf(doc.select(".recipe-step-list p")) }
    return recipeOf(doc, url, lines, steps)
}

private fun extract750g(doc: Document, url: String): ImportedRecipe? =
    recipeOf(doc, url, textsOf(doc.select(".recipe-ingredients-item")), textsOf(doc.select(".recipe-steps-item")))

private fun extractCuisineAz(doc: Document, url: String): ImportedRecipe? {
    val lines = textsOf(doc.select("#ingredients li")).ifEmpty { textsOf(doc.select(".borderingredient")) }
    val steps = textsOf(doc.select("#preparation p")).ifEmpty { textsOf(doc.select(".preparation p")) }
    return recipeOf(doc, url, lines, steps)
}

private val ING_HEADING_RE = jsRegex("""ingr[ée]dients?""", ignoreCase = true)
// "Préparation", "Mode de préparation", "Étapes", "Réalisation"… (not "Temps de préparation": TIME_RE).
private val STEPS_HEADING_RE =
    jsRegex("""pr[ée]parations?|instructions?|[ée]tapes?|m[ée]thode|method|directions?|r[ée]alisation""", ignoreCase = true)
private val TIME_RE = jsRegex("""\b(?:temps|time|dur[ée]e)\b""", ignoreCase = true)
private val SUBSECTION_RE = jsRegex("""^(?:pour\s+(?:la|le|les|l['’])|for\s+the)\b|:$""", ignoreCase = true)
private val HEADING_TAG_RE = Regex("h([1-6])")
private val SENTENCE_END_RE = jsRegex("""[.!?]$""")

/** Parts of a page that are never the recipe: menus, sidebars, footers, comments, forms, sharing. */
private fun isNotContent(el: Element): Boolean {
    if (el.normalName() in setOf("nav", "aside", "footer", "form")) return true
    if (el.attr("role") in setOf("navigation", "complementary", "contentinfo")) return true
    if (el.hasAttr("id") && "comment" in el.attr("id").lowercase()) return true
    val cls = el.attr("class").lowercase()
    return el.hasAttr("class") && listOf("comment", "newsletter", "related", "share").any { it in cls }
}

/**
 * Heading level: h1–h6, then 7 for "p.title" and a short bold label alone in its paragraph
 * ("<p><strong>Préparation</strong></p>"). Bold words inside a sentence are not headings.
 */
private fun headingLevel(el: Element): Int? {
    val tag = el.normalName()
    HEADING_TAG_RE.matchEntire(tag)?.let { return it.groupValues[1].toInt() }
    if (tag == "p" && "title" in el.classNames()) return 7
    val block = when (tag) {
        "p" -> el
        "strong", "b" -> el.parent()
        else -> null
    }
    val bold = if (tag == "p") el.children().firstOrNull { it.normalName() == "strong" || it.normalName() == "b" } else el
    if (block == null || bold == null) return null
    val text = cleanText(bold.textContent())
    // A short label, not a whole bold sentence ("Ne pas trop cuire.").
    if (text.isEmpty() || text.length > 60 || SENTENCE_END_RE.containsMatchIn(text)) return null
    return if (text == cleanText(block.textContent())) 7 else null
}

private fun isStepsHeading(text: String) =
    STEPS_HEADING_RE.containsMatchIn(text) && !TIME_RE.containsMatchIn(text) && text.length <= 60

private fun isIngredientsHeading(text: String) =
    ING_HEADING_RE.containsMatchIn(text) && !TIME_RE.containsMatchIn(text) && text.length <= 60

private fun isIngredientsHeadingEl(el: Element) = headingLevel(el) != null && isIngredientsHeading(cleanText(el.textContent()))

private val HEADING_CANDIDATES = setOf("h1", "h2", "h3", "h4", "h5", "h6", "p", "strong", "b")

private fun ingredientsAnchor(root: Element): Element? =
    root.descendants { it.normalName() in HEADING_CANDIDATES }.firstOrNull { isIngredientsHeadingEl(it) }

/** The part of the page holding the recipe: the innermost article/main containing an ingredients heading, else the body. */
private fun contentRoot(doc: Document): Element {
    val body = doc.body()
    val candidates = body.descendants { it.normalName() == "article" || it.normalName() == "main" || it.attr("role") == "main" }
        .filter { ingredientsAnchor(it) != null }
    return candidates.firstOrNull { c -> candidates.none { o -> o !== c && c.containsNode(o) } } ?: body
}

/**
 * Generic fallback: walks the main content in document order, tracking headings → lists and
 * paragraphs. A section ends at the next heading of the same or a higher level, and what is
 * inside a list already read is not read again.
 */
private fun extractGeneric(doc: Document, url: String): ImportedRecipe? {
    val root = contentRoot(doc)
    var mode = "none"
    var modeLevel = 7
    var currentSectionName = ""
    val sections = mutableListOf<ImportedSection>()
    val steps = mutableListOf<String>()
    val done = mutableListOf<Element>()

    // A region holding the recipe itself (e.g. an ASP.NET page-wide <form>) is never skipped.
    val anchor = ingredientsAnchor(root)
    fun excluded(el: Element): Boolean {
        val region = el.closestMatching(::isNotContent) ?: return false
        return root.containsNode(region) && !(anchor != null && region.containsNode(anchor))
    }

    for (el in root.descendants()) {
        if (done.any { it.containsNode(el) } || excluded(el)) continue
        val tag = el.normalName()

        val level = headingLevel(el)
        if (level != null) {
            done.add(el)
            val text = cleanText(el.textContent())
            when {
                isIngredientsHeading(text) -> {
                    // A nested heading of the same kind ("Étape 1" under "Préparation") keeps the outer level.
                    modeLevel = if (mode == "ingredients") minOf(modeLevel, level) else level
                    mode = "ingredients"
                    currentSectionName = ""
                }
                isStepsHeading(text) -> {
                    modeLevel = if (mode == "steps") minOf(modeLevel, level) else level
                    mode = "steps"
                }
                mode == "ingredients" && (level > modeLevel || SUBSECTION_RE.containsMatchIn(text)) -> {
                    if (text.isNotEmpty() && text.length <= 50) currentSectionName = cleanSectionName(text)
                }
                mode != "none" && level <= modeLevel -> mode = "none" // next part of the page (comments, "you may also like"…)
            }
            continue
        }

        if ((tag == "ul" || tag == "ol") && mode != "none") {
            val liTexts = textsOf(el.children().filter { it.normalName() == "li" })
            if (liTexts.isEmpty()) continue
            done.add(el)
            if (mode == "ingredients") addToSection(sections, currentSectionName, liTexts) else steps += liTexts
            continue
        }

        if (tag == "p" && mode == "steps") cleanText(el.textContent()).takeIf { it.isNotEmpty() }?.let { steps += it }
    }

    if (sections.isEmpty() && steps.isEmpty()) return null
    return ImportedRecipe(extractTitle(doc), extractOgImage(doc, url), sourceUrl = url, sections = sections, steps = steps)
}

/** Site-specific selectors for known FR recipe sites, falling back to a generic heading/list walk. */
fun extractHeuristics(doc: Document, url: String): ImportedRecipe? {
    val host = hostOf(url)
    val site = when {
        "marmiton.org" in host -> extractMarmiton(doc, url)
        "750g.com" in host -> extract750g(doc, url)
        "cuisineaz.com" in host -> extractCuisineAz(doc, url)
        else -> null
    }
    return site ?: extractGeneric(doc, url)
}
