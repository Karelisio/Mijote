package com.karelisio.mijote.ui.recipes

import com.karelisio.mijote.domain.Recipe
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RecipeEditorViewModelTest : ViewModelTest() {
    private fun editor(id: String? = null) = track(RecipeEditorViewModel(repo, com.karelisio.mijote.data.ImageStore(context), id, "fr"))

    @Test
    fun aRecipeNeedsATitle() {
        val vm = editor()
        vm.state.await { it.loaded }
        vm.save(onSaved = { error("saved without a title") })
        assertTrue(vm.state.await { it.titleError }.titleError)
        assertEquals(0, runBlocking { database.dao().recipeCount() })
    }

    @Test
    fun createsARecipe() {
        val vm = editor()
        val sectionId = vm.state.await { it.loaded }.edit.sections.single().id
        assertFalse(vm.state.value.dirty)
        vm.update { it.copy(title = "  Pâtes au pesto ", prep = "10", tags = "rapide, Italien") }
        val first = vm.state.value.edit.sections.single().items.single().id
        vm.setIngredientText(sectionId, first, "250 g de pâtes")
        vm.addIngredient(sectionId, first)
        val second = vm.state.value.edit.sections.single().items[1].id
        assertEquals(second, vm.state.value.focusId)
        vm.setIngredientText(sectionId, second, "2 c. à soupe de pesto")
        vm.moveIngredient(sectionId, second, -1)
        vm.setStepText(vm.state.value.edit.steps.single().id, "Cuire 10 min.")
        assertTrue(vm.state.value.dirty)

        val id = awaitCallback<String> { done -> vm.save(onSaved = done) }
        val r: Recipe = assertNotNullRecipe(id)
        assertEquals("Pâtes au pesto", r.title)
        assertEquals(10, r.prepMinutes)
        assertEquals(listOf("italien", "rapide"), r.tags.sorted())
        assertEquals(listOf("pesto", "pâtes"), r.sections.single().items.map { it.name })
        assertEquals(250.0, r.sections.single().items[1].quantity)
        assertEquals("g", r.sections.single().items[1].unit)
        assertEquals(listOf("Cuire 10 min."), r.steps.map { it.text })
        assertFalse(vm.state.await { !it.saving }.dirty)
    }

    @Test
    fun editsARecipeKeepingItsHistory() {
        seedSamples()
        val original = runBlocking { database.dao().listFullRecipes() }.first()
        runBlocking { repo.markCooked(original.id) }
        val vm = editor(original.id)
        val s = vm.state.await { it.loaded }
        assertFalse(s.isNew)
        assertEquals(original.title, s.edit.title)
        assertFalse(s.dirty)
        vm.update { it.copy(title = "Nouveau titre", servings = 2) }
        vm.removeStep(vm.state.value.edit.steps.first().id)
        awaitCallback<String> { done -> vm.save(onSaved = done) }
        val r = assertNotNullRecipe(original.id)
        assertEquals("Nouveau titre", r.title)
        assertEquals(2, r.servings)
        assertEquals(original.steps.size - 1, r.steps.size)
        assertEquals(original.createdAt, r.createdAt)
        assertEquals(1, r.cookedCount)
    }

    @Test
    fun anUnknownRecipeIsNotFound() {
        val vm = editor("missing")
        assertTrue(vm.state.await { it.loaded }.notFound)
        vm.save(onSaved = { error("saved a missing recipe") })
        assertEquals(0, runBlocking { database.dao().recipeCount() })
    }

    private fun assertNotNullRecipe(id: String): Recipe = runBlocking { repo.get(id) }.also { assertNotNull(it) }!!
}
