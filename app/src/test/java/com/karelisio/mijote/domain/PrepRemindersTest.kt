package com.karelisio.mijote.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class PrepRemindersTest {
    private fun kind(vararg steps: String) = suggestPrep(steps.toList())

    @Test
    fun `French steps that need planning`() {
        assertEquals(PrepKind.THAW, kind("Décongeler le poulet au réfrigérateur."))
        assertEquals(PrepKind.THAW, kind("Faire décongeler les crevettes."))
        assertEquals(PrepKind.MARINATE, kind("Couper la viande.", "Laisser mariner 2 h au frais."))
        assertEquals(PrepKind.MARINATE, kind("Préparez la marinade."))
        assertEquals(PrepKind.SOAK, kind("Faire TREMPER les pois chiches."))
        assertEquals(PrepKind.OVERNIGHT, kind("Laisser reposer une nuit au frais."))
        assertEquals(PrepKind.OVERNIGHT, kind("Préparer la pâte la veille."))
        assertEquals(PrepKind.OVERNIGHT, kind("Réserver toute la nuit au réfrigérateur."))
    }

    @Test
    fun `English steps that need planning`() {
        assertEquals(PrepKind.THAW, kind("Thaw the chicken overnight."))
        assertEquals(PrepKind.THAW, kind("Defrost the prawns."))
        assertEquals(PrepKind.MARINATE, kind("Marinate the lamb for 4 hours."))
        assertEquals(PrepKind.SOAK, kind("Soak the beans."))
        assertEquals(PrepKind.OVERNIGHT, kind("Chill overnight."))
        assertEquals(PrepKind.OVERNIGHT, kind("Make the dough the day before."))
    }

    @Test
    fun `thawing first, then marinade`() {
        assertEquals(PrepKind.MARINATE, kind("Laisser mariner une nuit."))
        assertEquals(PrepKind.THAW, kind("Laisser mariner.", "Décongeler la viande la veille."))
    }

    @Test
    fun `nothing to plan`() {
        assertNull(kind("Battre les œufs.", "Cuire 2 minutes."))
        assertNull(kind("Servir les moules marinières bien chaudes."))
        assertNull(kind("Ajouter une pincée de sel marin."))
        assertNull(kind())
    }

    private val paris = TimeZone.getTimeZone("Europe/Paris")

    private fun at(y: Int, m: Int, d: Int, h: Int, min: Int = 0) =
        Calendar.getInstance(paris).apply { clear(); set(y, m - 1, d, h, min) }.timeInMillis

    @Test
    fun `default reminder is the evening before at 20h`() {
        assertEquals(at(2026, 12, 9, 20), defaultReminderAt("2026-12-10", at(2026, 12, 8, 10), paris))
        // Across a month and a daylight saving change.
        assertEquals(at(2027, 3, 28, 20), defaultReminderAt("2027-03-29", at(2027, 3, 1, 10), paris))
        assertEquals(at(2027, 2, 28, 20), defaultReminderAt("2027-03-01", at(2027, 2, 1, 10), paris))
    }

    @Test
    fun `default reminder already past is the next full hour`() {
        assertEquals(at(2026, 12, 10, 11), defaultReminderAt("2026-12-10", at(2026, 12, 10, 10, 25), paris))
        assertEquals(at(2026, 12, 10, 0), defaultReminderAt("2026-12-10", at(2026, 12, 9, 23, 59), paris))
    }
}
