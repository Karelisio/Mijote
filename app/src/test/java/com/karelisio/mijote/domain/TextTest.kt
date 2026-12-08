package com.karelisio.mijote.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TextTest {
    @Test
    fun normalizesLikeV1() {
        assertEquals("oeufs brouilles", normalizeText("  Œufs Brouillés "))
        assertEquals("creme brulee", normalizeText("Crème brûlée"))
        assertEquals("boeuf aeon", normalizeText("Bœuf ÆON"))
        assertEquals("garcon", normalizeText("garçon"))
    }

    @Test
    fun buildsAPrefixQueryOfEveryToken() {
        assertEquals("poulet* coco*", buildFtsQuery("Poulet, coco !"))
        assertEquals("oeufs*", buildFtsQuery("Œufs"))
        assertEquals("l* huile*", buildFtsQuery("l’huile"))
        assertNull(buildFtsQuery("  ?! "))
        assertNull(buildFtsQuery(""))
    }

    @Test
    fun keepsOnlyHttpLinks() {
        assertEquals("https://www.marmiton.org/x", safeHttpUrl(" https://www.marmiton.org/x "))
        assertEquals("HTTP://exemple.fr/a b", safeHttpUrl("HTTP://exemple.fr/a b"))
        assertNull(safeHttpUrl("javascript:alert(1)"))
        assertNull(safeHttpUrl("file:///etc/passwd"))
        assertNull(safeHttpUrl("https://"))
        assertNull(safeHttpUrl("marmiton.org"))
        assertNull(safeHttpUrl(null))
    }

    @Test
    fun resolvesTheLanguageLikeV1() {
        assertEquals("en", resolveLang("en", "fr"))
        assertEquals("fr", resolveLang("system", "fr"))
        assertEquals("en", resolveLang("system", "en"))
        assertEquals("fr", resolveLang("system", "de"))
    }

    @Test
    fun samplesMatchTheV1Seed() {
        val fr = sampleRecipes("fr", 10_000)
        assertEquals(listOf(10_000L, 9_000L, 8_000L), fr.map { it.createdAt })
        assertEquals(listOf(6, 10, 9), fr.map { r -> r.sections.sumOf { it.items.size } })
        assertEquals(listOf(4, 5, 5), fr.map { it.steps.size })
        assertEquals(listOf("Pâte brisée", "Garniture"), fr[1].sections.map { it.name })
        assertEquals(listOf("French crêpes", "Quiche Lorraine", "Coconut chicken curry"), sampleRecipes("en", 0).map { it.title })
        val ids = fr.flatMap { r -> listOf(r.id) + r.sections.flatMap { s -> listOf(s.id) + s.items.map { it.id } } + r.steps.map { it.id } }
        assertEquals(3 + 4 + 25 + 14, ids.toSet().size)
    }
}
