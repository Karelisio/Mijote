package com.karelisio.mijote.data.db

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import android.content.Context
import com.karelisio.mijote.data.exec
import com.karelisio.mijote.data.long
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * Room 1 → 2 (prep_reminders added): a database created exactly as Room version 1 did (exported
 * schema `1.json`) is opened by the current code; Room migrates it and validates every table.
 */
@RunWith(RobolectricTestRunner::class)
class RoomMigrationTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    private fun createVersion1(file: File) {
        val schema = Json.parseToJsonElement(File("schemas/com.karelisio.mijote.data.db.MijoteDatabase/1.json").readText())
            .jsonObject.getValue("database").jsonObject
        file.parentFile!!.mkdirs()
        val c = BundledSQLiteDriver().open(file.path)
        for (entity in schema.getValue("entities").jsonArray) {
            val e = entity.jsonObject
            val table = e.getValue("tableName").jsonPrimitive.content
            c.exec(e.getValue("createSql").jsonPrimitive.content.replace("\${TABLE_NAME}", table))
            e["indices"]?.jsonArray?.forEach { i -> c.exec(i.jsonObject.getValue("createSql").jsonPrimitive.content.replace("\${TABLE_NAME}", table)) }
        }
        schema.getValue("setupQueries").jsonArray.forEach { c.exec(it.jsonPrimitive.content) }
        c.exec("PRAGMA user_version = 1")
        c.exec("INSERT INTO recipes (id, title, photo, servings, category, notes, rating, favorite, cooked_count, created_at, updated_at) VALUES ('r1', 'Crêpes', NULL, 4, 'dessert', '', 0, 0, 0, 1, 2)")
        c.exec("INSERT INTO meal_plan (id, date, slot, recipe_id, text, servings, position) VALUES ('m1', '2026-12-07', 'dinner', 'r1', '', 2, 1)")
        c.exec("INSERT INTO shopping_items (id, name, quantity, unit, aisle, note, checked, recipe_titles, position, created_at) VALUES ('s1', 'farine', 250, 'g', 'pantry', '', 0, '[\"Crêpes\"]', 1, 3)")
        c.close()
    }

    @Test
    fun version1IsMigratedWithItsDataAndGetsTheRemindersTable() = runBlocking {
        val file = context.getDatabasePath("migration-test.db")
        createVersion1(file)

        val db = MijoteDatabase.build(context, file.name)
        val dao = db.dao()
        assertEquals("Crêpes", dao.getRecipe("r1")!!.title)
        assertEquals(listOf("m1"), dao.allMeals().map { it.id })
        assertEquals(250.0, dao.listShopping().single().quantity)
        val id = dao.insertReminder(PrepReminderEntity(mealId = "m1", at = 10, text = "Décongeler"))
        assertEquals("Décongeler", dao.reminderForMeal("m1")!!.text)
        assertEquals(id, dao.reminders().single().id)
        db.close()

        val c = BundledSQLiteDriver().open(file.path)
        assertEquals(2L, c.long("PRAGMA user_version"))
        assertEquals(1L, c.long("SELECT COUNT(*) FROM prep_reminders"))
        c.close()
    }
}
