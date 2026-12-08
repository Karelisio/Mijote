package com.karelisio.mijote.ui.recipes

import com.karelisio.mijote.data.settings.RecipeView
import com.karelisio.mijote.domain.EMPTY_FILTERS
import com.karelisio.mijote.domain.RecipeFilters
import com.karelisio.mijote.domain.RecipeSort
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RecipesViewModelTest : ViewModelTest() {
    private fun vm() = track(RecipesViewModel(repo, settings)).also { seedSamples() }

    private fun RecipesUiState.titles() = results.map { it.title }

    @Test
    fun listsEveryRecipeMostRecentFirst() {
        val vm = vm()
        val s = vm.state.await { it.loaded && it.all.size == 3 }
        assertEquals(3, s.results.size)
        assertEquals(s.all.sortedByDescending { it.updatedAt }.map { it.id }, s.results.map { it.id })
        assertTrue(!s.narrowed)
    }

    @Test
    fun searchesAsYouTypeIgnoringAccents() {
        val vm = vm()
        vm.state.await { it.all.size == 3 }
        vm.setQuery("crepe")
        assertEquals(listOf("Crêpes de la Chandeleur"), vm.state.await { it.query == "crepe" && it.results.size == 1 }.titles())
        vm.setQuery("lait de coco")
        assertEquals(listOf("Curry de poulet au lait de coco"), vm.state.await { it.results.size == 1 && it.titles()[0].startsWith("Curry") }.titles())
        vm.setQuery("introuvable")
        assertTrue(vm.state.await { it.query == "introuvable" && it.results.isEmpty() }.narrowed)
        vm.setQuery("")
        vm.state.await { it.query.isEmpty() && it.results.size == 3 }
    }

    @Test
    fun filtersByCategoryFavoriteAndTime() {
        val vm = vm()
        val all = vm.state.await { it.all.size == 3 }.all
        val category = all.first().category
        vm.setFilters(RecipeFilters(categories = listOf(category)))
        val expected = all.filter { it.category == category }.map { it.id }.toSet()
        assertEquals(expected, vm.state.await { it.filterCount == 1 }.results.map { it.id }.toSet())

        vm.setFilters(EMPTY_FILTERS)
        val target = all.first { !it.favorite }
        vm.toggleFavorite(target)
        val favorites = vm.state.await { s -> s.all.any { it.id == target.id && it.favorite } }.all.filter { it.favorite }.map { it.id }.toSet()
        vm.selectScope(SCOPE_FAVORITES)
        assertEquals(favorites, vm.state.await { it.scope == SCOPE_FAVORITES }.results.map { it.id }.toSet())
        vm.selectScope(SCOPE_FAVORITES)
        assertEquals(3, vm.state.await { it.scope == SCOPE_ALL }.results.size)

        vm.setFilters(RecipeFilters(maxMinutes = 30))
        val quick = all.filter { ((it.prepMinutes ?: 0) + (it.cookMinutes ?: 0)).let { m -> (it.prepMinutes != null || it.cookMinutes != null) && m <= 30 } }
        assertEquals(quick.map { it.id }.toSet(), vm.state.await { it.filters.maxMinutes == 30 }.results.map { it.id }.toSet())
        assertEquals(quick.size, vm.state.value.preview(RecipeFilters(maxMinutes = 30)))
    }

    @Test
    fun sortsAndTogglesTheView() {
        val vm = vm()
        vm.state.await { it.all.size == 3 }
        vm.setSort(RecipeSort.TITLE)
        assertEquals(
            listOf("Crêpes de la Chandeleur", "Curry de poulet au lait de coco", "Quiche lorraine"),
            vm.state.await { it.sort == RecipeSort.TITLE }.titles(),
        )
        vm.toggleView()
        vm.state.await { it.view == RecipeView.List }
        assertEquals(RecipeView.List, runBlocking { settings.settings.first().recipeView })
    }

    @Test
    fun collectionsScopeTheList() {
        val vm = vm()
        val all = vm.state.await { it.all.size == 3 }.all
        vm.createCollection("  Hiver  ")
        val c = vm.state.await { it.collections.size == 1 }.collections.single()
        assertEquals("Hiver", c.name)
        runBlocking { repo.setRecipeCollections(all[0].id, listOf(c.id)) }
        vm.selectScope(c.id)
        assertEquals(listOf(all[0].id), vm.state.await { it.scope == c.id && it.results.size == 1 }.results.map { it.id })
        vm.renameCollection(c.id, "Été")
        vm.state.await { s -> s.collections.single().name == "Été" }
        vm.deleteCollection(c.id)
        val s = vm.state.await { it.collections.isEmpty() }
        assertEquals(SCOPE_ALL, s.scope)
        assertEquals(3, s.results.size)
    }

    @Test
    fun deletesWithUndo() {
        val vm = vm()
        val target = vm.state.await { it.all.size == 3 }.all.first()
        val deleted = awaitCallback { done -> vm.delete(target.id, done) }
        assertEquals(target.id, deleted.recipe.id)
        vm.state.await { it.all.size == 2 }
        assertNull(runBlocking { repo.get(target.id) })
        runBlocking { repo.restore(deleted) }
        vm.state.await { it.all.size == 3 }
    }

    @Test
    fun randomPicksAResult() {
        val vm = vm()
        vm.state.await { it.all.size == 3 }
        vm.setQuery("quiche")
        val s = vm.state.await { it.results.size == 1 }
        assertEquals(s.results.single().id, vm.randomRecipeId())
    }
}
