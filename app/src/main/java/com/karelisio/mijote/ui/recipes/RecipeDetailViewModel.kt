package com.karelisio.mijote.ui.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karelisio.mijote.data.DeletedRecipe
import com.karelisio.mijote.data.PlanRepository
import com.karelisio.mijote.data.RecipeRepository
import com.karelisio.mijote.data.ShoppingRepository
import com.karelisio.mijote.domain.Collection
import com.karelisio.mijote.domain.PrepKind
import com.karelisio.mijote.domain.Recipe
import com.karelisio.mijote.domain.defaultReminderAt
import com.karelisio.mijote.domain.recipeToDrafts
import com.karelisio.mijote.domain.suggestPrep
import com.karelisio.mijote.platform.TimerController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RecipeDetailUiState(
    val loaded: Boolean = false,
    /** Null once loaded: the recipe does not exist (deleted, stale link). */
    val recipe: Recipe? = null,
    /** Servings shown, quantities scaled to them. */
    val servings: Int = 4,
    val collections: List<Collection> = emptyList(),
    val collectionIds: List<String> = emptyList(),
)

class RecipeDetailViewModel(
    private val repo: RecipeRepository,
    private val timers: TimerController,
    private val id: String,
    private val plan: PlanRepository,
    private val shopping: ShoppingRepository,
    private val clock: () -> Long = System::currentTimeMillis,
) : ViewModel() {
    /** Set from the recipe once, not at every reload (favorite, rating, cooked…), as v1. */
    private val servings = MutableStateFlow<Int?>(null)

    private val recipe = repo.recipe(id).onEach { r -> if (r != null && servings.value == null) servings.value = r.servings }

    val state: StateFlow<RecipeDetailUiState> =
        combine(recipe, servings, repo.collections, repo.collectionIds(id)) { r, s, collections, ids ->
            RecipeDetailUiState(true, r, s ?: r?.servings ?: 4, collections, ids)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecipeDetailUiState())

    fun setServings(n: Int) {
        servings.value = n.coerceIn(1, 99)
    }

    /** A timer chip of a step (v1 `startStepTimer`). */
    fun startTimer(seconds: Int, label: String) {
        val r = state.value.recipe ?: return
        timers.start(label, r.id, r.title, seconds)
    }

    fun toggleFavorite() {
        val r = state.value.recipe ?: return
        viewModelScope.launch { repo.setFavorite(id, !r.favorite) }
    }

    fun setRating(rating: Int) {
        viewModelScope.launch { repo.setRating(id, rating) }
    }

    fun markCooked(onDone: () -> Unit) {
        viewModelScope.launch {
            repo.markCooked(id)
            onDone()
        }
    }

    fun duplicate(copySuffix: String, onDone: (String) -> Unit) {
        viewModelScope.launch { repo.duplicate(id, copySuffix)?.let(onDone) }
    }

    fun delete(onDeleted: (DeletedRecipe) -> Unit) {
        viewModelScope.launch { repo.delete(id)?.let(onDeleted) }
    }

    fun toggleCollection(collectionId: String) {
        val ids = state.value.collectionIds
        viewModelScope.launch { repo.setRecipeCollections(id, if (collectionId in ids) ids - collectionId else ids + collectionId) }
    }

    /** A new collection, with this recipe in it. */
    fun createCollection(name: String) {
        viewModelScope.launch {
            val created = repo.createCollection(name)
            repo.setRecipeCollections(id, state.value.collectionIds + created)
        }
    }

    /** "Shopping": the ingredients at the servings shown; [onDone] gets the lines added or changed. */
    fun addToShopping(onDone: (Int) -> Unit) {
        val r = state.value.recipe ?: return
        val servings = state.value.servings
        viewModelScope.launch { onDone(shopping.addDrafts(recipeToDrafts(r, servings))) }
    }

    /** "Plan": [onAdded] gets the meal id and the preparation the recipe asks for ahead, if any. */
    fun addToPlan(date: String, slot: String, servings: Int, onAdded: (String, PrepKind?) -> Unit) {
        val r = state.value.recipe ?: return
        viewModelScope.launch { onAdded(plan.add(date, slot, r.id, "", servings), suggestPrep(r.steps.map { it.text })) }
    }

    /** The suggested reminder, at its default time (the evening before at 20:00); [onDone] gets the time. */
    fun remindBefore(mealId: String, date: String, text: String, onDone: (Long) -> Unit) {
        val at = defaultReminderAt(date, clock())
        viewModelScope.launch {
            plan.setReminder(mealId, at, text)
            onDone(at)
        }
    }
}
