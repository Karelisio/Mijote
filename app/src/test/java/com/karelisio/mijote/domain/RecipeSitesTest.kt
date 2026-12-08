package com.karelisio.mijote.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Port of v1 (tag v1.2.0) `tests/config/recipeSites.test.ts`. */
class RecipeSitesTest {
    @Test
    fun `opens Marmiton by default with an encoded search`() {
        assertEquals("marmiton", DEFAULT_SITE.id)
        assertEquals(
            "https://www.marmiton.org/recettes/recherche.aspx?aqt=tarte%20aux%20pommes%20%26%20cr%C3%A8me",
            DEFAULT_SITE.search?.invoke("tarte aux pommes & crème"),
        )
    }

    @Test
    fun `only lists https sites with unique ids`() {
        assertEquals(RECIPE_SITES.size, RECIPE_SITES.map { it.id }.toSet().size)
        for (s in RECIPE_SITES) assertTrue(s.home.startsWith("https://"))
        assertEquals("marmiton.org", siteHost(DEFAULT_SITE))
    }
}
