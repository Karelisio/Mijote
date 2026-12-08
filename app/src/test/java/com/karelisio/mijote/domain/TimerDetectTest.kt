package com.karelisio.mijote.domain

import org.junit.Assert.assertEquals
import org.junit.Test

/** Port of v1 (tag v1.2.0) `tests/features/timerDetect.test.ts`. */
class TimerDetectTest {
    private fun secs(t: String) = detectTimers(t).map { it.seconds }

    @Test
    fun `finds minutes, hours and mixed durations`() {
        assertEquals(listOf(1200), secs("Faites cuire 20 min à feu doux."))
        assertEquals(listOf(3600), secs("Laissez reposer 1 h."))
        assertEquals(listOf(5400), secs("Cuire 1 h 30 au four"))
        assertEquals(listOf(5400), secs("Cuire 1h30"))
        assertEquals(listOf(7200), secs("Laisser mariner 2 heures"))
        assertEquals(listOf(1500), secs("Bake for 25 minutes"))
        assertEquals(listOf(4500), secs("Simmer for 1 hour 15 minutes"))
        assertEquals(listOf(30), secs("Blanchir 30 secondes"))
    }

    @Test
    fun `uses the lower bound of a range`() {
        assertEquals(listOf(60), secs("cuire 1 à 2 min de chaque côté"))
        assertEquals(listOf(1200), secs("Enfournez 20-25 minutes"))
    }

    @Test
    fun `finds several timers in one step`() {
        assertEquals(listOf(300, 1200), secs("Faites revenir 5 min puis laissez mijoter 20 min."))
    }

    @Test
    fun `ignores temperatures, quantities and words starting with a unit letter`() {
        assertEquals(emptyList<Int>(), secs("Préchauffez le four à 180 °C"))
        assertEquals(emptyList<Int>(), secs("Ajoutez 3 sachets de levure"))
        assertEquals(emptyList<Int>(), secs("Pour 4 personnes, 2 mangues"))
        assertEquals(emptyList<Int>(), secs("Ajoutez 2 huîtres"))
    }

    @Test
    fun `reads "1 min 30 s" and "1 min 30, " as 90 seconds`() {
        assertEquals(listOf(90), secs("Cuire 1 min 30 s"))
        assertEquals(listOf(90), secs("Cuire 1 min 30."))
        assertEquals(listOf(5400), secs("Cuire 1 heure et 30 minutes"))
        assertEquals("1 min 30 s", detectTimers("Cuire 1 min 30 s de chaque côté")[0].label)
    }

    @Test
    fun `does not glue a count or a temperature to the duration`() {
        assertEquals(listOf(300), secs("Pétrir 5 minutes 2 fois"))
        assertEquals("5 minutes", detectTimers("Pétrir 5 minutes 2 fois")[0].label)
        assertEquals(listOf(1500), secs("Enfourner 25 min 180°C"))
        assertEquals(listOf(7200), secs("Laisser reposer 2 h 180°C"))
        assertEquals(listOf(3600), secs("Laisser lever 1 h 2 fois"))
        assertEquals(listOf(60), secs("Cuire 1 min 30 de chaque côté"))
        assertEquals(listOf(1200, 300), secs("Cuire 20 min, 180 °C, puis 5 min"))
    }

    @Test
    fun `returns the label as written and its position`() {
        val d = detectTimers("Cuire 20 min.")[0]
        assertEquals("20 min", d.label)
        assertEquals("20 min", "Cuire 20 min.".substring(d.start, d.end))
    }

    // formatting

    @Test
    fun `formats a countdown`() {
        assertEquals("1:05", formatClock(65.0))
        assertEquals("1:02:05", formatClock(3725.0))
        assertEquals("0:00", formatClock(0.0))
    }

    @Test
    fun `formats a duration in minutes`() {
        assertEquals("45 min", formatDuration(45))
        assertEquals("1 h 20", formatDuration(80))
        assertEquals("2 h", formatDuration(120))
    }
}
