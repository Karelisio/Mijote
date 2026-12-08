package com.karelisio.mijote.domain

import java.util.Calendar
import java.util.TimeZone

/* Preparation reminders of planned meals (new in v2): which step needs to be started ahead of time. */

/** What has to be done ahead: thaw, marinate, soak, or anything left overnight. */
enum class PrepKind { THAW, MARINATE, SOAK, OVERNIGHT }

private val PREP_PATTERNS: List<Pair<PrepKind, Regex>> = listOf(
    PrepKind.THAW to jsRegex("""\b(?:decongel\w*|thaw\w*|defrost\w*)"""),
    PrepKind.MARINATE to jsRegex("""\b(?:marin(?:er|ez|ade|ades|ate|ated|ating)|faire mariner)\b"""),
    PrepKind.SOAK to jsRegex("""\b(?:tremper|trempez|trempage|soak\w*)\b"""),
    PrepKind.OVERNIGHT to jsRegex("""\b(?:une nuit|toute la nuit|la veille|overnight|the day before|the night before)\b"""),
)

/**
 * The first kind of preparation the steps ask for, in priority order (thawing first: "laisser
 * mariner une nuit" is a marinade), accents and case ignored; null when nothing needs planning.
 */
fun suggestPrep(steps: List<String>): PrepKind? {
    val text = steps.joinToString("\n") { normalizeText(it) }
    return PREP_PATTERNS.firstOrNull { (_, re) -> re.containsMatchIn(text) }?.first
}

/**
 * Default reminder time for a meal on [date]: the evening before at 20:00; when that is already
 * past, the next full hour from [now].
 */
fun defaultReminderAt(date: String, now: Long, zone: TimeZone = TimeZone.getDefault()): Long {
    val (y, m, d) = addDays(date, -1).split('-').map { it.toInt() }
    val c = Calendar.getInstance(zone)
    c.clear()
    c.set(y, m - 1, d, 20, 0)
    if (c.timeInMillis > now) return c.timeInMillis
    c.timeInMillis = now
    c.set(Calendar.MINUTE, 0)
    c.set(Calendar.SECOND, 0)
    c.set(Calendar.MILLISECOND, 0)
    c.add(Calendar.HOUR_OF_DAY, 1)
    return c.timeInMillis
}
