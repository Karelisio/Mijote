package com.karelisio.mijote.data

import com.karelisio.mijote.domain.Ingredient
import com.karelisio.mijote.domain.IngredientSection
import com.karelisio.mijote.domain.Recipe
import com.karelisio.mijote.domain.Step
import com.karelisio.mijote.domain.buildMagoPayload
import com.karelisio.mijote.domain.buildMagoUrl
import com.karelisio.mijote.domain.decodeBase64Url
import com.karelisio.mijote.domain.recipeToDrafts
import com.karelisio.mijote.domain.toDraft
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Alarms recorded instead of scheduled. */
class FakeAlarms : ReminderAlarms {
    val scheduled = mutableMapOf<Long, Long>()

    override fun schedule(id: Long, at: Long) {
        scheduled[id] = at
    }

    override fun cancel(id: Long) {
        scheduled.remove(id)
    }
}

/** Planner and shopping list over Room: week → list, Mago payloads, reorder, reminders. */
@RunWith(RobolectricTestRunner::class)
class PlanShoppingTest : DataTest() {
    private val alarms = FakeAlarms()
    private val plan by lazy { PlanRepository(database, alarms) }
    private val shopping by lazy { ShoppingRepository(database) { 1_000L } }

    private val crepes = Recipe(
        id = "crepes", title = "Crêpes", servings = 4,
        sections = listOf(
            IngredientSection(
                "s1", "",
                listOf(Ingredient("a1", 250.0, null, "g", "farine"), Ingredient("a2", 50.0, null, "g", "beurre"), Ingredient("a3", 4.0, null, "", "œufs")),
            ),
        ),
        steps = listOf(Step("st1", "Mélanger.")),
    )
    private val quiche = Recipe(
        id = "quiche", title = "Quiche", servings = 6,
        sections = listOf(
            IngredientSection(
                "s2", "",
                listOf(Ingredient("b1", 200.0, null, "g", "farine"), Ingredient("b2", 3.0, null, "", "œufs"), Ingredient("b3", 200.0, null, "g", "lardons")),
            ),
        ),
        steps = listOf(Step("st2", "Décongeler la pâte la veille.")),
    )

    private fun planWeek() = runBlocking {
        database.dao().saveRecipe(crepes)
        database.dao().saveRecipe(quiche)
        plan.add("2026-12-07", "dinner", "crepes", "", 2)
        plan.add("2026-12-08", "lunch", null, "Restes", null)
        plan.add("2026-12-09", "lunch", "quiche", "", null)
        // Next week: not in this week's list.
        plan.add("2026-12-14", "dinner", "crepes", "", 4)
    }

    private val weekJson =
        """{"version":1,"source":"Mijote","items":[""" +
            """{"name":"farine","quantity":325,"unit":"g","category":"Pantry","note":"","recipeTitle":"Crêpes, Quiche"},""" +
            """{"name":"beurre","quantity":25,"unit":"g","category":"Laiterie","note":"","recipeTitle":"Crêpes"},""" +
            """{"name":"œufs","quantity":5,"unit":"","category":"Laiterie","note":"","recipeTitle":"Crêpes, Quiche"},""" +
            """{"name":"lardons","quantity":200,"unit":"g","category":"Viande","note":"","recipeTitle":"Quiche"}""" +
            """],"listName":"Courses"}"""

    @Test
    fun weekDraftsUseThePlannedServings() = runBlocking {
        planWeek()
        val drafts = plan.drafts("2026-12-07", "2026-12-13")
        assertEquals(recipeToDrafts(crepes, 2) + recipeToDrafts(quiche, 6), drafts)
    }

    @Test
    fun magoPayloadFromTheWeekIsTheExactV1String() = runBlocking {
        planWeek()
        val payload = buildMagoPayload(plan.drafts("2026-12-07", "2026-12-13"), "Courses", "fr")
        assertEquals(weekJson, payload.toJson())
        val url = buildMagoUrl(payload)
        assertTrue(url.startsWith("mago://import?data="))
        assertEquals(weekJson, decodeBase64Url(url.substringAfter("data=")))
    }

    @Test
    fun weekGoesToTheShoppingListMerged() = runBlocking {
        planWeek()
        assertEquals(4, shopping.addDrafts(plan.drafts("2026-12-07", "2026-12-13")))
        val items = shopping.items.first()
        assertEquals(listOf("farine", "beurre", "œufs", "lardons"), items.map { it.name })
        assertEquals(listOf("pantry", "dairy", "dairy", "meat"), items.map { it.aisle })
        assertEquals(listOf("Crêpes", "Quiche"), items[0].recipeTitles)
        assertEquals(4, shopping.remaining.first())

        // A recipe added afterwards: the same items are summed, no new line.
        assertEquals(3, shopping.addDrafts(recipeToDrafts(crepes)))
        assertEquals(listOf(575.0, 75.0, 9.0, 200.0), shopping.items.first().map { it.quantity })
    }

    @Test
    fun magoPayloadFromTheListSendsWhatIsLeft() = runBlocking {
        planWeek()
        shopping.addDrafts(plan.drafts("2026-12-07", "2026-12-13"))
        val beurre = shopping.items.first().first { it.name == "beurre" }
        shopping.toggle(beurre)
        val open = shopping.items.first().filter { !it.checked }.map { it.toDraft() }
        assertEquals(
            """{"version":1,"source":"Mijote","items":[""" +
                """{"name":"farine","quantity":325,"unit":"g","category":"Pantry","note":"","recipeTitle":"Crêpes, Quiche"},""" +
                """{"name":"œufs","quantity":5,"unit":"","category":"Laiterie","note":"","recipeTitle":"Crêpes, Quiche"},""" +
                """{"name":"lardons","quantity":200,"unit":"g","category":"Viande","note":"","recipeTitle":"Quiche"}]}""",
            buildMagoPayload(open, "  ", "fr").toJson(),
        )
        assertEquals(3, shopping.remaining.first())
    }

    @Test
    fun removedItemsComeBackOnUndo() = runBlocking {
        planWeek()
        shopping.addDrafts(plan.drafts("2026-12-07", "2026-12-13"))
        val before = shopping.items.first()
        val removed = shopping.remove(before.take(2))
        assertEquals(2, shopping.items.first().size)
        shopping.restore(removed)
        assertEquals(before, shopping.items.first())
    }

    @Test
    fun mealsAreReorderedWithinTheirSlot() = runBlocking {
        val a = plan.add("2026-12-07", "dinner", null, "A", null)
        val b = plan.add("2026-12-07", "dinner", null, "B", null)
        val c = plan.add("2026-12-07", "dinner", null, "C", null)
        plan.add("2026-12-07", "lunch", null, "Midi", null)
        plan.move(c, up = true) // A C B
        plan.move(a, up = false) // C A B
        plan.move(c, up = true) // already first: nothing changes
        plan.move(b, up = false) // already last
        val dinner = plan.meals("2026-12-07", "2026-12-07").first().filter { it.slot == "dinner" }.map { it.text }
        assertEquals(listOf("C", "A", "B"), dinner)
    }

    @Test
    fun reminderFollowsItsMeal() = runBlocking {
        planWeek()
        val meal = plan.meals("2026-12-09", "2026-12-09").first().single()
        plan.setReminder(meal.id, 5_000L, " Sortir la pâte ")
        val reminder = plan.reminders.first().getValue(meal.id)
        assertEquals("Sortir la pâte", reminder.text)
        assertEquals(mapOf(reminder.id to 5_000L), alarms.scheduled)

        // Replaced: the old alarm goes, the new one is scheduled.
        plan.setReminder(meal.id, 6_000L, "Sortir la pâte")
        val replaced = plan.reminders.first().getValue(meal.id)
        assertEquals(mapOf(replaced.id to 6_000L), alarms.scheduled)

        // Removed with its meal, back with it on Undo.
        val removed = plan.remove(meal.id)!!
        assertTrue(plan.reminders.first().isEmpty())
        assertTrue(alarms.scheduled.isEmpty())
        plan.restore(removed)
        assertEquals(replaced, plan.reminders.first().getValue(meal.id))
        assertEquals(mapOf(replaced.id to 6_000L), alarms.scheduled)

        // Shown once, then gone; a stale alarm finds nothing.
        assertEquals(meal.id, plan.reminderWithMeal(replaced.id)!!.second.id)
        plan.reminderShown(replaced.id)
        assertNull(plan.reminderWithMeal(replaced.id))
    }

    @Test
    fun deletingTheRecipeRemovesItsMealsAndTheirReminders() = runBlocking {
        planWeek()
        val meal = plan.meals("2026-12-09", "2026-12-09").first().single()
        plan.setReminder(meal.id, 5_000L, "Décongeler")
        RecipeRepository(database, ImageStore(context)).delete("quiche")
        assertTrue(plan.reminders.first().isEmpty())
    }

    @Test
    fun remindersAreScheduledAgainAfterAReboot() = runBlocking {
        planWeek()
        val meals = plan.meals("2026-12-07", "2026-12-13").first()
        plan.setReminder(meals[0].id, 5_000L, "Un")
        plan.setReminder(meals[2].id, 7_000L, "Deux")
        alarms.scheduled.clear()
        plan.rescheduleReminders()
        assertEquals(listOf(5_000L, 7_000L), alarms.scheduled.values.sorted())
    }
}
