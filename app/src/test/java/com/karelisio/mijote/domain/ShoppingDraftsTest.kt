package com.karelisio.mijote.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Recipe → shopping drafts (v1 `recipeToDrafts`), items typed or edited in the list. */
class ShoppingDraftsTest {
    private val crepes = Recipe(
        id = "r1",
        title = "Crêpes",
        servings = 4,
        sections = listOf(
            IngredientSection(
                "s1", "",
                listOf(
                    Ingredient("i1", 250.0, null, "g", "farine"),
                    Ingredient("i2", 2.0, 3.0, "", "œufs", "frais"),
                    Ingredient("i3", null, null, "", "sel"),
                ),
            ),
            IngredientSection("s2", "Garniture", listOf(Ingredient("i4", 50.0, null, "cl", "lait"))),
        ),
    )

    @Test
    fun `drafts at the recipe servings, upper bound of a range, no note`() {
        assertEquals(
            listOf(
                ShoppingDraft("farine", 250.0, "g", note = "", recipeTitle = "Crêpes"),
                ShoppingDraft("œufs", 3.0, "", note = "", recipeTitle = "Crêpes"),
                ShoppingDraft("sel", null, "", note = "", recipeTitle = "Crêpes"),
                ShoppingDraft("lait", 50.0, "cl", note = "", recipeTitle = "Crêpes"),
            ),
            recipeToDrafts(crepes),
        )
    }

    @Test
    fun `drafts scaled to other servings`() {
        val d = recipeToDrafts(crepes, 8)
        assertEquals(ShoppingDraft("farine", 500.0, "g", note = "", recipeTitle = "Crêpes"), d[0])
        assertEquals(6.0, d[1].quantity)
        assertEquals(Amount(1.0, "l"), Amount(d[3].quantity, d[3].unit))
    }

    @Test
    fun `typed item is parsed and gets an aisle`() {
        assertEquals(ShoppingDraft("citrons", 2.0, "", "produce", ""), manualDraft("  2 citrons "))
        assertEquals(ShoppingDraft("farine", 500.0, "g", "pantry", ""), manualDraft("500 g de farine"))
        assertNull(manualDraft("   "))
    }

    @Test
    fun `edited amount`() {
        assertEquals(Amount(1.5, "kg"), parseItemAmount("1,5 kg"))
        assertEquals(Amount(2.0, ""), parseItemAmount("2"))
        assertEquals(Amount(null, ""), parseItemAmount(" "))
    }

    @Test
    fun `list item back to a draft`() {
        val item = ShoppingItem("x", "farine", 450.0, "g", "pantry", "bio", false, listOf("Crêpes", "Quiche"))
        assertEquals(ShoppingDraft("farine", 450.0, "g", "pantry", "bio", "Crêpes, Quiche"), item.toDraft())
        assertNull(item.copy(recipeTitles = emptyList()).toDraft().recipeTitle)
    }
}
