package com.karelisio.mijote.domain

import java.text.Normalizer

private val COMBINING_MARKS = Regex("[̀-ͯ]")
private val NON_ALNUM = Regex("[^a-z0-9]+")

/** Lower-case, accent-free text ("Œufs brouillés" → "oeufs brouilles"), as `normalizeText` in v1. */
fun normalizeText(s: String): String =
    Normalizer.normalize(s.lowercase(), Normalizer.Form.NFD)
        .replace(COMBINING_MARKS, "")
        .replace("œ", "oe")
        .replace("æ", "ae")
        .trim()

/**
 * FTS4 prefix query from free text: "Poulet coco" → `poulet* coco*` (every token required, as the
 * v1 FTS5 query `"poulet"* AND "coco"*`). Null when the text has no searchable token.
 */
fun buildFtsQuery(input: String): String? {
    val tokens = normalizeText(input).split(NON_ALNUM).filter { it.isNotEmpty() }
    return if (tokens.isEmpty()) null else tokens.joinToString(" ") { "$it*" }
}

private val HTTP_URL = Regex("^https?://[^\\s/?#]+.*", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))

/** The URL when it is an absolute http(s) URL with a host, else null (never `javascript:`, `file:`…). */
fun safeHttpUrl(value: String?): String? = value?.trim()?.takeIf { HTTP_URL.matches(it) }

private val HTTP_PREFIX = Regex("^https?://", RegexOption.IGNORE_CASE)
private val BARE_DOMAIN = jsRegex("""^[\w-]+(?:\.[\w-]+)+(?:[/?#]\S*)?$""")

/**
 * Source link typed in the editor (v1 `normalizeSourceUrl`): a bare domain ("marmiton.org/…")
 * gets https://, anything else that is not an http(s) URL (other schemes, free text) is dropped.
 */
fun normalizeSourceUrl(value: String): String? {
    val s = value.jsTrim()
    return when {
        HTTP_PREFIX.containsMatchIn(s) -> safeHttpUrl(s)
        BARE_DOMAIN.containsMatchIn(s) -> safeHttpUrl("https://$s")
        else -> null
    }
}

/** App language from the setting: "system" follows the device (French unless English), as in v1. */
fun resolveLang(pref: String, systemLanguage: String): String = when {
    pref == "fr" || pref == "en" -> pref
    systemLanguage.lowercase().startsWith("en") -> "en"
    else -> "fr"
}
