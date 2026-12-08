package com.karelisio.mijote.data

import androidx.room3.withWriteTransaction
import com.karelisio.mijote.data.db.MealPlanEntity
import com.karelisio.mijote.data.db.MijoteDatabase
import com.karelisio.mijote.data.db.PrepReminderEntity
import com.karelisio.mijote.domain.MealPlanEntry
import com.karelisio.mijote.domain.Recipe
import com.karelisio.mijote.domain.ShoppingDraft
import com.karelisio.mijote.domain.newId
import com.karelisio.mijote.domain.recipeToDrafts
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Alarms of the preparation reminders (platform), one per reminder id. */
interface ReminderAlarms {
    fun schedule(id: Long, at: Long)
    fun cancel(id: Long)
}

/** A meal removed from the planner, with its reminder, to put back on "Undo". */
data class RemovedMeal(val meal: MealPlanEntity, val reminder: PrepReminderEntity?)

/** Meal planner (v1 (tag v1.2.0) `src/db/repos/planner.ts`) and the v2 preparation reminders. */
class PlanRepository(private val database: MijoteDatabase, private val alarms: ReminderAlarms) {
    private val dao = database.dao()

    private fun <T> observe(vararg tables: String, read: suspend () -> T): Flow<T> =
        database.invalidationTracker.createFlow(*tables).map { read() }

    /** Meals between two ISO dates (inclusive), by day, slot then position. */
    fun meals(from: String, to: String): Flow<List<MealPlanEntry>> = observe("meal_plan") { dao.listMeals(from, to) }

    /** Reminders by meal id. */
    val reminders: Flow<Map<String, PrepReminderEntity>> = observe("prep_reminders") { dao.reminders().associateBy { it.mealId } }

    suspend fun mealEntry(id: String): MealPlanEntry? =
        dao.mealRow(id)?.let { MealPlanEntry(it.id, it.date, it.slot, it.recipeId, it.text, it.servings) }

    suspend fun add(date: String, slot: String, recipeId: String?, text: String, servings: Int?): String {
        val id = newId()
        dao.addMeal(id, date, slot, recipeId, text, servings)
        return id
    }

    suspend fun remove(id: String): RemovedMeal? {
        val removed = database.withWriteTransaction {
            val meal = dao.mealRow(id) ?: return@withWriteTransaction null
            RemovedMeal(meal, dao.reminderForMeal(id)).also { dao.removeMeal(id) }
        }
        removed?.reminder?.let { alarms.cancel(it.id) }
        return removed
    }

    suspend fun restore(removed: RemovedMeal) {
        database.withWriteTransaction {
            dao.insertMeal(removed.meal)
            removed.reminder?.let { dao.insertReminder(it) }
        }
        removed.reminder?.let { alarms.schedule(it.id, it.at) }
    }

    /** Moves a meal one place up or down among the meals of its day and slot. */
    suspend fun move(id: String, up: Boolean) = database.withWriteTransaction {
        val meal = dao.mealRow(id) ?: return@withWriteTransaction
        val ids = dao.listMeals(meal.date, meal.date).filter { it.slot == meal.slot }.map { it.id }.toMutableList()
        val i = ids.indexOf(id)
        val j = if (up) i - 1 else i + 1
        if (i < 0 || j !in ids.indices) return@withWriteTransaction
        ids[i] = ids[j].also { ids[j] = ids[i] }
        dao.reorderMeals(ids)
    }

    /** Sets (or replaces) the reminder of a meal and schedules its alarm. */
    suspend fun setReminder(mealId: String, at: Long, text: String) {
        val old = dao.reminderForMeal(mealId)
        val id = database.withWriteTransaction {
            old?.let { dao.deleteReminder(it.id) }
            dao.insertReminder(PrepReminderEntity(mealId = mealId, at = at, text = text.trim()))
        }
        old?.let { alarms.cancel(it.id) }
        alarms.schedule(id, at)
    }

    suspend fun clearReminder(mealId: String) {
        val old = dao.reminderForMeal(mealId) ?: return
        dao.deleteReminder(old.id)
        alarms.cancel(old.id)
    }

    /** A reminder with its meal, when it still exists (its alarm may be stale). */
    suspend fun reminderWithMeal(id: Long): Pair<PrepReminderEntity, MealPlanEntity>? {
        val reminder = dao.reminder(id) ?: return null
        val meal = dao.mealRow(reminder.mealId) ?: return null
        return reminder to meal
    }

    /** Once shown, a reminder is done. */
    suspend fun reminderShown(id: Long) = dao.deleteReminder(id)

    /** After a reboot or an update (alarms are cleared): every reminder is scheduled again; missed ones fire at once. */
    suspend fun rescheduleReminders() {
        dao.reminders().forEach { alarms.schedule(it.id, it.at) }
    }

    /** Ingredients of the recipes planned between two dates, each at its planned servings (v1 `weekDrafts`). */
    suspend fun drafts(from: String, to: String): List<ShoppingDraft> {
        val cache = mutableMapOf<String, Recipe?>()
        return dao.listMeals(from, to).flatMap { m ->
            val r = m.recipeId?.let { id -> cache.getOrPut(id) { dao.getRecipe(id) } } ?: return@flatMap emptyList()
            recipeToDrafts(r, m.servings ?: r.servings)
        }
    }
}
