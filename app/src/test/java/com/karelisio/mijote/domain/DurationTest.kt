package com.karelisio.mijote.domain

import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Port of v1 (tag v1.2.0) `tests/import/duration.test.ts`. */
class DurationTest {
    // parseIsoDuration

    @Test
    fun `parses hours and minutes`() = assertEquals(80, parseIsoDuration("PT1H20M"))

    @Test
    fun `parses a zero-day form`() = assertEquals(45, parseIsoDuration("P0DT0H45M"))

    @Test
    fun `parses minutes only`() = assertEquals(90, parseIsoDuration("PT90M"))

    @Test
    fun `parses a fractional hour`() = assertEquals(30, parseIsoDuration("PT0.5H"))

    @Test
    fun `parses days`() = assertEquals(24 * 60 + 120, parseIsoDuration("P1DT2H"))

    @Test
    fun `parses the long form with years, months and fractional seconds`() {
        assertEquals(20, parseIsoDuration("P0Y0M0DT0H20M0.000S"))
        assertEquals(65, parseIsoDuration("P0Y0M0DT1H5M"))
        assertEquals(45, parseIsoDuration("pt45m"))
        assertEquals(7 * 24 * 60, parseIsoDuration("P1W"))
    }

    @Test
    fun `returns null for invalid input`() {
        assertNull(parseIsoDuration("not a duration"))
        assertNull(parseIsoDuration(""))
        assertNull(parseIsoDuration("P"))
    }

    // parseHumanDuration

    @Test
    fun `parses "1 h 20"`() = assertEquals(80, parseHumanDuration("1 h 20"))

    @Test
    fun `parses "1h20min"`() = assertEquals(80, parseHumanDuration("1h20min"))

    @Test
    fun `parses "45 min"`() = assertEquals(45, parseHumanDuration("45 min"))

    @Test
    fun `parses "1 heure 30 minutes"`() = assertEquals(90, parseHumanDuration("1 heure 30 minutes"))

    @Test
    fun `parses "2 hours"`() = assertEquals(120, parseHumanDuration("2 hours"))

    @Test
    fun `parses "20 mn"`() = assertEquals(20, parseHumanDuration("20 mn"))

    @Test
    fun `parses a bare number as minutes`() = assertEquals(35, parseHumanDuration("35"))

    @Test
    fun `returns null for empty or unparseable input`() {
        assertNull(parseHumanDuration(""))
        assertNull(parseHumanDuration("quelques minutes"))
    }

    // parseDuration

    @Test
    fun `accepts ISO, human text and numbers of minutes`() {
        assertEquals(20, parseDuration("PT20M"))
        assertEquals(20, parseDuration("20 min"))
        assertEquals(90, parseDuration("1 h 30"))
        assertEquals(25, parseDuration(JsonPrimitive(25)))
        assertNull(parseDuration(""))
        assertNull(parseDuration(JsonNull))
        assertNull(parseDuration(JsonObject(emptyMap())))
    }
}
