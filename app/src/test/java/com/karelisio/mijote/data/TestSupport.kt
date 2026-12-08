package com.karelisio.mijote.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.sqlite.SQLITE_DATA_BLOB
import androidx.sqlite.SQLITE_DATA_FLOAT
import androidx.sqlite.SQLITE_DATA_INTEGER
import androidx.sqlite.SQLITE_DATA_NULL
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import com.karelisio.mijote.data.db.MijoteDatabase
import com.karelisio.mijote.data.settings.SettingsRepository
import com.karelisio.mijote.domain.Ingredient
import com.karelisio.mijote.domain.IngredientSection
import com.karelisio.mijote.domain.Recipe
import com.karelisio.mijote.domain.Step
import com.karelisio.mijote.domain.normalizeText
import com.karelisio.mijote.domain.sampleRecipes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import java.io.File

/** The v1 schema (tag v1.2.0: src/db/migrations.ts). */
object V1Schema {
    /** v1 (tag v1.2.0) src/db/migrations.ts version 1 ("init"), statements copied as they are. */
    val V1 = listOf(
        """CREATE TABLE app_meta (key TEXT PRIMARY KEY, value TEXT NOT NULL)""",
        """CREATE TABLE recipes (
        id TEXT PRIMARY KEY,
        title TEXT NOT NULL,
        photo TEXT,
        servings INTEGER NOT NULL DEFAULT 4,
        prep_minutes INTEGER,
        cook_minutes INTEGER,
        difficulty TEXT,
        category TEXT NOT NULL DEFAULT 'main',
        source_url TEXT,
        notes TEXT NOT NULL DEFAULT '',
        rating INTEGER NOT NULL DEFAULT 0,
        favorite INTEGER NOT NULL DEFAULT 0,
        cooked_count INTEGER NOT NULL DEFAULT 0,
        last_cooked_at INTEGER,
        created_at INTEGER NOT NULL,
        updated_at INTEGER NOT NULL
      )""",
        """CREATE TABLE ingredient_sections (
        id TEXT PRIMARY KEY,
        recipe_id TEXT NOT NULL REFERENCES recipes(id) ON DELETE CASCADE,
        name TEXT NOT NULL DEFAULT '',
        position INTEGER NOT NULL
      )""",
        """CREATE TABLE ingredients (
        id TEXT PRIMARY KEY,
        recipe_id TEXT NOT NULL REFERENCES recipes(id) ON DELETE CASCADE,
        section_id TEXT REFERENCES ingredient_sections(id) ON DELETE CASCADE,
        position INTEGER NOT NULL,
        quantity REAL,
        quantity_max REAL,
        unit TEXT NOT NULL DEFAULT '',
        name TEXT NOT NULL,
        note TEXT NOT NULL DEFAULT ''
      )""",
        """CREATE TABLE steps (
        id TEXT PRIMARY KEY,
        recipe_id TEXT NOT NULL REFERENCES recipes(id) ON DELETE CASCADE,
        position INTEGER NOT NULL,
        text TEXT NOT NULL
      )""",
        """CREATE TABLE tags (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL UNIQUE COLLATE NOCASE)""",
        """CREATE TABLE recipe_tags (
        recipe_id TEXT NOT NULL REFERENCES recipes(id) ON DELETE CASCADE,
        tag_id INTEGER NOT NULL REFERENCES tags(id) ON DELETE CASCADE,
        PRIMARY KEY (recipe_id, tag_id)
      )""",
        """CREATE TABLE collections (
        id TEXT PRIMARY KEY,
        name TEXT NOT NULL,
        icon TEXT NOT NULL DEFAULT 'bookmark',
        position INTEGER NOT NULL DEFAULT 0,
        created_at INTEGER NOT NULL
      )""",
        """CREATE TABLE collection_recipes (
        collection_id TEXT NOT NULL REFERENCES collections(id) ON DELETE CASCADE,
        recipe_id TEXT NOT NULL REFERENCES recipes(id) ON DELETE CASCADE,
        added_at INTEGER NOT NULL,
        PRIMARY KEY (collection_id, recipe_id)
      )""",
        """CREATE TABLE meal_plan (
        id TEXT PRIMARY KEY,
        date TEXT NOT NULL,
        slot TEXT NOT NULL,
        recipe_id TEXT REFERENCES recipes(id) ON DELETE CASCADE,
        text TEXT NOT NULL DEFAULT '',
        servings INTEGER,
        position INTEGER NOT NULL DEFAULT 0
      )""",
        """CREATE TABLE shopping_items (
        id TEXT PRIMARY KEY,
        name TEXT NOT NULL,
        quantity REAL,
        unit TEXT NOT NULL DEFAULT '',
        aisle TEXT NOT NULL DEFAULT 'other',
        note TEXT NOT NULL DEFAULT '',
        checked INTEGER NOT NULL DEFAULT 0,
        recipe_titles TEXT NOT NULL DEFAULT '[]',
        position INTEGER NOT NULL DEFAULT 0,
        created_at INTEGER NOT NULL
      )""",
        """CREATE INDEX idx_ingredients_recipe ON ingredients(recipe_id, position)""",
        """CREATE INDEX idx_sections_recipe ON ingredient_sections(recipe_id, position)""",
        """CREATE INDEX idx_steps_recipe ON steps(recipe_id, position)""",
        """CREATE INDEX idx_meal_plan_date ON meal_plan(date)""",
        """CREATE INDEX idx_recipe_tags_tag ON recipe_tags(tag_id)""",
    )

    /** Version 2 ("full_text_search"): optional FTS5 table, flag `fts5` in app_meta. */
    const val V2_FTS5 = """CREATE VIRTUAL TABLE recipes_fts USING fts5(
          recipe_id UNINDEXED, title, ingredients, tags,
          tokenize = 'unicode61 remove_diacritics 2'
        )"""

    /** Every v1 table with the columns that identify a row (for ordered dumps). */
    val TABLES = linkedMapOf(
        "recipes" to "id",
        "ingredient_sections" to "id",
        "ingredients" to "id",
        "steps" to "id",
        "tags" to "id",
        "recipe_tags" to "recipe_id, tag_id",
        "collections" to "id",
        "collection_recipes" to "collection_id, recipe_id",
        "meal_plan" to "id",
        "shopping_items" to "id",
        "app_meta" to "key",
    )
}

fun SQLiteConnection.exec(sql: String, vararg args: Any?) {
    prepare(sql).use { st ->
        args.forEachIndexed { i, a ->
            when (a) {
                null -> st.bindNull(i + 1)
                is Int -> st.bindLong(i + 1, a.toLong())
                is Long -> st.bindLong(i + 1, a)
                is Double -> st.bindDouble(i + 1, a)
                is Boolean -> st.bindLong(i + 1, if (a) 1 else 0)
                else -> st.bindText(i + 1, a.toString())
            }
        }
        @Suppress("ControlFlowWithEmptyBody")
        while (st.step()) {}
    }
}

fun SQLiteConnection.long(sql: String): Long = prepare(sql).use { it.step(); it.getLong(0) }

/** Every row of [table], ordered by its key, each value with its storage class (Long, Double, String, bytes, null). */
typealias Rows = List<List<Pair<String, Any?>>>

fun SQLiteConnection.dump(table: String): Rows =
    prepare("SELECT * FROM $table ORDER BY ${V1Schema.TABLES.getValue(table)}").use { st ->
        buildList {
            while (st.step()) {
                add(
                    (0 until st.getColumnCount()).map { c ->
                        st.getColumnName(c) to when (st.getColumnType(c)) {
                            SQLITE_DATA_NULL -> null
                            SQLITE_DATA_INTEGER -> st.getLong(c)
                            SQLITE_DATA_FLOAT -> st.getDouble(c)
                            SQLITE_DATA_BLOB -> st.getBlob(c).toList()
                            else -> st.getText(c)
                        }
                    },
                )
            }
        }
    }

/**
 * A v1 database built like the v1 app did: migrations 1 → [userVersion] with the exact v1 SQL,
 * then rows written as the v1 repositories wrote them (saveRecipeTx, FTS5 rows when `fts5` = 1).
 */
class LegacyDb(val connection: SQLiteConnection) {
    val fts5: Boolean get() = connection.prepare("SELECT value FROM app_meta WHERE key = 'fts5'").use { it.step() && it.getText(0) == "1" }

    fun checkpoint() = connection.exec("PRAGMA wal_checkpoint(TRUNCATE)")

    /** Copies the database file and its -wal/-shm, as they are on disk now, to [target] (connection still open). */
    fun copyTo(target: File) {
        val source = File(connection.prepare("PRAGMA database_list").use { it.step(); it.getText(2) })
        target.parentFile?.mkdirs()
        source.copyTo(target, overwrite = true)
        for (suffix in listOf("-wal", "-shm")) File(source.path + suffix).takeIf { it.isFile }?.copyTo(File(target.path + suffix), overwrite = true)
    }

    /** v1 `saveRecipeTx`, statement for statement. */
    fun saveRecipe(r: Recipe) {
        val c = connection
        c.exec(
            """INSERT INTO recipes (id, title, photo, servings, prep_minutes, cook_minutes, difficulty, category, source_url,
               notes, rating, favorite, cooked_count, last_cooked_at, created_at, updated_at)
               VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""",
            r.id, r.title.trim(), r.photo, r.servings, r.prepMinutes, r.cookMinutes, r.difficulty, r.category, r.sourceUrl,
            r.notes, r.rating, r.favorite, r.cookedCount, r.lastCookedAt, r.createdAt, r.updatedAt,
        )
        var pos = 0
        r.sections.forEachIndexed { si, s ->
            c.exec("INSERT INTO ingredient_sections (id, recipe_id, name, position) VALUES (?, ?, ?, ?)", s.id, r.id, s.name.trim(), si)
            for (i in s.items) {
                if (i.name.isBlank()) continue
                c.exec(
                    "INSERT INTO ingredients (id, recipe_id, section_id, position, quantity, quantity_max, unit, name, note) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    i.id, r.id, s.id, pos++, i.quantity, i.quantityMax, i.unit, i.name.trim(), i.note.trim(),
                )
            }
        }
        r.steps.filter { it.text.isNotBlank() }.forEachIndexed { pi, st ->
            c.exec("INSERT INTO steps (id, recipe_id, position, text) VALUES (?, ?, ?, ?)", st.id, r.id, pi, st.text.trim())
        }
        val tags = r.tags.map { it.trim().lowercase() }.filter { it.isNotEmpty() }.distinct()
        for (t in tags) {
            c.exec("INSERT OR IGNORE INTO tags (name) VALUES (?)", t)
            c.exec("INSERT OR IGNORE INTO recipe_tags (recipe_id, tag_id) SELECT ?, id FROM tags WHERE name = ?", r.id, t)
        }
        c.exec("DELETE FROM tags WHERE id NOT IN (SELECT tag_id FROM recipe_tags)")
        if (fts5) {
            c.exec("DELETE FROM recipes_fts WHERE recipe_id = ?", r.id)
            c.exec(
                "INSERT INTO recipes_fts (recipe_id, title, ingredients, tags) VALUES (?, ?, ?, ?)",
                r.id, normalizeText(r.title), r.sections.flatMap { s -> s.items.map { normalizeText(it.name) } }.joinToString(" \n "),
                normalizeText(tags.joinToString(" ")),
            )
        }
    }

    /** The v1 sample recipes (FR) plus edge cases: ranges, no quantity, shared tags, photo, collections, plan, list. */
    fun populate(photo: String? = null) {
        val c = connection
        val recipes = sampleRecipes("fr", 1_699_990_000_000)
        recipes.forEachIndexed { i, r -> saveRecipe(if (i == 0) r.copy(photo = photo) else r) }
        c.exec("INSERT OR REPLACE INTO app_meta (key, value) VALUES ('seeded', '1699990000000')")
        saveRecipe(OMELETTE)
        c.exec("UPDATE recipes SET cooked_count = cooked_count + 1, last_cooked_at = ? WHERE id = ?", 1_700_000_900_000, OMELETTE.id)
        c.exec("INSERT INTO collections (id, name, icon, position, created_at) VALUES ('col-1', 'Du dimanche', 'bookmark', 1, 1700000100000)")
        c.exec("INSERT INTO collections (id, name, icon, position, created_at) VALUES ('col-2', 'Vide', 'star', 2, 1700000200000)")
        c.exec("INSERT INTO collection_recipes (collection_id, recipe_id, added_at) VALUES ('col-1', ?, 1700000300000)", recipes[1].id)
        c.exec("INSERT INTO collection_recipes (collection_id, recipe_id, added_at) VALUES ('col-1', ?, 1700000400000)", OMELETTE.id)
        c.exec("INSERT INTO meal_plan (id, date, slot, recipe_id, text, servings, position) VALUES ('meal-1', '2026-10-01', 'dinner', ?, '', 2, 1)", recipes[1].id)
        c.exec("INSERT INTO meal_plan (id, date, slot, recipe_id, text, servings, position) VALUES ('meal-2', '2026-10-02', 'lunch', NULL, 'Restes', NULL, 1)")
        c.exec("INSERT INTO app_meta (key, value) VALUES ('lastBackupAt', '1700001000000')")
    }

    /** Shopping list rows (written last: the WAL test keeps them in the -wal file only). */
    fun populateShopping() {
        val c = connection
        val sql = "INSERT INTO shopping_items (id, name, quantity, unit, aisle, note, checked, recipe_titles, position, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"
        c.exec(sql, "shop-1", "farine", 450.0, "g", "pantry", "", 1, "[\"Crêpes de la Chandeleur\",\"Quiche lorraine\"]", 1, 1_700_000_000_000)
        c.exec(sql, "shop-2", "citron", 2.0, "", "produce", "", 0, "[]", 2, 1_700_000_000_001)
        c.exec(sql, "shop-3", "sel", null, "", "spices", "fin", 0, "[]", 3, 1_700_000_000_002)
        c.exec(sql, "shop-4", "lait", 0.75, "l", "dairy", "", 1, "[\"Crêpes de la Chandeleur\"]", 4, 1_700_000_000_003)
    }

    companion object {
        val OMELETTE = Recipe(
            id = "rec-omelette",
            title = "  Omelette « baveuse » 🍳 ",
            photo = "images/missing-file.jpg",
            servings = 2,
            prepMinutes = 5,
            category = "breakfast",
            sourceUrl = "https://www.marmiton.org/recettes/omelette.aspx",
            notes = "Ligne 1\nLigne 2 — \"guillemets\" \\ antislash",
            rating = 3,
            favorite = true,
            createdAt = 1_700_000_000_000,
            updatedAt = 1_700_000_500_000,
            tags = listOf("Rapide", "classique", "rapide "),
            sections = listOf(
                IngredientSection(
                    "sec-a", "",
                    listOf(Ingredient("ing-1", 2.0, 3.0, "", "Œufs", "extra-frais"), Ingredient("ing-2", 0.5, null, "tsp", "sel fin")),
                ),
                IngredientSection(
                    "sec-b", "Garniture",
                    listOf(Ingredient("ing-3", null, null, "", "ciboulette"), Ingredient("ing-4", 12.5, 20.0, "g", "beurre", "doux")),
                ),
            ),
            steps = listOf(Step("st-1", "Battre les œufs."), Step("st-2", "Cuire\n2 minutes.")),
        )

        /**
         * Creates the database in [dir] and leaves its connection open. With [wal], the file is in
         * WAL mode and never checkpointed automatically: rows stay in the -wal file until [checkpoint].
         */
        fun create(dir: File, userVersion: Int = 3, wal: Boolean = false): LegacyDb {
            dir.mkdirs()
            val c = BundledSQLiteDriver().open(File(dir, "mijoteSQLite.db").path)
            if (wal) {
                c.exec("PRAGMA journal_mode = WAL")
                c.exec("PRAGMA wal_autocheckpoint = 0")
            }
            c.exec("PRAGMA foreign_keys = ON")
            c.exec("BEGIN")
            V1Schema.V1.forEach { c.exec(it) }
            c.exec("PRAGMA user_version = 1")
            c.exec("COMMIT")
            if (userVersion >= 2) {
                val ok = runCatching { c.exec(V1Schema.V2_FTS5) }.isSuccess
                c.exec("INSERT OR REPLACE INTO app_meta (key, value) VALUES ('fts5', ?)", if (ok) "1" else "0")
                c.exec("PRAGMA user_version = 2")
            }
            if (userVersion >= 3) c.exec("PRAGMA user_version = 3")
            return LegacyDb(c)
        }
    }
}

/** Robolectric context, a test DataStore and the Room database, closed after each test. */
abstract class DataTest {
    protected val context: Context = ApplicationProvider.getApplicationContext()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    protected val store: DataStore<Preferences> =
        PreferenceDataStoreFactory.create(scope = scope) { File(context.filesDir, "datastore/test.preferences_pb") }
    protected val settings = SettingsRepository(store)
    protected var database: MijoteDatabase = MijoteDatabase.build(context)

    /** Closes and reopens Room, as after the app was killed. */
    protected fun reopenDatabase() {
        database.close()
        database = MijoteDatabase.build(context)
    }

    @After
    fun closeAll() {
        database.close()
        scope.cancel()
    }
}
