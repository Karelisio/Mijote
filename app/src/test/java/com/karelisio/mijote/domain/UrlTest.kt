package com.karelisio.mijote.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Port of v1 (tag v1.2.0) `tests/lib/url.test.ts` (safeHttpUrl, normalizeSourceUrl and the editor save). */
class UrlTest {
    // safeHttpUrl

    @Test
    fun `keeps absolute http(s) URLs`() {
        assertEquals("https://www.marmiton.org/recettes/x.aspx", safeHttpUrl("https://www.marmiton.org/recettes/x.aspx"))
        assertEquals("http://blog.example.com/a?b=1", safeHttpUrl(" http://blog.example.com/a?b=1 "))
        assertEquals("HTTPS://EXAMPLE.COM", safeHttpUrl("HTTPS://EXAMPLE.COM"))
    }

    @Test
    fun `rejects other schemes and junk`() {
        for (bad in listOf(
            "javascript:alert(1)",
            " JavaScript:alert(document.cookie)",
            "data:text/html,<script>alert(1)</script>",
            "file:///data/data/com.karelisio.mijote",
            "intent://scan#Intent;scheme=zxing;end",
            "https://",
            "marmiton.org",
            "",
            null,
        )) {
            assertNull(bad, safeHttpUrl(bad))
        }
    }

    // normalizeSourceUrl

    @Test
    fun `adds https to a bare domain and keeps full URLs`() {
        assertEquals("https://marmiton.org/recettes/tarte", normalizeSourceUrl("marmiton.org/recettes/tarte"))
        assertEquals("https://www.750g.com", normalizeSourceUrl("www.750g.com"))
        assertEquals("http://example.fr/x", normalizeSourceUrl("http://example.fr/x"))
    }

    @Test
    fun `drops other schemes and free text`() {
        assertNull(normalizeSourceUrl("javascript:alert(1)"))
        assertNull(normalizeSourceUrl("JAVASCRIPT://%0aalert(1)"))
        assertNull(normalizeSourceUrl("Livre de Mamie"))
        assertNull(normalizeSourceUrl("   "))
    }

    @Test
    fun `keeps an ingredient line the parser could not name when the editor saves`() {
        val empty = emptyState()
        val state = empty.copy(
            title = "Tarte",
            sections = listOf(empty.sections[0].copy(items = listOf(ingredientFromText("250 g"), ingredientFromText("10 noix")))),
        )
        assertEquals(listOf("250 g", "noix"), recipeFromState(state, null).sections[0].items.map { it.name })
    }

    @Test
    fun `is applied when the editor saves`() {
        val state = emptyState().copy(title = "Tarte", sourceUrl = "javascript:alert(1)")
        assertNull(recipeFromState(state, null).sourceUrl)
        assertEquals("https://marmiton.org/tarte", recipeFromState(state.copy(sourceUrl = "marmiton.org/tarte"), null).sourceUrl)
    }
}
