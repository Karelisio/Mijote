package com.karelisio.mijote.ui.planner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karelisio.mijote.data.PlanRepository
import com.karelisio.mijote.data.RecipeRepository
import com.karelisio.mijote.data.RemovedMeal
import com.karelisio.mijote.data.ShoppingRepository
import com.karelisio.mijote.data.db.PrepReminderEntity
import com.karelisio.mijote.domain.MEAL_SLOTS
import com.karelisio.mijote.domain.MealPlanEntry
import com.karelisio.mijote.domain.PrepKind
import com.karelisio.mijote.domain.RecipeSummary
import com.karelisio.mijote.domain.ShoppingDraft
import com.karelisio.mijote.domain.addDays
import com.karelisio.mijote.domain.defaultReminderAt
import com.karelisio.mijote.domain.startOfWeek
import com.karelisio.mijote.domain.suggestPrep
import com.karelisio.mijote.domain.toIsoDate
import com.karelisio.mijote.domain.weekDays
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PlannerUiState(
    val loaded: Boolean = false,
    val monday: String = "",
    val today: String = "",
    val meals: List<MealPlanEntry> = emptyList(),
    /** Recipes by id (titles and photos of the planned meals). */
    val recipes: Map<String, RecipeSummary> = emptyMap(),
    /** Reminders by meal id. */
    val reminders: Map<String, PrepReminderEntity> = emptyMap(),
) {
    val days: List<String> get() = if (monday.isEmpty()) emptyList() else weekDays(monday)
    val isCurrentWeek: Boolean get() = today in days
    val hasRecipes: Boolean get() = meals.any { it.recipeId != null }

    /** The recipe picker's order: favorites, then most recently cooked (v1 `AddMealSheet`). */
    val pickable: List<RecipeSummary>
        get() = recipes.values.sortedWith(compareByDescending<RecipeSummary> { it.favorite }.thenByDescending { it.lastCookedAt ?: 0 })
}

/** Initial values of the reminder sheet: an existing reminder's, else the defaults for the meal. */
data class ReminderDraft(val mealId: String, val at: Long, val text: String?, val kind: PrepKind?, val existing: Boolean)

@OptIn(ExperimentalCoroutinesApi::class)
class PlannerViewModel(
    private val plan: PlanRepository,
    private val recipes: RecipeRepository,
    private val shopping: ShoppingRepository,
    private val clock: () -> Long = System::currentTimeMillis,
) : ViewModel() {
    private val monday = MutableStateFlow(startOfWeek(toIsoDate(clock())))

    private val meals = monday.flatMapLatest { m -> plan.meals(m, addDays(m, 6)).map { m to it } }

    val state: StateFlow<PlannerUiState> =
        combine(meals, recipes.summaries, plan.reminders) { (m, list), summaries, reminders ->
            // By day, then breakfast, lunch, dinner (the database sorts slots by name), then position.
            val meals = list.sortedWith(compareBy({ it.date }, { MEAL_SLOTS.indexOf(it.slot) }))
            PlannerUiState(true, m, toIsoDate(clock()), meals, summaries.associateBy { it.id }, reminders)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlannerUiState())

    fun previousWeek() = monday.update(-7)

    fun nextWeek() = monday.update(7)

    fun thisWeek() {
        monday.value = startOfWeek(toIsoDate(clock()))
    }

    private fun MutableStateFlow<String>.update(days: Int) {
        value = addDays(value, days)
    }

    /** Adds a meal; [onAdded] gets its id and the preparation its recipe asks for, if any. */
    fun add(date: String, slot: String, recipeId: String?, text: String, servings: Int?, onAdded: (String, PrepKind?) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            val id = plan.add(date, slot, recipeId, text, servings)
            onAdded(id, recipeId?.let { recipes.get(it) }?.let { r -> suggestPrep(r.steps.map { it.text }) })
        }
    }

    fun remove(meal: MealPlanEntry, onRemoved: (RemovedMeal) -> Unit) {
        viewModelScope.launch { plan.remove(meal.id)?.let(onRemoved) }
    }

    fun restore(removed: RemovedMeal) {
        viewModelScope.launch { plan.restore(removed) }
    }

    fun move(meal: MealPlanEntry, up: Boolean) {
        viewModelScope.launch { plan.move(meal.id, up) }
    }

    /** Ingredients of the week's recipes at their planned servings (shopping list, Mago). */
    fun weekDrafts(onReady: (List<ShoppingDraft>) -> Unit) {
        val m = monday.value
        viewModelScope.launch { onReady(plan.drafts(m, addDays(m, 6))) }
    }

    /** "Build shopping list": merged into the list; [onDone] gets the number of lines added or changed. */
    fun generateList(onDone: (Int) -> Unit) = weekDrafts { drafts -> viewModelScope.launch { onDone(shopping.addDrafts(drafts)) } }

    fun reminderDraft(meal: MealPlanEntry, onReady: (ReminderDraft) -> Unit) {
        viewModelScope.launch {
            val existing = state.value.reminders[meal.id]
            val kind = meal.recipeId?.let { recipes.get(it) }?.let { r -> suggestPrep(r.steps.map { it.text }) }
            onReady(
                if (existing != null) ReminderDraft(meal.id, existing.at, existing.text, kind, true)
                else ReminderDraft(meal.id, defaultReminderAt(meal.date, clock()), null, kind, false),
            )
        }
    }

    fun reminderDraft(mealId: String, onReady: (ReminderDraft) -> Unit) {
        viewModelScope.launch {
            val meal = plan.mealEntry(mealId) ?: return@launch
            reminderDraft(meal, onReady)
        }
    }

    fun setReminder(mealId: String, at: Long, text: String) {
        viewModelScope.launch { plan.setReminder(mealId, at, text) }
    }

    fun clearReminder(mealId: String) {
        viewModelScope.launch { plan.clearReminder(mealId) }
    }
}
