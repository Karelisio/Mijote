package com.karelisio.mijote.ui.cooking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karelisio.mijote.data.RecipeRepository
import com.karelisio.mijote.data.settings.Settings
import com.karelisio.mijote.data.settings.SettingsRepository
import com.karelisio.mijote.domain.CookTimer
import com.karelisio.mijote.domain.Recipe
import com.karelisio.mijote.domain.detectTimers
import com.karelisio.mijote.platform.TimerController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CookingUiState(
    val loaded: Boolean = false,
    /** Null once loaded: the recipe does not exist. */
    val recipe: Recipe? = null,
    /** Servings of the detail screen; the quantities are scaled to them. */
    val servings: Int = 1,
    /** Ingredients ticked off during this cooking session. */
    val checked: Set<String> = emptySet(),
    /** "It was good, count it" was tapped. */
    val counted: Boolean = false,
    val settings: Settings = Settings(),
) {
    val factor: Double get() = recipe?.takeIf { it.servings > 0 }?.let { servings.toDouble() / it.servings } ?: 1.0
    val ingredientCount: Int get() = recipe?.sections?.sumOf { it.items.size } ?: 0
}

/** Cooking mode, as v1 `CookingPage.tsx`; [servingsArg] 0 means the recipe's own servings. */
class CookingViewModel(
    private val repo: RecipeRepository,
    settings: SettingsRepository,
    private val timers: TimerController,
    private val recipeId: String,
    private val servingsArg: Int,
) : ViewModel() {
    private val checked = MutableStateFlow(emptySet<String>())
    private val counted = MutableStateFlow(false)

    val state: StateFlow<CookingUiState> =
        combine(repo.recipe(recipeId), checked, counted, settings.settings) { r, c, done, s ->
            CookingUiState(true, r, servingsArg.takeIf { it > 0 } ?: r?.servings ?: 1, c, done, s)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CookingUiState())

    /** This recipe's timers. */
    val recipeTimers: StateFlow<List<CookTimer>> = timers.state.map { s -> s.timers.filter { it.recipeId == recipeId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val ringing: StateFlow<Set<Int>> get() = timers.ringing

    fun toggleIngredient(id: String) {
        checked.value = checked.value.let { if (id in it) it - id else it + id }
    }

    fun startTimer(seconds: Int, label: String): CookTimer? {
        val recipe = state.value.recipe ?: return null
        return timers.start(label, recipe.id, recipe.title, seconds)
    }

    /** The first duration found in step [index] (voice command "timer"), labelled by [label]; null when there is none. */
    fun startStepTimer(index: Int, label: (stepNumber: Int, duration: String) -> String): CookTimer? {
        val step = state.value.recipe?.steps?.getOrNull(index) ?: return null
        val found = detectTimers(step.text).firstOrNull() ?: return null
        return startTimer(found.seconds, label(index + 1, found.label))
    }

    fun pause(id: Int) = timers.pause(id)

    fun resume(id: Int) = timers.resume(id)

    fun addMinute(id: Int) = timers.addMinute(id)

    fun cancel(id: Int) = timers.cancel(id)

    fun markCooked() {
        if (counted.value) return
        counted.value = true
        viewModelScope.launch { repo.markCooked(recipeId) }
    }
}
