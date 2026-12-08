package com.karelisio.mijote.ui.planner

import com.karelisio.mijote.data.FakeAlarms
import com.karelisio.mijote.data.PlanRepository
import com.karelisio.mijote.data.RemovedMeal
import com.karelisio.mijote.data.ShoppingRepository
import com.karelisio.mijote.domain.PrepKind
import com.karelisio.mijote.domain.ShoppingDraft
import com.karelisio.mijote.domain.Step
import com.karelisio.mijote.domain.addDays
import com.karelisio.mijote.domain.defaultReminderAt
import com.karelisio.mijote.domain.sampleRecipes
import com.karelisio.mijote.ui.recipes.ViewModelTest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
class PlannerViewModelTest : ViewModelTest() {
    private val alarms = FakeAlarms()
    private val plan by lazy { PlanRepository(database, alarms) }
    private val shopping by lazy { ShoppingRepository(database) }

    /** Wednesday 9 December 2026, 10:00 (local time). */
    private val now = Calendar.getInstance(TimeZone.getDefault()).apply { clear(); set(2026, 11, 9, 10, 0) }.timeInMillis

    private fun vm() = track(PlannerViewModel(plan, repo, shopping) { now })

    @Test
    fun opensOnTheCurrentWeekAndNavigates() {
        val vm = vm()
        val s = vm.state.await { it.loaded }
        assertEquals("2026-12-07", s.monday)
        assertEquals("2026-12-09", s.today)
        assertEquals((7..13).map { "2026-12-%02d".format(it) }, s.days)
        assertTrue(s.isCurrentWeek)
        vm.nextWeek()
        assertFalse(vm.state.await { it.monday == "2026-12-14" }.isCurrentWeek)
        vm.previousWeek()
        vm.previousWeek()
        vm.state.await { it.monday == "2026-11-30" }
        vm.thisWeek()
        vm.state.await { it.monday == "2026-12-07" }
    }

    @Test
    fun mealsAreAddedRemovedAndRestored() {
        seedSamples()
        val vm = vm()
        val recipe = vm.state.await { it.recipes.size == 3 }.pickable.first()
        val (id, kind) = awaitCallback<Pair<String, PrepKind?>> { done -> vm.add("2026-12-10", "dinner", recipe.id, "", 2) { i, k -> done(i to k) } }
        vm.add("2026-12-10", "lunch", null, "Restes", null)
        val s = vm.state.await { it.meals.size == 2 }
        assertEquals(listOf("lunch", "dinner"), s.meals.map { it.slot })
        assertTrue(s.hasRecipes)
        assertEquals(id, s.meals[1].id)
        assertNull(kind)

        val removed = awaitCallback<RemovedMeal> { vm.remove(s.meals[1], it) }
        assertFalse(vm.state.await { it.meals.size == 1 }.hasRecipes)
        vm.restore(removed)
        vm.state.await { it.meals.size == 2 }
        // Another week does not show them.
        vm.nextWeek()
        vm.state.await { it.monday == "2026-12-14" && it.meals.isEmpty() }
    }

    @Test
    fun weekBuildsTheShoppingList() {
        seedSamples()
        val vm = vm()
        val r = vm.state.await { it.recipes.size == 3 }.pickable.first()
        vm.add("2026-12-08", "dinner", r.id, "", null)
        vm.add("2026-12-15", "dinner", r.id, "", null) // next week
        vm.state.await { it.meals.size == 1 }
        val drafts = awaitCallback<List<ShoppingDraft>> { vm.weekDrafts(it) }
        assertTrue(drafts.isNotEmpty())
        val added = awaitCallback<Int> { vm.generateList(it) }
        assertEquals(runBlocking { shopping.items.first() }.size, added)
        // Again: same quantities summed, no new line.
        assertEquals(added, awaitCallback<Int> { vm.generateList(it) })
        assertEquals(added, runBlocking { shopping.items.first() }.size)
    }

    @Test
    fun aRecipeToPrepareAheadSuggestsAReminder() {
        val marinated = sampleRecipes("fr", 1_000).first().copy(id = "marinade", steps = listOf(Step("s", "Laisser mariner une nuit.")))
        runBlocking { database.dao().saveRecipe(marinated) }
        val vm = vm()
        vm.state.await { it.recipes.size == 1 }
        val (mealId, kind) = awaitCallback<Pair<String, PrepKind?>> { done -> vm.add("2026-12-11", "dinner", "marinade", "", 4) { i, k -> done(i to k) } }
        assertEquals(PrepKind.MARINATE, kind)

        val draft = awaitCallback<ReminderDraft> { vm.reminderDraft(mealId, it) }
        assertEquals(ReminderDraft(mealId, defaultReminderAt("2026-12-11", now), null, PrepKind.MARINATE, false), draft)
        vm.setReminder(mealId, draft.at, "Préparer la marinade")
        val s = vm.state.await { it.reminders.isNotEmpty() }
        assertEquals("Préparer la marinade", s.reminders.getValue(mealId).text)
        assertEquals(listOf(draft.at), alarms.scheduled.values.toList())

        val existing = awaitCallback<ReminderDraft> { vm.reminderDraft(mealId, it) }
        assertTrue(existing.existing)
        assertEquals("Préparer la marinade", existing.text)
        vm.clearReminder(mealId)
        vm.state.await { it.reminders.isEmpty() }
        assertTrue(alarms.scheduled.isEmpty())
    }

    @Test
    fun mealsMoveWithinTheirSlot() {
        val vm = vm()
        vm.add("2026-12-07", "dinner", null, "A", null)
        vm.state.await { it.meals.size == 1 }
        vm.add("2026-12-07", "dinner", null, "B", null)
        val s = vm.state.await { it.meals.size == 2 }
        vm.move(s.meals.first { it.text == "B" }, up = true)
        assertEquals(listOf("B", "A"), vm.state.await { it.meals.first().text == "B" }.meals.map { it.text })
        assertEquals("2026-12-13", addDays(s.monday, 6))
    }
}
