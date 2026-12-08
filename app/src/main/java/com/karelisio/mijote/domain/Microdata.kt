package com.karelisio.mijote.domain

import org.jsoup.nodes.Document
import org.jsoup.nodes.Element

/* schema.org Recipe in microdata (`itemscope`/`itemtype`/`itemprop`), as v1 (tag v1.2.0) `src/import/html/microdata.ts`. */

/** True when `el`'s nearest ancestor itemscope (below `root`) is `root` itself, not a nested scope. */
private fun belongsToScope(el: Element, root: Element): Boolean {
    var cur = el.parent()
    while (cur != null && cur !== root) {
        if (cur.hasAttr("itemscope")) return false
        cur = cur.parent()
    }
    return cur === root
}

private fun getProp(root: Element, name: String): List<Element> =
    root.descendants { it.hasWord("itemprop", name) && belongsToScope(it, root) }

/** Value of a microdata property element, per the usual `content`/`src`/`href`/`datetime` rules. */
private fun propValue(el: Element): String {
    val tag = el.normalName()
    return when {
        el.hasAttr("content") -> el.attr("content")
        tag == "img" || tag == "source" -> el.attr("src")
        tag == "a" || tag == "link" -> el.attr("href")
        tag == "time" && el.hasAttr("datetime") -> el.attr("datetime")
        else -> cleanText(el.textContent())
    }
}

private val DIGITS_RE = jsRegex("""(\d+)""")

/** Instructions may hold li/p children directly, or itemListElement/HowToStep sub-items. */
private fun extractSteps(instructionEls: List<Element>): List<String> {
    val steps = mutableListOf<String>()
    for (el in instructionEls) {
        val stepNodes = el.descendants { it.hasWord("itemprop", "itemListElement") || "HowToStep" in it.attr("itemtype") }
        if (stepNodes.isNotEmpty()) {
            for (node in stepNodes) {
                val textEl = node.descendants { it.hasWord("itemprop", "text") }.firstOrNull() ?: node
                propValue(textEl).takeIf { it.isNotEmpty() }?.let { steps += it }
            }
            continue
        }
        val blocks = el.descendants { it.normalName() == "li" }.ifEmpty { el.descendants { it.normalName() == "p" } }
        if (blocks.isNotEmpty()) {
            for (b in blocks) cleanText(b.textContent()).takeIf { it.isNotEmpty() }?.let { steps += it }
            continue
        }
        propValue(el).takeIf { it.isNotEmpty() }?.let { steps += it }
    }
    return steps
}

/** Extracts a Recipe from schema.org microdata. */
fun extractMicrodata(doc: Document, url: String): ImportedRecipe? {
    val root = doc.descendants { "schema.org/Recipe" in it.attr("itemtype") }.firstOrNull() ?: return null
    val title = getProp(root, "name").firstOrNull()?.let { propValue(it) }.orEmpty()
    if (title.isEmpty()) return null

    val imageRaw = getProp(root, "image").firstOrNull()?.let { propValue(it) }.orEmpty()
    val servings = getProp(root, "recipeYield").firstOrNull()?.let { el ->
        DIGITS_RE.find(propValue(el))?.let { jsInt(it.groupValues[1]) }
    }
    val ingredientLines = (getProp(root, "recipeIngredient") + getProp(root, "ingredients"))
        .map { propValue(it) }
        .filter { it.isNotEmpty() }

    return ImportedRecipe(
        title = title,
        imageUrl = if (imageRaw.isNotEmpty()) resolveUrl(imageRaw, url) else null,
        servings = servings,
        prepMinutes = getProp(root, "prepTime").firstOrNull()?.let { parseDuration(propValue(it)) },
        cookMinutes = getProp(root, "cookTime").firstOrNull()?.let { parseDuration(propValue(it)) },
        category = getProp(root, "recipeCategory").firstOrNull()?.let { mapCategory(propValue(it)) },
        tags = normalizeTags(getProp(root, "keywords").flatMap { propValue(it).split(',') }),
        sourceUrl = url,
        sections = if (ingredientLines.isNotEmpty()) listOf(ImportedSection("", ingredientLines)) else emptyList(),
        steps = extractSteps(getProp(root, "recipeInstructions")),
    )
}
