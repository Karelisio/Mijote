package com.karelisio.mijote.domain

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull
import org.jsoup.nodes.Document

/* schema.org Recipe in JSON-LD, as v1 (tag v1.2.0) `src/import/html/jsonld.ts`. */

private val JsonElement?.number: Double?
    get() = (this as? JsonPrimitive)?.takeIf { !it.isString }?.doubleOrNull

private fun typeIncludesRecipe(t: JsonElement?): Boolean {
    t.string?.let { return it.lowercase() == "recipe" }
    return (t as? JsonArray)?.any { it.string?.lowercase() == "recipe" } == true
}

/** Finds a Recipe node: top-level, inside an array, inside @graph, or inside mainEntity. */
private fun findRecipeNode(node: JsonElement?): JsonObject? {
    if (node is JsonArray) return node.firstNotNullOfOrNull { findRecipeNode(it) }
    if (node !is JsonObject) return null
    if (typeIncludesRecipe(node["@type"])) return node
    if ("@graph" in node) findRecipeNode(node["@graph"])?.let { return it }
    if ("mainEntity" in node) findRecipeNode(node["mainEntity"])?.let { return it }
    return null
}

private fun extractImageUrl(img: JsonElement?): String? {
    img.string?.let { return it }
    if (img is JsonArray) {
        var best: String? = null
        var bestArea = 0.0
        for (entry in img) {
            val u = extractImageUrl(entry) ?: continue
            val area = if (entry is JsonObject) (entry["width"].number ?: 0.0) * (entry["height"].number ?: 0.0) else 0.0
            if (best == null || area > bestArea) {
                best = u
                bestArea = area
            }
        }
        return best
    }
    if (img is JsonObject) {
        img["url"].string?.let { return it }
        if ("url" in img) extractImageUrl(img["url"])?.let { return it }
        img["contentUrl"].string?.let { return it }
    }
    return null
}

private val DIGITS_RE = jsRegex("""(\d+)""")

private fun extractServings(v: JsonElement?): Int? {
    val value = if (v is JsonArray) v.firstOrNull() else v
    value.number?.let { return jsRound(it).toInt() }
    return value.string?.let { s -> DIGITS_RE.find(s)?.let { jsInt(it.groupValues[1]) } }
}

private fun nodeTypeString(v: JsonElement?): String {
    val t = (v as? JsonObject)?.get("@type")
    t.string?.let { return it }
    return (t as? JsonArray)?.mapNotNull { it.string }?.joinToString(",").orEmpty()
}

private val BR_RE = jsRegex("""<br\s*/?>""", ignoreCase = true)
private val BLOCK_TAG_RE = jsRegex("""</?(?:p|li|ol|ul|div|h[1-6])\b[^>]*>""", ignoreCase = true)
private val NEWLINES_RE = jsRegex("""\r?\n+""")
private val NUMBER_PREFIX_RE = jsRegex("""^\d+[.)]\s*""")
private val NUMBERED_SPLIT_RE = jsRegex("""(?=\d+[.)]\s)""")

/** Splits an instructions string, often HTML on a single line ("<p>…</p><p>…</p>", "…<br>…"). */
private fun splitInstructionText(raw: String): List<String> {
    val lines = decodeEntities(raw)
        .replace(BR_RE, "\n")
        .replace(BLOCK_TAG_RE, "\n")
        .split(NEWLINES_RE)
        .map { stripHtml(it).replaceFirst(NUMBER_PREFIX_RE, "").jsTrim() }
        .filter { it.isNotEmpty() }
    if (lines.size != 1) return lines
    val text = lines[0]
    val numbered = text.split(NUMBERED_SPLIT_RE)
        .map { it.replaceFirst(NUMBER_PREFIX_RE, "").jsTrim() }
        .filter { it.isNotEmpty() }
    return if (numbered.size > 1) numbered else listOf(text)
}

/** Flattens recipeInstructions: a string, HowToStep[], HowToSection[], or nested itemListElement. */
private fun extractSteps(v: JsonElement?): List<String> {
    v.string?.let { return splitInstructionText(it) }
    if (v is JsonArray) return v.flatMap { extractSteps(it) }
    if (v is JsonObject) {
        if ("howtosection" in nodeTypeString(v).lowercase() || "itemListElement" in v) return extractSteps(v["itemListElement"])
        val text = (v("text") ?: v["name"]).string
        if (text != null) return listOf(stripHtml(decodeEntities(text))).filter { it.isNotEmpty() }
    }
    return emptyList()
}

private fun extractDurations(node: JsonObject): Pair<Int?, Int?> {
    fun first(v: JsonElement?) = if (v is JsonArray) v.firstOrNull() else v
    var prep = parseDuration(first(node["prepTime"]))
    var cook = parseDuration(first(node["cookTime"]))
    val total = parseDuration(first(node["totalTime"]))
    if (total != null) {
        when {
            prep == null && cook != null -> prep = maxOf(0, total - cook)
            cook == null && prep != null -> cook = maxOf(0, total - prep)
            // Only a total: kept as the preparation time, the recipe's total stays right.
            prep == null && cook == null -> prep = total
        }
    }
    return prep to cook
}

private fun mapNode(node: JsonObject, url: String): ImportedRecipe? {
    val nameRaw = firstString(node["name"]) ?: return null
    val title = cleanText(decodeEntities(nameRaw))
    if (title.isEmpty()) return null
    val imageUrl = extractImageUrl(node["image"])?.let { if (it.isEmpty()) it else resolveUrl(decodeEntities(it), url) }
    val (prep, cook) = extractDurations(node)
    val ingredientLines = allStrings(node("recipeIngredient") ?: node["ingredients"])
        .map { stripHtml(decodeEntities(it)) }
        .filter { it.isNotEmpty() }
    val tags = normalizeTags(allStrings(node["keywords"]).flatMap { it.split(',') } + allStrings(node["recipeCuisine"]))
    return ImportedRecipe(
        title = title,
        imageUrl = imageUrl,
        servings = extractServings(node["recipeYield"]),
        prepMinutes = prep,
        cookMinutes = cook,
        category = mapCategory(firstString(node["recipeCategory"]) ?: ""),
        tags = tags,
        sourceUrl = url,
        sections = if (ingredientLines.isNotEmpty()) listOf(ImportedSection("", ingredientLines)) else emptyList(),
        steps = extractSteps(node["recipeInstructions"]).filter { it.isNotEmpty() },
    )
}

/** Extracts a Recipe from any `script[type="application/ld+json"]` block on the page. */
fun extractJsonLd(doc: Document, url: String): ImportedRecipe? {
    for (script in doc.select("script[type=\"application/ld+json\"]")) {
        val parsed = runCatching { Json.parseToJsonElement(script.textContent()) }.getOrNull() ?: continue
        val node = findRecipeNode(parsed) ?: continue
        mapNode(node, url)?.let { return it }
    }
    return null
}
