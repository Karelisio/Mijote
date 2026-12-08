package com.karelisio.mijote.domain

import kotlin.math.ceil

/* Cooking durations in a step → one-tap timers, as v1 (tag v1.2.0) `src/features/recipes/timerDetect.ts`. */

data class DetectedTimer(
    /** Character range in the original text. */
    val start: Int,
    val end: Int,
    val seconds: Int,
    /** Human text as written ("20 min"). */
    val label: String,
)

private const val NUM = """\d+(?:[.,]\d+)?"""
private const val HOURS = """heures?|hours?|hrs?|h"""
private const val MINUTES = """minutes?|mins?|mn|m"""
private const val SECONDS = """secondes?|seconds?|secs?|s"""
private const val NOT_A_WORD = """(?![a-zà-ÿ])"""

// "20 min", "2 heures", "30 s", "1 à 2 min", "20-25 minutes"…
private val MAIN_RE = jsRegex("""($NUM)(?:\s*(?:à|a|-|–|to|ou|or)\s*($NUM))?\s*($HOURS|$MINUTES|$SECONDS)$NOT_A_WORD""", ignoreCase = true)
// …and its optional second part right after: "1 h 30", "1h30", "1 hour 15 minutes", "1 min 30 s".
private val EXTRA_RE = jsRegex("""\s*(?:(?:et|and)\s*)?(\d{1,2})(?!\d)\s*($MINUTES|$SECONDS)?$NOT_A_WORD""", ignoreCase = true)
private val NOT_AFTER_HOURS = jsRegex("""^\s*(?:°|%|fois\b|x\b|times\b|[kmcd]?[gl]\b|pers)""", ignoreCase = true)
private val END_OF_PHRASE = jsRegex("""^\s*(?:[.,;:!?)]|$)""")

private fun unitSeconds(u: String): Int {
    val n = normalizeText(u)
    return when {
        n.startsWith("h") -> 3600
        n.startsWith("s") -> 1
        else -> 60
    }
}

/**
 * Seconds added by the second part, or null when it is not part of the duration: a bare number
 * is minutes after hours ("1 h 30") unless it counts or measures something, and seconds after
 * minutes only at the end of a phrase ("1 min 30."), never "5 minutes 2 fois".
 */
private fun extraSeconds(main: Int, n: Int, unit: String?, after: String): Int? {
    if (n > 59) return null
    if (unit != null) {
        val u = unitSeconds(unit)
        return when {
            main == 3600 && u == 60 -> n * 60
            main == 60 && u == 1 -> n
            else -> null
        }
    }
    return when (main) {
        3600 -> if (NOT_AFTER_HOURS.containsMatchIn(after)) null else n * 60
        60 -> if (END_OF_PHRASE.containsMatchIn(after)) n else null
        else -> null
    }
}

/** Finds cooking durations in a step so they can become one-tap timers. */
fun detectTimers(text: String): List<DetectedTimer> {
    val out = mutableListOf<DetectedTimer>()
    var lastEnd = 0
    for (m in MAIN_RE.findAll(text)) {
        val idx = m.range.first
        if (idx < lastEnd) continue
        val perUnit = unitSeconds(m.groupValues[3])
        // The lower bound of a range is the safest timer ("20 à 25 min" → check at 20).
        var seconds = m.groupValues[1].replace(',', '.').toDouble() * perUnit
        var end = m.range.last + 1
        val x = EXTRA_RE.matchAt(text, end)
        if (x != null) {
            val extra = extraSeconds(perUnit, jsInt(x.groupValues[1]), x.groups[2]?.value, text.substring(x.range.last + 1))
            if (extra != null) {
                seconds += extra
                end = x.range.last + 1
            }
        }
        if (seconds < 5 || seconds > 48 * 3600) continue
        lastEnd = end
        out += DetectedTimer(idx, end, jsRound(seconds).toInt(), text.substring(idx, end).jsTrim())
    }
    return out
}

/** Countdown text: 65 → "1:05", 3725 → "1:02:05". */
fun formatClock(totalSeconds: Double): String {
    val s = maxOf(0, ceil(totalSeconds).toInt())
    val h = s / 3600
    val m = (s % 3600) / 60
    val ss = (s % 60).toString().padStart(2, '0')
    val mm = m.toString().padStart(if (h != 0) 2 else 1, '0')
    return if (h != 0) "$h:$mm:$ss" else "$mm:$ss"
}

/** 45 → "45 min", 80 → "1 h 20", 120 → "2 h". */
fun formatDuration(minutes: Int): String {
    if (minutes < 60) return "$minutes min"
    val h = minutes / 60
    val m = minutes % 60
    return if (m != 0) "$h h ${m.toString().padStart(2, '0')}" else "$h h"
}
