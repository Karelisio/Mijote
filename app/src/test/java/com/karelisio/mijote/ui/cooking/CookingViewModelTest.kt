package com.karelisio.mijote.ui.cooking

import com.karelisio.mijote.data.TimerStore
import com.karelisio.mijote.domain.Ingredient
import com.karelisio.mijote.domain.IngredientSection
import com.karelisio.mijote.domain.Recipe
import com.karelisio.mijote.domain.Step
import com.karelisio.mijote.platform.TimerController
import com.karelisio.mijote.ui.recipes.ViewModelTest
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.TestScope
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class CookingViewModelTest : ViewModelTest() {
    private val now = 1_700_000_000_000L
    private val timers by lazy { TimerController(context, TimerStore(File(context.filesDir, "vm-timers.json")), { true }, TestScope(), { now }) }

    private val recipe = Recipe(
        id = "r1",
        title = "Pâtes",
        servings = 2,
        sections = listOf(
            IngredientSection(
                "s1",
                items = listOf(Ingredient("i1", 200.0, unit = "g", name = "pâtes"), Ingredient("i2", 1.0, name = "oignon")),
            ),
        ),
        steps = listOf(Step("st1", "Émincer l'oignon."), Step("st2", "Cuire les pâtes 10 min puis égoutter.")),
    )

    private fun vm(servings: Int = 0): CookingViewModel {
        runBlocking { database.dao().saveRecipe(recipe) }
        return track(CookingViewModel(repo, settings, timers, recipe.id, servings))
    }

    @Test
    fun stepsAndServingsOfTheRecipe() {
        val s = vm().state.await { it.loaded }
        assertEquals(listOf("Émincer l'oignon.", "Cuire les pâtes 10 min puis égoutter."), s.recipe!!.steps.map { it.text })
        // Servings 0: the recipe's own.
        assertEquals(2, s.servings)
        assertEquals(1.0, s.factor, 0.0)
        assertEquals(2, s.ingredientCount)
        // From the detail screen: quantities scaled to its servings.
        assertEquals(2.0, vm(servings = 4).state.await { it.loaded }.factor, 0.0)
        assertTrue(s.settings.keepScreenOn)
    }

    @Test
    fun unknownRecipeIsLoadedAsNull() {
        val vm = track(CookingViewModel(repo, settings, timers, "missing", 0))
        assertNull(vm.state.await { it.loaded }.recipe)
    }

    @Test
    fun ingredientsAreTickedOffForTheSession() {
        val vm = vm()
        vm.state.await { it.loaded }
        vm.toggleIngredient("i1")
        vm.toggleIngredient("i2")
        vm.toggleIngredient("i2")
        assertEquals(setOf("i1"), vm.state.await { it.checked == setOf("i1") }.checked)
    }

    @Test
    fun stepTimersAreStartedForTheRecipe() {
        val vm = vm()
        vm.state.await { it.loaded }
        // The first step has no duration.
        assertNull(vm.startStepTimer(0) { n, d -> "Étape $n · $d" })
        val t = vm.startStepTimer(1) { n, d -> "Étape $n · $d" }!!
        assertEquals("Étape 2 · 10 min", t.label)
        assertEquals("r1", t.recipeId)
        assertEquals("Pâtes", t.recipeTitle)
        assertEquals(now + 600_000, t.endAt)

        vm.startTimer(300, "Minuteur")
        val listed = vm.recipeTimers.await { it.size == 2 }
        assertEquals(listOf("Étape 2 · 10 min", "Minuteur"), listed.map { it.label })
        vm.pause(t.id)
        assertTrue(vm.recipeTimers.await { list -> list.first().paused }.first().paused)
        vm.cancel(t.id)
        assertEquals(listOf("Minuteur"), vm.recipeTimers.await { it.size == 1 }.map { it.label })
        // Another recipe's timers are not listed here.
        timers.start("x", "other", "Autre", 60)
        assertEquals(3, timers.state.value.nextId - 1)
        assertEquals(1, vm.recipeTimers.value.size)
    }

    @Test
    fun finishingCountsTheRecipeAsCookedOnce() {
        val vm = vm()
        vm.state.await { it.loaded }
        vm.markCooked()
        vm.markCooked()
        assertTrue(vm.state.await { it.counted && it.recipe?.cookedCount == 1 }.counted)
        assertEquals(1, runBlocking { repo.get("r1")!!.cookedCount })
    }
}
