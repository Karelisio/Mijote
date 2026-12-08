package com.karelisio.mijote.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.TimeZone

/** v1 (tag v1.2.0) `src/lib/dates.ts` had no test; these cover the calendar arithmetic that replaces `Date`. */
class DatesTest {
    @Test
    fun `computes local days and weeks starting on Monday`() {
        val paris = TimeZone.getTimeZone("Europe/Paris")
        assertEquals("2026-12-08", toIsoDate(1_796_724_000_000L, paris)) // 2026-12-08 10:00 UTC
        assertEquals("2026-12-31", toIsoDate(1_798_758_000_000L, TimeZone.getTimeZone("UTC")))
        assertEquals("2027-01-01", toIsoDate(1_798_758_000_000L, paris)) // 2026-12-31 23:00 UTC
        assertEquals("2024-03-01", addDays("2024-02-28", 2))
        assertEquals("2026-01-01", addDays("2025-12-31", 1))
        assertEquals("2026-03-02", addDays("2026-02-30", 0))
        assertEquals("2026-12-07", startOfWeek("2026-12-08"))
        assertEquals("2026-12-07", startOfWeek("2026-12-07"))
        assertEquals("2026-12-07", startOfWeek("2026-12-13"))
        assertEquals(listOf("2026-12-28", "2026-12-29", "2026-12-30", "2026-12-31", "2027-01-01", "2027-01-02", "2027-01-03"), weekDays("2026-12-28"))
    }
}
