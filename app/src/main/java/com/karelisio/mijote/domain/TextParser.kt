package com.karelisio.mijote.domain

/* Pasted plain text → ImportedRecipe, as v1 (tag v1.2.0) `src/import/textParser.ts`. */

private val URL_RE = jsRegex("""https?://\S+""")
private val TRAILING_URL_PUNCT_RE = jsRegex("""[).,;:!?]+$""")

private val HEADING_INGREDIENTS = jsRegex("""^ingr[ée]dients?\s*:?\s*$""", ignoreCase = true)
private val HEADING_STEPS = jsRegex(
    """^(?:pr[ée]paration|[ée]tapes?|instructions?|recette|method|directions?|steps?)\s*:?\s*$""",
    ignoreCase = true,
)
private val HEADING_NOTES = jsRegex("""^(?:notes?|astuces?|conseils?|tips?)\s*:?\s*$""", ignoreCase = true)

private val STEP_PREFIX_RE = jsRegex("""^(?:[-•*]\s+|\d+[.)]\s*|[ée]tape\s*\d+\s*[:.)]?\s*|step\s*\d+\s*[:.)]?\s*)""", ignoreCase = true)
/** "1. Mélanger…", "2) Cuire…": a numbered step, never an ingredient. */
private val NUMBERED_STEP_RE = jsRegex("""^\d+[.)]\s""")
private val INGREDIENT_START_RE = jsRegex("""^(?:[-•*]|\d|[½¼¾⅓⅔⅛])""")
private val BULLET_RE = jsRegex("""^[-•*]\s+""")
private val LINE_SPLIT_RE = jsRegex("""\r?\n""")

// Metadata lines are only read in explicit forms ("Pour 6 personnes", "Portions : 6",
// "Préparation : 20 min", "Cook time: 15 minutes"): a step like "Cook the pasta for 10 minutes."
// or "Couper le gâteau en 8 portions." must stay a step.
private const val SERVING_WORDS = """(?:personnes?|pers\.?|parts?|portions?|convives?|servings?|people)"""
private val SERVINGS_RES = listOf(
    jsRegex("""^pour\s+(\d+)(?:\s*(?:à|a|-|–|ou)\s*\d+)?\s*$SERVING_WORDS(?![a-z])""", ignoreCase = true),
    jsRegex("""^serves\s+(\d+)\b""", ignoreCase = true),
    jsRegex("""^(?:nombre\s+de\s+)?(?:personnes?|portions?|parts?|servings?|yield|rendement|pour)\s*:\s*(\d+)""", ignoreCase = true),
    jsRegex("""^(\d+)(?:\s*(?:à|a|-|–|ou)\s*\d+)?\s*$SERVING_WORDS\s*$""", ignoreCase = true),
)

private val PREP_LABEL_RE = jsRegex("""^(?:(?:temps\s+de\s+)?pr[ée]paration\s*:|prep(?:aration)?\s*(?:time\s*:?|:))\s*(.*)$""", ignoreCase = true)
private val COOK_LABEL_RE = jsRegex("""^(?:(?:temps\s+de\s+)?cuisson\s*:|cook(?:ing)?\s*(?:time\s*:?|:))\s*(.*)$""", ignoreCase = true)
/** Words allowed around the numbers of a metadata duration ("1 h 30", "env. 45 min"). */
private val DURATION_WORDS =
    "h heure heures hour hours hr hrs min mins minute minutes mn et and environ env about approx".split(' ').toSet()
private val DECIMAL_RE = jsRegex("""\d+(?:[.,]\d+)?""")
private val DURATION_SEP_RE = jsRegex("""[\s.,;:()~+]+""")
private val DIGIT_RE = jsRegex("""\d""")
private val SUBSECTION_RE = jsRegex("""^(?:pour\s+(?:la|le|les|l['’])|for\s+the)\s*\S""", ignoreCase = true)
private val COLON_END_RE = jsRegex(""":$""")
private val PREFIX_THE_RE = jsRegex("""^pour\s+(?:la|le|les)\s+""", ignoreCase = true)
private val PREFIX_L_RE = jsRegex("""^pour\s+l['’]\s*""", ignoreCase = true)
private val PREFIX_FOR_RE = jsRegex("""^for\s+the\s+""", ignoreCase = true)

private const val MAX_METADATA_LINE_LENGTH = 60

private fun matchServings(line: String): Int? {
    for (re in SERVINGS_RES) re.find(line)?.let { return jsInt(it.groupValues[1]) }
    return null
}

private fun matchDurationLabel(line: String, labelRe: Regex): Int? {
    val m = labelRe.find(line) ?: return null
    val remainder = m.groupValues[1].jsTrim()
    // Only a duration: "Cuisson : enfourner 30 min à 180°C." is a step, not metadata.
    val words = remainder.lowercase().replace(DECIMAL_RE, " ").split(DURATION_SEP_RE).filter { it.isNotEmpty() }
    if (!DIGIT_RE.containsMatchIn(remainder) || !words.all { it in DURATION_WORDS }) return null
    return parseHumanDuration(remainder)
}

private fun looksLikeIngredientStart(s: String) = INGREDIENT_START_RE.containsMatchIn(s) && !NUMBERED_STEP_RE.containsMatchIn(s)

private fun isHeading(t: String) =
    HEADING_INGREDIENTS.containsMatchIn(t) || HEADING_STEPS.containsMatchIn(t) || HEADING_NOTES.containsMatchIn(t)

/** "Pour la pâte :" → "Pâte" (also used by the HTML heuristics). */
internal fun cleanSectionName(line: String): String {
    val s = line.jsTrim().replaceFirst(COLON_END_RE, "").jsTrim()
        .replaceFirst(PREFIX_THE_RE, "").replaceFirst(PREFIX_L_RE, "").replaceFirst(PREFIX_FOR_RE, "").jsTrim()
    return if (s.isEmpty()) s else s.substring(0, 1).uppercase() + s.substring(1)
}

/**
 * Sub-section header inside the ingredients block: "Garniture :" or "Pour la pâte". A short line
 * without these marks is an ingredient ("Sel et poivre", "Huile d'olive").
 */
private fun matchSubsectionHeader(line: String): String? {
    if (looksLikeIngredientStart(line)) return null
    if ((COLON_END_RE.containsMatchIn(line) && line.length <= 50) || SUBSECTION_RE.containsMatchIn(line)) {
        return cleanSectionName(line).ifEmpty { null }
    }
    return null
}

/** Adds lines to the section of that name, created at the end when missing. */
internal fun addToSection(sections: MutableList<ImportedSection>, name: String, lines: List<String>) {
    if (lines.isEmpty()) return
    val i = sections.indexOfFirst { it.name == name }
    if (i == -1) sections += ImportedSection(name, lines) else sections[i] = sections[i].copy(lines = sections[i].lines + lines)
}

/** Parses pasted plain text (copied from a website or a message) into an ImportedRecipe. */
fun parseRecipeText(text: String): ImportedRecipe {
    // 1. Source URL: the first line containing an http(s) URL is extracted and dropped entirely.
    var sourceUrl: String? = null
    var lines = mutableListOf<String>()
    for (raw in text.split(LINE_SPLIT_RE)) {
        val m = if (sourceUrl == null) URL_RE.find(raw) else null
        if (m != null) {
            sourceUrl = m.value.replace(TRAILING_URL_PUNCT_RE, "")
            continue
        }
        lines += raw
    }

    // 2. Metadata lines (servings / prep / cook), matched and removed. Only in the header — before
    // the first heading, ingredient or numbered step — and a value found first is never replaced.
    var servings: Int? = null
    var prepMinutes: Int? = null
    var cookMinutes: Int? = null
    val keptLines = mutableListOf<String>()
    var inHeader = true
    for (raw in lines) {
        val t = raw.jsTrim()
        if (inHeader && t.isNotEmpty()) {
            if (isHeading(t)) {
                inHeader = false
            } else {
                if (t.length <= MAX_METADATA_LINE_LENGTH) {
                    val s = if (servings == null) matchServings(t) else null
                    if (s != null) {
                        servings = s
                        continue
                    }
                    val p = if (prepMinutes == null) matchDurationLabel(t, PREP_LABEL_RE) else null
                    if (p != null) {
                        prepMinutes = p
                        continue
                    }
                    val c = if (cookMinutes == null) matchDurationLabel(t, COOK_LABEL_RE) else null
                    if (c != null) {
                        cookMinutes = c
                        continue
                    }
                }
                if (looksLikeIngredientStart(t) || NUMBERED_STEP_RE.containsMatchIn(t)) inHeader = false
            }
        }
        keptLines += raw
    }
    lines = keptLines

    // 3. Title: first non-empty line before the first heading (if any).
    val firstHeading = lines.indexOfFirst { isHeading(it.jsTrim()) }
    val titleSearchEnd = if (firstHeading == -1) lines.size else firstHeading
    var title = ""
    val titleIdx = (0 until titleSearchEnd).firstOrNull { lines[it].jsTrim().isNotEmpty() }
    if (titleIdx != null) {
        title = lines[titleIdx].jsTrim()
        lines.removeAt(titleIdx)
    }

    val sections = mutableListOf<ImportedSection>()
    val steps = mutableListOf<String>()
    val notesLines = mutableListOf<String>()

    if (lines.any { isHeading(it.jsTrim()) }) {
        var mode = "none"
        var currentSectionName = ""
        for (raw in lines) {
            val t = raw.jsTrim()
            if (t.isEmpty()) continue
            when {
                HEADING_INGREDIENTS.containsMatchIn(t) -> {
                    mode = "ingredients"
                    currentSectionName = ""
                }
                HEADING_STEPS.containsMatchIn(t) -> mode = "steps"
                HEADING_NOTES.containsMatchIn(t) -> mode = "notes"
                mode == "ingredients" -> {
                    // "Pour 6 personnes" often opens the ingredients list.
                    val n = if (servings == null) matchServings(t) else null
                    val sub = if (n == null) matchSubsectionHeader(t) else null
                    when {
                        n != null -> servings = n
                        sub != null -> currentSectionName = sub
                        else -> addToSection(sections, currentSectionName, listOf(t.replaceFirst(BULLET_RE, "")))
                    }
                }
                mode == "steps" -> steps += t.replaceFirst(STEP_PREFIX_RE, "").jsTrim()
                mode == "notes" -> notesLines += t
            }
        }
    } else {
        // No headings anywhere: classify by shape (a numbered "1. …" line is a step).
        val ingredientLines = mutableListOf<String>()
        for (raw in lines) {
            val t = raw.jsTrim()
            if (t.isEmpty()) continue
            if (looksLikeIngredientStart(t)) ingredientLines += t.replaceFirst(BULLET_RE, "")
            else steps += t.replaceFirst(STEP_PREFIX_RE, "").jsTrim()
        }
        if (ingredientLines.isNotEmpty()) sections += ImportedSection("", ingredientLines)
    }

    return ImportedRecipe(
        title = title,
        servings = servings,
        prepMinutes = prepMinutes,
        cookMinutes = cookMinutes,
        sourceUrl = sourceUrl,
        sections = sections.filter { it.lines.isNotEmpty() },
        steps = steps,
        notes = notesLines.joinToString("\n"),
    )
}
