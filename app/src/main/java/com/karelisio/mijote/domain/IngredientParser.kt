package com.karelisio.mijote.domain

/* One raw ingredient line → structured ingredient, as v1 (tag v1.2.0) `src/import/ingredientParser.ts`. */

/** An ingredient without its id (parser output, editor data). */
data class IngredientData(
    val quantity: Double? = null,
    /** Upper bound for ranges like "2 à 3 œufs". */
    val quantityMax: Double? = null,
    val unit: String = "",
    val name: String = "",
    val note: String = "",
) {
    fun withId(id: String) = Ingredient(id, quantity, quantityMax, unit, name, note)
}

fun Ingredient.data() = IngredientData(quantity, quantityMax, unit, name, note)

private val UNICODE_FRACTIONS = mapOf('½' to 0.5, '¼' to 0.25, '¾' to 0.75, '⅓' to 1.0 / 3, '⅔' to 2.0 / 3, '⅛' to 0.125)
private const val FRACTION_CHARS = "½¼¾⅓⅔⅛"

// Fractions are written with "/" or the fraction slash U+2044 ("1⁄2").
// Mixed number "1 1/2", or hyphenated "1-1/2" (a range like "1-2" has no fraction after the dash).
private val MIXED_RE = jsRegex("""^(\d+)(?:\s+|-)(\d+)[/⁄](\d+)""")
// Whole number and unicode fraction, glued or spaced: "1½", "1 ½" (as written by formatQuantity).
private val MIXED_UNICODE_RE = jsRegex("""^(\d+)\s*([$FRACTION_CHARS])""")
private val FRACTION_RE = jsRegex("""^(\d+)[/⁄](\d+)""")
private val UNICODE_ALONE_RE = jsRegex("""^([$FRACTION_CHARS])""")
private val PLAIN_NUMBER_RE = jsRegex("""^(\d+(?:[.,]\d+)?)""")
private val RANGE_SEP_RE = jsRegex("""^\s*(?:à|a|to|-|–)\s*""", ignoreCase = true)
private val ARTICLE_RE = jsRegex("""^\s*(?:des|du|de)\s+""", ignoreCase = true)
private val ELISION_ARTICLE_RE = jsRegex("""^\s*d['’]\s*""", ignoreCase = true)
private val BULLET_RE = jsRegex("""^[-•*]\s+""")

/** Ingredient names that start with a unit word: "bouquet garni" is not a bunch of "garni". */
private val NAME_STARTING_WITH_UNIT_RE = jsRegex(
    """^(?:bouquets?\s+garnis?|noix\s+de\s+(?:coco|cajou|p[ée]can|macadamia|muscade|saint[- ]jacques|st[- ]jacques)|feuilles?\s+de\s+brick)\b""",
    ignoreCase = true,
)
private val TRAILING_PUNCT_RE = jsRegex("""[,;:)\]]+$""")
private val TOKEN_RE = jsRegex("""\S+""")
private val COUNT_TAIL_RE = jsRegex("""[\s,;.:]+""")
private val PAREN_RE = jsRegex("""\(([^)]*)\)""")
private val SPACES_RE = jsRegex("""\s+""")

private class Leading(val value: Double, val consumed: Int)

/** Leading quantity: mixed number ("1 1/2", "1-1/2", "1½", "1 ½"), unicode fraction, fraction or decimal. */
private fun parseLeadingNumber(str: String): Leading? {
    MIXED_RE.find(str)?.let { m ->
        val (a, b, c) = m.destructured
        val denom = jsInt(c)
        if (denom != 0) return Leading(jsInt(a) + jsInt(b).toDouble() / denom, m.value.length)
    }
    MIXED_UNICODE_RE.find(str)?.let { m ->
        return Leading(jsInt(m.groupValues[1]) + (UNICODE_FRACTIONS[m.groupValues[2][0]] ?: 0.0), m.value.length)
    }
    FRACTION_RE.find(str)?.let { m ->
        val denom = jsInt(m.groupValues[2])
        if (denom != 0) return Leading(jsInt(m.groupValues[1]).toDouble() / denom, m.value.length)
    }
    UNICODE_ALONE_RE.find(str)?.let { m -> return Leading(UNICODE_FRACTIONS[m.value[0]] ?: 0.0, m.value.length) }
    PLAIN_NUMBER_RE.find(str)?.let { m -> return Leading(m.value.replaceFirst(',', '.').toDouble(), m.value.length) }
    return null
}

private class UnitMatch(val key: String, val consumed: Int)

/**
 * A unit at the start of `rest` (maybe glued to the number: "g de farine" from "200g de farine"):
 * phrases of up to 4 words, longest first, resolved against the unit aliases — exact whole-word
 * matching keeps "g" from matching inside "gousse".
 */
private fun matchUnit(rest: String): UnitMatch? {
    val tokens = TOKEN_RE.findAll(rest).take(4).toList()
    for (n in tokens.size downTo 1) {
        val last = tokens[n - 1]
        val lastStripped = last.value.replace(TRAILING_PUNCT_RE, "")
        val phrase = (tokens.take(n - 1).map { it.value } + lastStripped).joinToString(" ")
        val key = resolveUnit(phrase)
        if (key != null) return UnitMatch(key, last.range.last + 1 - (last.value.length - lastStripped.length))
    }
    return null
}

/**
 * Parses one raw ingredient line (FR or EN). A line with no leading quantity is kept as is
 * (name = whole line, no note split).
 */
fun parseIngredientLine(line: String): IngredientData {
    val text = line.replaceFirst(BULLET_RE, "").jsTrim()
    if (text.isEmpty()) return IngredientData()
    val first = parseLeadingNumber(text) ?: return IngredientData(name = text)

    var quantityMax: Double? = null
    var cursor = first.consumed
    val afterFirst = text.substring(cursor)
    RANGE_SEP_RE.find(afterFirst)?.let { range ->
        val second = parseLeadingNumber(afterFirst.substring(range.value.length))
        if (second != null) {
            quantityMax = second.value
            cursor += range.value.length + second.consumed
        }
    }

    val rest = text.substring(cursor)
    var unitMatch = if (NAME_STARTING_WITH_UNIT_RE.containsMatchIn(rest.jsTrim())) null else matchUnit(rest)
    // "10 noix", "3 gousses": a countable unit word with nothing after it is the ingredient itself
    // (a measure alone, "250 g", stays a measure).
    if (unitMatch != null && getUnit(unitMatch.key)?.kind == UnitKind.COUNT &&
        rest.substring(unitMatch.consumed).replace(COUNT_TAIL_RE, "").isEmpty()
    ) {
        unitMatch = null
    }
    val working = (if (unitMatch != null) rest.substring(unitMatch.consumed) else rest)
        .replaceFirst(ARTICLE_RE, "").replaceFirst(ELISION_ARTICLE_RE, "").jsTrim()

    var name = working
    var note = ""
    val paren = PAREN_RE.find(working)
    if (paren != null) {
        note = paren.groupValues[1].jsTrim()
        name = (working.substring(0, paren.range.first) + working.substring(paren.range.last + 1)).replace(SPACES_RE, " ").jsTrim()
    } else {
        val comma = working.indexOf(',')
        if (comma != -1) {
            note = working.substring(comma + 1).jsTrim()
            name = working.substring(0, comma).jsTrim()
        }
    }
    return IngredientData(first.value, quantityMax, unitMatch?.key ?: "", name, note)
}
