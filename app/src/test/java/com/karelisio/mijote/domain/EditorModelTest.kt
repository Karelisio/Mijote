package com.karelisio.mijote.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EditorModelTest {
    private val recipe = Recipe(
        id = "r",
        title = "Quiche",
        photo = "images/q.jpg",
        servings = 6,
        prepMinutes = 15,
        cookMinutes = null,
        difficulty = "easy",
        category = "main",
        sourceUrl = "https://example.com/q",
        notes = "Note",
        tags = listOf("four", "rapide"),
        sections = listOf(
            IngredientSection(
                "s",
                "Pâte",
                listOf(Ingredient("i1", 200.0, unit = "g", name = "farine", note = "tamisée"), Ingredient("i2", 2.0, 3.0, name = "œufs")),
            ),
        ),
    )

    @Test
    fun stateFromRecipeFormatsEachLine() {
        val s = stateFromRecipe(recipe, "fr")
        assertEquals("Quiche", s.title)
        assertEquals("images/q.jpg", s.photo)
        assertEquals(6, s.servings)
        assertEquals("15", s.prep)
        assertEquals("", s.cook)
        assertEquals("easy", s.difficulty)
        assertEquals("four, rapide", s.tags)
        assertEquals("https://example.com/q", s.sourceUrl)
        val sec = s.sections.single()
        assertEquals("s" to "Pâte", sec.id to sec.name)
        assertEquals(listOf("200 g farine (tamisée)", "2–3 œufs"), sec.items.map { it.text })
        assertEquals(listOf("i1", "i2"), sec.items.map { it.id })
        assertEquals(recipe.sections[0].items[0].data(), sec.items[0].data)
        // A recipe without steps gets one empty step to type in.
        assertEquals(listOf(""), s.steps.map { it.text })
    }

    @Test
    fun stateFromRecipeRoundTrips() {
        val back = recipeFromState(stateFromRecipe(recipe, "fr"), recipe, now = 99)
        assertEquals(recipe.copy(updatedAt = 99), back)
    }

    @Test
    fun stateFromImportedFillsTheGaps() {
        val s = stateFromImported(
            ImportedRecipe(
                title = "Tarte aux pommes",
                servings = null,
                cookMinutes = 35,
                tags = listOf("automne"),
                sections = listOf(ImportedSection("", listOf("3 pommes", "1 pâte brisée"))),
                steps = listOf("Éplucher.", "Cuire 35 min."),
            ),
        )
        assertEquals(4, s.servings)
        assertEquals("", s.prep)
        assertEquals("35", s.cook)
        assertEquals(guessCategoryFromTitle("Tarte aux pommes") ?: "main", s.category)
        assertEquals("automne", s.tags)
        assertNull(s.photo)
        assertEquals(listOf("3 pommes", "1 pâte brisée"), s.sections.single().items.map { it.text })
        assertEquals(3.0, s.sections.single().items[0].data.quantity)
        assertEquals(listOf("Éplucher.", "Cuire 35 min."), s.steps.map { it.text })
    }

    @Test
    fun stateFromImportedWithNothingHasOneEmptyLineAndStep() {
        val s = stateFromImported(ImportedRecipe(title = "Truc", category = "drink"))
        assertEquals("drink", s.category)
        assertEquals(listOf(""), s.sections.single().items.map { it.text })
        assertEquals(listOf(""), s.steps.map { it.text })
    }

    @Test
    fun duplicateHasNewIdsAndNoHistory() {
        val r = recipe.copy(cookedCount = 3, lastCookedAt = 5, steps = listOf(Step("st", "Cuire")))
        val copy = duplicateRecipe(r, "(copie)", now = 42)
        assertEquals("Quiche (copie)", copy.title)
        assertEquals(0, copy.cookedCount)
        assertNull(copy.lastCookedAt)
        assertEquals(42L, copy.createdAt)
        assertNotEquals(r.id, copy.id)
        assertTrue(copy.sections.flatMap { s -> s.items.map { it.id } + s.id }.none { it in setOf("s", "i1", "i2") })
        assertNotEquals("st", copy.steps.single().id)
        assertEquals("images/q.jpg", copy.photo)
    }
}
