package com.karelisio.mijote.domain

import java.util.Locale
import java.util.TimeZone

/*
 * Local calendar days for meal planning, as v1 (tag v1.2.0) `src/lib/dates.ts`. A day is its ISO date
 * "YYYY-MM-DD" (v1 used local `Date` objects); plain arithmetic, as java.time needs API 26.
 */

private const val DAY_MS = 86_400_000L

/** Days since 1970-01-01 of a civil date (H. Hinnant's algorithm); month and day may overflow. */
private fun epochDay(year: Int, month: Int, day: Int): Long {
    val y0 = year.toLong() + Math.floorDiv(month - 1, 12)
    val m = Math.floorMod(month - 1, 12) + 1
    val y = if (m <= 2) y0 - 1 else y0
    val era = Math.floorDiv(y, 400L)
    val yoe = y - era * 400
    val doy = (153 * (if (m > 2) m - 3 else m + 9) + 2) / 5
    val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
    return era * 146_097 + doe - 719_468 + (day - 1)
}

private fun isoOf(epochDay: Long): String {
    val z = epochDay + 719_468
    val era = Math.floorDiv(z, 146_097L)
    val doe = z - era * 146_097
    val yoe = (doe - doe / 1460 + doe / 36_524 - doe / 146_096) / 365
    val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
    val mp = (5 * doy + 2) / 153
    val d = doy - (153 * mp + 2) / 5 + 1
    val m = if (mp < 10) mp + 3 else mp - 9
    val y = yoe + era * 400 + (if (m <= 2) 1 else 0)
    return String.format(Locale.ROOT, "%04d-%02d-%02d", y, m, d)
}

private fun epochDayOf(iso: String): Long {
    val p = iso.split('-').map { it.toIntOrNull() }
    return epochDay(p.getOrNull(0) ?: 1970, p.getOrNull(1) ?: 1, p.getOrNull(2) ?: 1)
}

/** The local day of an instant (v1 `toISODate(new Date())`). */
fun toIsoDate(millis: Long, zone: TimeZone = TimeZone.getDefault()): String =
    isoOf(Math.floorDiv(millis + zone.getOffset(millis), DAY_MS))

/** The ISO day `n` days after (or before) `iso`; an overflowing date is normalised like v1's `Date`. */
fun addDays(iso: String, n: Int): String = isoOf(epochDayOf(iso) + n)

/** Monday of the week containing `iso`. */
fun startOfWeek(iso: String): String {
    val day = epochDayOf(iso)
    return isoOf(day - Math.floorMod(day + 3, 7L)) // 1970-01-01 was a Thursday
}

/** The seven days of the week starting on `monday`. */
fun weekDays(monday: String): List<String> = (0 until 7).map { addDays(monday, it) }

/** Localized day label ("lundi", "3 déc.", "lun. 3"); [pattern] is a `SimpleDateFormat` pattern. */
fun formatDay(iso: String, lang: String, pattern: String): String {
    val format = java.text.SimpleDateFormat(pattern, Locale.forLanguageTag(lang))
    format.timeZone = TimeZone.getTimeZone("UTC")
    return format.format(java.util.Date(epochDayOf(iso) * DAY_MS))
}
