package com.karelisio.mijote.domain

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull

/* Parsers for recipe durations returning whole minutes or null, as v1 (tag v1.2.0) `src/import/duration.ts`. */

private const val ISO_NUM = """(\d+(?:[.,]\d+)?)"""
private val ISO_RE = jsRegex(
    "^P(?:${ISO_NUM}Y)?(?:${ISO_NUM}M)?(?:${ISO_NUM}W)?(?:${ISO_NUM}D)?(?:T(?:${ISO_NUM}H)?(?:${ISO_NUM}M)?(?:${ISO_NUM}S)?)?$",
    ignoreCase = true,
)

private fun num(raw: String): Double = raw.replace(',', '.').toDouble()

/** ISO-8601 duration, e.g. "PT1H20M", "P0DT0H45M", "PT90M", "PT0.5H", "P0Y0M0DT0H20M0.000S". */
fun parseIsoDuration(s: String): Int? {
    val g = ISO_RE.find(s.jsTrim())?.groupValues ?: return null
    val parts = g.drop(1)
    if (parts.all { it.isEmpty() }) return null
    val v = parts.map { if (it.isEmpty()) 0.0 else num(it) }
    val totalDays = v[0] * 365 + v[1] * 30 + v[2] * 7 + v[3]
    val totalMinutes = totalDays * 24 * 60 + v[4] * 60 + v[5] + v[6] / 60
    if (!totalMinutes.isFinite() || totalMinutes < 0) return null
    return jsRound(totalMinutes).toInt()
}

private const val NUMBER = """\d+(?:[.,]\d+)?"""
// Bare "h"/no-letter-after guards keep "1h20" from requiring a space while not matching inside
// unrelated words ("heures" is caught by the longer alternative first).
private val HOUR_RE = jsRegex("""($NUMBER)\s*(?:heures?|hours?|hrs?|h)(?![a-z])""")
private val MINUTE_RE = jsRegex("""($NUMBER)\s*(?:minutes?|mins?|mn)(?![a-z])""")
private val TRAILING_MINUTES = jsRegex("""^\s*(\d+)\s*$""")
private val BARE_NUMBER = jsRegex("""^(\d+(?:[.,]\d+)?)$""")

/**
 * Human-readable duration, FR or EN: "1 h 20", "1h20min", "45 min", "1 heure 30 minutes",
 * "2 hours", "20 mn". A bare number is minutes.
 */
fun parseHumanDuration(s: String): Int? {
    val text = s.jsTrim().lowercase()
    if (text.isEmpty()) return null
    val hourMatch = HOUR_RE.find(text)
    val minuteMatch = MINUTE_RE.find(text)
    var hours = 0.0
    var minutes = 0.0
    var found = false
    if (hourMatch != null) {
        hours = num(hourMatch.groupValues[1])
        found = true
    }
    if (minuteMatch != null) {
        minutes = num(minuteMatch.groupValues[1])
        found = true
    } else if (hourMatch != null) {
        // "1 h 20": a trailing bare number after the hour marker, with no unit of its own.
        val trailing = TRAILING_MINUTES.find(text.substring(hourMatch.range.last + 1))
        if (trailing != null) {
            minutes = jsInt(trailing.groupValues[1]).toDouble()
            found = true
        }
    }
    if (found) {
        val total = hours * 60 + minutes
        return if (total.isFinite()) jsRound(total).toInt() else null
    }
    val bare = BARE_NUMBER.find(text) ?: return null
    return jsRound(num(bare.groupValues[1])).toInt()
}

/** A duration given as ISO-8601 or as text ("20 min", "1 h 30"). */
fun parseDuration(v: String?): Int? {
    if (v == null || v.jsTrim().isEmpty()) return null
    return parseIsoDuration(v) ?: parseHumanDuration(v)
}

/** A JSON-LD duration: ISO-8601, text, or a number of minutes; anything else is null. */
fun parseDuration(v: JsonElement?): Int? {
    if (v !is JsonPrimitive) return null
    if (v.isString) return parseDuration(v.content)
    val n = v.doubleOrNull ?: return null
    return if (n.isFinite() && n >= 0) jsRound(n).toInt() else null
}
