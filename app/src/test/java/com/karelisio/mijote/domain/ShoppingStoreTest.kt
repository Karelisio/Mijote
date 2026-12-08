package com.karelisio.mijote.domain

import org.junit.Assert.assertEquals
import org.junit.Test

/** Port of the pure part of v1 (tag v1.2.0) `tests/features/shoppingStore.test.ts` (saving is the repository's job). */
class ShoppingStoreTest {
    @Test
    fun `counts added lines and saves merged recipe titles`() {
        var items = emptyList<ShoppingItem>()
        fun add(name: String, quantity: Double?, unit: String, recipeTitle: String): Int {
            val r = addDrafts(items, listOf(ShoppingDraft(name, quantity, unit, recipeTitle = recipeTitle)))
            items = r.items
            return r.added
        }
        assertEquals(1, add("sel", null, "", "Crêpes"))
        // Already on the list without a quantity: nothing new to buy, but the recipe is recorded.
        val second = addDrafts(items, listOf(ShoppingDraft("Sel", null, "", recipeTitle = "Quiche")))
        assertEquals(0, second.added)
        assertEquals(listOf("Crêpes", "Quiche"), second.changed.single().recipeTitles)
        items = second.items
        assertEquals(1, add("farine", 200.0, "g", "Quiche"))
        assertEquals(listOf("Crêpes", "Quiche"), items.first { it.name == "sel" }.recipeTitles)
        assertEquals(2, items.size)
    }
}
