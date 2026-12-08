package com.karelisio.mijote.domain

import java.util.Calendar
import java.util.TimeZone
import kotlin.random.Random

/* Content of the "Meal of the day" home screen widget, computed apart from Glance (tested on the JVM). */

sealed interface MealWidgetContent {
    /** Today's [slot] ("lunch" or "dinner"): a recipe ([recipeId]) or a free text meal. */
    data class Planned(val slot: String, val title: String, val recipeId: String?, val photo: String?, val category: String) : MealWidgetContent

    /** Nothing planned: a recipe picked at random ("Another" picks again). */
    data class Suggestion(val recipe: RecipeSummary) : MealWidgetContent

    /** No recipe at all. */
    data object Empty : MealWidgetContent
}

/** Lunch is shown until this hour, then dinner. */
const val WIDGET_DINNER_FROM_HOUR = 15

/**
 * [todayMeals]: today's planned meals (in planner order); before [WIDGET_DINNER_FROM_HOUR] lunch
 * (or dinner when no lunch is planned), afterwards dinner. Without one, the recipe [pickedId] if it
 * still exists, else one at random.
 */
fun mealWidgetContent(
    todayMeals: List<MealPlanEntry>,
    recipes: List<RecipeSummary>,
    hour: Int,
    pickedId: String?,
    random: Random = Random.Default,
): MealWidgetContent {
    val byId = recipes.associateBy { it.id }
    val slots = if (hour < WIDGET_DINNER_FROM_HOUR) listOf("lunch", "dinner") else listOf("dinner")
    for (slot in slots) {
        val meal = todayMeals.firstOrNull { it.slot == slot && (it.recipeId in byId || it.text.isNotBlank()) } ?: continue
        val recipe = meal.recipeId?.let(byId::get)
        return if (recipe != null) {
            MealWidgetContent.Planned(slot, recipe.title, recipe.id, recipe.photo, recipe.category)
        } else {
            MealWidgetContent.Planned(slot, meal.text.trim(), null, null, "other")
        }
    }
    val picked = pickedId?.let(byId::get) ?: recipes.randomOrNull(random) ?: return MealWidgetContent.Empty
    return MealWidgetContent.Suggestion(picked)
}

/** "Another": a recipe other than [currentId] when there is a choice. */
fun pickAnotherRecipe(recipes: List<RecipeSummary>, currentId: String?, random: Random = Random.Default): String? =
    (recipes.filter { it.id != currentId }.ifEmpty { recipes }).randomOrNull(random)?.id

/** Next time the widget changes by itself: at [WIDGET_DINNER_FROM_HOUR] (lunch → dinner), else at midnight. */
fun nextWidgetRefresh(now: Long, zone: TimeZone = TimeZone.getDefault()): Long {
    val c = Calendar.getInstance(zone).apply { timeInMillis = now }
    val beforeDinner = c.get(Calendar.HOUR_OF_DAY) < WIDGET_DINNER_FROM_HOUR
    c.set(Calendar.MINUTE, 0)
    c.set(Calendar.SECOND, 0)
    c.set(Calendar.MILLISECOND, 0)
    if (beforeDinner) {
        c.set(Calendar.HOUR_OF_DAY, WIDGET_DINNER_FROM_HOUR)
    } else {
        c.add(Calendar.DAY_OF_MONTH, 1)
        c.set(Calendar.HOUR_OF_DAY, 0)
    }
    return c.timeInMillis
}
