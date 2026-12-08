package com.karelisio.mijote.data.legacy

import android.content.Context
import androidx.room3.executeSQL
import androidx.room3.immediateTransaction
import androidx.room3.useWriterConnection
import androidx.sqlite.SQLITE_DATA_BLOB
import androidx.sqlite.SQLITE_DATA_FLOAT
import androidx.sqlite.SQLITE_DATA_INTEGER
import androidx.sqlite.SQLITE_DATA_NULL
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.karelisio.mijote.data.backup.collectBackupData
import com.karelisio.mijote.data.backup.writeBackupZip
import com.karelisio.mijote.data.db.MijoteDatabase
import com.karelisio.mijote.data.settings.SettingsRepository
import com.karelisio.mijote.data.settings.parseLegacySettings
import kotlinx.coroutines.sync.Mutex
import kotlinx.serialization.Serializable
import kotlinx.coroutines.sync.withLock
import java.io.File
import java.io.IOException
import java.io.OutputStream

/** What was brought over from v1, for the welcome screen. */
@Serializable
data class MigrationResult(
    val recipes: Int,
    /** Recipes' photos found in `filesDir/images/`. */
    val photos: Int,
    val mealPlanEntries: Int,
    val collections: Int,
    val shoppingItems: Int,
)

class LegacyMigrationException(message: String) : Exception(message)

/**
 * Moves the v1 data (Capacitor SQLite `mijoteSQLite.db`, settings in SharedPreferences) into Room.
 *
 * Idempotent and safe if killed at any line: the v1 file is only ever read through a copy, the copy
 * into Room is one transaction (checked table by table), the v1 file is then renamed `.bak` (never
 * deleted), and the "migrated" flag is written last. Photos and backups stay where they are.
 */
class LegacyMigrator(
    private val context: Context,
    private val database: MijoteDatabase,
    private val settings: SettingsRepository,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val legacy = context.getDatabasePath(LEGACY_DB)
    private val bak = File(legacy.path + ".bak")
    private val workDir = File(context.noBackupFilesDir, "legacy-migration")
    private val mutex = Mutex()

    /** Null when there was nothing to migrate: already done, or a new installation. */
    suspend fun migrateIfNeeded(): MigrationResult? = mutex.withLock {
        if (settings.isLegacyMigrated()) return null
        val fromMain = legacy.exists()
        // Killed after renaming the v1 file but before the flag: finish the renaming, start again from .bak.
        if (!fromMain) finishRename()
        val source = if (fromMain) legacy else bak.takeIf { it.exists() }
        if (source == null) {
            settings.setLegacyMigrated()
            return null
        }
        val dao = database.dao()
        // A committed copy carries this marker: it is never redone, so that a lost flag cannot
        // replace data changed since with the old file.
        if (dao.getMeta(MARKER) == null) {
            withSourceCopy(source) { connection, _ ->
                copyInto(database, connection) {
                    dao.rebuildFtsIndex()
                    dao.setMeta(MARKER, clock().toString())
                }
            }
        }
        parseLegacySettings(readLegacySettings())?.let { legacySettings -> settings.update { legacySettings } }
        if (fromMain) renameToBak()
        val result = MigrationResult(
            recipes = dao.recipeCount(),
            photos = dao.photoPaths().distinct().count { File(context.filesDir, it).isFile },
            mealPlanEntries = dao.allMeals().size,
            collections = dao.collectionRows().size,
            shoppingItems = dao.shoppingRows().size,
        )
        settings.setLegacyMigrated(result)
        result
    }

    /** Writes a v1 backup zip built from the v1 database itself (when the migration fails). */
    suspend fun exportLegacy(out: OutputStream): Unit = mutex.withLock {
        val source = legacy.takeIf { it.exists() } ?: bak.takeIf { it.exists() }
            ?: throw LegacyMigrationException("no v1 database")
        withSourceCopy(source) { connection, version ->
            val memory = MijoteDatabase.build(context, name = null)
            try {
                copyInto(memory, connection) {}
                writeBackupZip(collectBackupData(memory.dao(), version, clock()), context.filesDir, out)
            } finally {
                memory.close()
            }
        }
    }

    /**
     * Copies the v1 file and its -wal/-shm/-journal into a fresh work directory and opens that copy:
     * SQLite may replay a journal there, never in the original.
     */
    private suspend fun <T> withSourceCopy(source: File, block: suspend (SQLiteConnection, Int) -> T): T {
        workDir.deleteRecursively()
        if (!workDir.mkdirs()) throw IOException("cannot create $workDir")
        try {
            val copy = File(workDir, LEGACY_DB)
            source.copyTo(copy)
            for (suffix in ANNEXES) File(source.path + suffix).takeIf { it.isFile }?.copyTo(File(copy.path + suffix))
            val connection = BundledSQLiteDriver().open(copy.path)
            try {
                val version = connection.prepare("PRAGMA user_version").use { it.step(); it.getLong(0).toInt() }
                if (version !in 1..MijoteDatabase.V1_SCHEMA_VERSION) {
                    throw LegacyMigrationException("unsupported v1 database version $version")
                }
                return block(connection, version)
            } finally {
                connection.close()
            }
        } finally {
            workDir.deleteRecursively()
        }
    }

    /** v1 file → .bak, then its annexes → .bak-wal… (SQLite naming, so the .bak opens with its WAL). */
    private fun renameToBak() {
        var target = bak
        var n = 1
        while (target.exists()) target = File("${bak.path}.${n++}") // never replace an earlier .bak
        rename(legacy, target)
        for (suffix in ANNEXES) File(legacy.path + suffix).takeIf { it.exists() }?.let { rename(it, File(target.path + suffix)) }
    }

    /** The v1 file is already .bak: its annexes may still have the old name. */
    private fun finishRename() {
        if (!bak.exists()) return
        for (suffix in ANNEXES) {
            val from = File(legacy.path + suffix)
            val to = File(bak.path + suffix)
            if (from.exists() && !to.exists()) rename(from, to)
        }
    }

    private fun rename(from: File, to: File) {
        if (!from.renameTo(to)) throw IOException("cannot rename $from to $to")
    }

    private fun readLegacySettings(): String? = try {
        context.getSharedPreferences(LEGACY_PREFS, Context.MODE_PRIVATE).getString(LEGACY_SETTINGS_KEY, null)
    } catch (_: Exception) {
        null
    }

    companion object {
        /** Written by @capacitor-community/sqlite for the database named "mijote". */
        const val LEGACY_DB = "mijoteSQLite.db"
        const val LEGACY_PREFS = "CapacitorStorage"
        const val LEGACY_SETTINGS_KEY = "mijote.settings"
        /** app_meta key set in the transaction that copies the v1 data. */
        const val MARKER = "legacyMigratedAt"
        private val ANNEXES = listOf("-wal", "-shm", "-journal")
    }
}

/** The v1 tables (same in Room) with their columns, parents first. recipes_fts is never read. */
private val TABLES = listOf(
    "recipes" to "id, title, photo, servings, prep_minutes, cook_minutes, difficulty, category, source_url, " +
        "notes, rating, favorite, cooked_count, last_cooked_at, created_at, updated_at",
    "ingredient_sections" to "id, recipe_id, name, position",
    "ingredients" to "id, recipe_id, section_id, position, quantity, quantity_max, unit, name, note",
    "steps" to "id, recipe_id, position, text",
    "tags" to "id, name",
    "recipe_tags" to "recipe_id, tag_id",
    "collections" to "id, name, icon, position, created_at",
    "collection_recipes" to "collection_id, recipe_id, added_at",
    "meal_plan" to "id, date, slot, recipe_id, text, servings, position",
    "shopping_items" to "id, name, quantity, unit, aisle, note, checked, recipe_titles, position, created_at",
    "app_meta" to "key, value",
)

/**
 * Replaces the content of [target] with every row of [source], values and storage classes as they
 * are, in one transaction that fails if a table's row count differs; [afterCopy] runs inside it.
 */
private suspend fun copyInto(target: MijoteDatabase, source: SQLiteConnection, afterCopy: suspend () -> Unit) {
    target.useWriterConnection { connection ->
        // An exact copy, whatever the row order (and even an orphan row v1 may hold).
        connection.executeSQL("PRAGMA foreign_keys = OFF")
        try {
            connection.immediateTransaction {
                for ((table, _) in TABLES) usePrepared("DELETE FROM $table") { it.step() }
                for ((table, columns) in TABLES) {
                    val count = columns.split(",").size
                    val insert = "INSERT INTO $table ($columns) VALUES (${List(count) { "?" }.joinToString()})"
                    source.prepare("SELECT $columns FROM $table").use { read ->
                        usePrepared(insert) { write ->
                            while (read.step()) {
                                for (i in 0 until count) write.bindValue(i + 1, read, i)
                                write.step()
                                write.reset()
                            }
                        }
                    }
                    val expected = source.prepare("SELECT COUNT(*) FROM $table").use { it.step(); it.getLong(0) }
                    val copied = usePrepared("SELECT COUNT(*) FROM $table") { it.step(); it.getLong(0) }
                    if (copied != expected) throw LegacyMigrationException("$table: $copied rows copied, $expected expected")
                }
                afterCopy()
            }
        } finally {
            connection.executeSQL("PRAGMA foreign_keys = ON")
        }
    }
}

private fun SQLiteStatement.bindValue(index: Int, from: SQLiteStatement, column: Int) {
    when (from.getColumnType(column)) {
        SQLITE_DATA_NULL -> bindNull(index)
        SQLITE_DATA_INTEGER -> bindLong(index, from.getLong(column))
        SQLITE_DATA_FLOAT -> bindDouble(index, from.getDouble(column))
        SQLITE_DATA_BLOB -> bindBlob(index, from.getBlob(column))
        else -> bindText(index, from.getText(column))
    }
}
