package com.karelisio.mijote.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone
import kotlin.random.Random

class MealWidgetTest {
    private val quiche = RecipeSummary("r1", "Quiche", photo = "images/q.jpg", category = "main")
    private val tarte = RecipeSummary("r2", "Tarte", category = "dessert")
    private val soupe = RecipeSummary("r3", "Soupe", category = "starter")
    private val recipes = listOf(quiche, tarte, soupe)
    private val day = "2026-12-08"

    private fun meal(slot: String, recipeId: String? = null, text: String = "") = MealPlanEntry("m-$slot-$recipeId-$text", day, slot, recipeId, text)

    @Test
    fun `shows lunch until 15h then dinner`() {
        val meals = listOf(meal("breakfast", "r3"), meal("lunch", "r1"), meal("dinner", text = " Restes "))
        assertEquals(MealWidgetContent.Planned("lunch", "Quiche", "r1", "images/q.jpg", "main"), mealWidgetContent(meals, recipes, 9, null))
        assertEquals(MealWidgetContent.Planned("lunch", "Quiche", "r1", "images/q.jpg", "main"), mealWidgetContent(meals, recipes, 14, null))
        assertEquals(MealWidgetContent.Planned("dinner", "Restes", null, null, "other"), mealWidgetContent(meals, recipes, 15, null))
        // No lunch planned: tonight's dinner already in the morning.
        assertEquals(
            MealWidgetContent.Planned("dinner", "Tarte", "r2", null, "dessert"),
            mealWidgetContent(listOf(meal("dinner", "r2")), recipes, 8, null),
        )
    }

    @Test
    fun `suggests a recipe when nothing usable is planned`() {
        // A meal whose recipe was deleted (and no text) does not count; neither does breakfast.
        val meals = listOf(meal("lunch", "gone"), meal("breakfast", "r1"))
        assertEquals(MealWidgetContent.Suggestion(tarte), mealWidgetContent(meals, recipes, 10, "r2"))
        // The picked recipe was deleted: one at random.
        val random = mealWidgetContent(meals, recipes, 20, "gone", Random(7))
        assertEquals(true, random is MealWidgetContent.Suggestion && random.recipe in recipes)
        assertEquals(MealWidgetContent.Empty, mealWidgetContent(meals, emptyList(), 10, null))
        assertEquals(MealWidgetContent.Empty, mealWidgetContent(emptyList(), emptyList(), 20, "r1"))
    }

    @Test
    fun `another picks a different recipe when there is a choice`() {
        repeat(20) { seed ->
            val next = pickAnotherRecipe(recipes, "r1", Random(seed))
            assertEquals(true, next == "r2" || next == "r3")
        }
        assertEquals("r1", pickAnotherRecipe(listOf(quiche), "r1"))
        assertNull(pickAnotherRecipe(emptyList(), "r1"))
    }

    @Test
    fun `refreshes at 15h then at midnight`() {
        val zone = TimeZone.getTimeZone("Europe/Paris")
        fun at(d: Int, h: Int, m: Int = 0) = Calendar.getInstance(zone).apply {
            clear()
            set(2026, Calendar.DECEMBER, d, h, m)
        }.timeInMillis
        assertEquals(at(8, 15), nextWidgetRefresh(at(8, 0, 0), zone))
        assertEquals(at(8, 15), nextWidgetRefresh(at(8, 14, 59), zone))
        assertEquals(at(9, 0), nextWidgetRefresh(at(8, 15), zone))
        assertEquals(at(9, 0), nextWidgetRefresh(at(8, 23, 59), zone))
        // Across a month end.
        assertEquals(at(32, 0), nextWidgetRefresh(at(31, 20), zone))
    }
}
