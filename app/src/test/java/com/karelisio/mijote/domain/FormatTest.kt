package com.karelisio.mijote.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class FormatTest {
    private val fr = ShareLabels(
        servings = { n -> if (n > 1) "Pour $n personnes" else "Pour $n personne" },
        prep = "Préparation",
        cook = "Cuisson",
        ingredients = "Ingrédients",
        steps = "Préparation",
        notes = "Notes",
        footer = "Partagé depuis Mijote",
    )

    private val recipe = Recipe(
        id = "r",
        title = "Crêpes",
        servings = 4,
        prepMinutes = 10,
        cookMinutes = 0,
        notes = "  Bon appétit  ",
        sourceUrl = "https://example.com/crepes",
        sections = listOf(
            IngredientSection("s1", "", listOf(Ingredient("i1", 250.0, unit = "g", name = "farine"), Ingredient("i2", 3.0, name = "œufs", note = "frais"))),
            IngredientSection("s2", "Garniture", listOf(Ingredient("i3", name = "sucre"))),
        ),
        steps = listOf(Step("a", "Mélanger."), Step("b", "Cuire 2 min.")),
    )

    @Test
    fun recipeToTextScalesAndSkipsEmptyParts() {
        val expected = listOf(
            "🍲 Crêpes", "", "Pour 8 personnes · Préparation 10 min", "", "🧺 Ingrédients",
            "• 500 g farine", "• 6 œufs (frais)", "", "Garniture :", "• sucre", "",
            "👩‍🍳 Préparation", "1. Mélanger.", "2. Cuire 2 min.", "", "📝 Notes", "Bon appétit", "",
            "https://example.com/crepes", "", "— Partagé depuis Mijote",
        ).joinToString("\n")
        assertEquals(expected, recipeToText(recipe, fr, "fr", servings = 8))
    }

    @Test
    fun recipeToTextWithoutNotesNorSource() {
        val text = recipeToText(recipe.copy(notes = " ", sourceUrl = null, prepMinutes = null), fr, "fr")
        assertEquals(
            listOf(
                "🍲 Crêpes", "", "Pour 4 personnes", "", "🧺 Ingrédients", "• 250 g farine", "• 3 œufs (frais)", "",
                "Garniture :", "• sucre", "", "👩‍🍳 Préparation", "1. Mélanger.", "2. Cuire 2 min.", "", "— Partagé depuis Mijote",
            ).joinToString("\n"),
            text,
        )
    }

    @Test
    fun formatsMegabytesLikeToFixed() {
        assertEquals("1,4 Mo", formatMegabytes(1_468_006, "fr"))
        assertEquals("1.4 MB", formatMegabytes(1_468_006, "en"))
        assertEquals("0,0 Mo", formatMegabytes(0, "fr"))
        assertEquals("2.5 MB", formatMegabytes(2_621_440, "en"))
        // toFixed(1) rounds half up: 0.05 MB → "0.1".
        assertEquals("0.1 MB", formatMegabytes(52_429, "en"))
    }
}
