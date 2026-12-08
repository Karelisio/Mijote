package com.karelisio.mijote.data.legacy

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.karelisio.mijote.data.DataTest
import com.karelisio.mijote.data.LegacyDb
import com.karelisio.mijote.data.Rows
import com.karelisio.mijote.data.V1Schema
import com.karelisio.mijote.data.backup.BackupManager
import com.karelisio.mijote.data.backup.openBackupZip
import com.karelisio.mijote.data.db.MijoteDatabase
import com.karelisio.mijote.data.db.Seeder
import com.karelisio.mijote.data.dump
import com.karelisio.mijote.data.exec
import com.karelisio.mijote.data.long
import com.karelisio.mijote.data.settings.LanguagePref
import com.karelisio.mijote.data.settings.RecipeView
import com.karelisio.mijote.data.settings.Settings
import com.karelisio.mijote.data.settings.ThemeMode
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
class LegacyMigrationTest : DataTest() {
    private val legacyFile = context.getDatabasePath(LegacyMigrator.LEGACY_DB)
    private val bakFile = File(legacyFile.path + ".bak")
    private val photo = "images/1f2e3d4c-aaaa-4bbb-8ccc-123456789abc.jpg"
    private var fixture: LegacyDb? = null

    private fun migrator() = LegacyMigrator(context, database, settings) { 1_765_000_000_000 }

    /** A v1 database (data in the main file, shopping list only in the un-checkpointed -wal) and one photo on disk. */
    private fun installFixture(userVersion: Int = 3, wal: Boolean = true, name: String = "fixture"): LegacyDb {
        val db = LegacyDb.create(File(context.cacheDir, "$name-$userVersion"), userVersion, wal)
        db.populate(photo)
        if (wal) db.checkpoint()
        db.populateShopping()
        db.copyTo(legacyFile)
        File(context.filesDir, photo).apply { parentFile?.mkdirs() }.writeBytes(PHOTO_BYTES)
        fixture = db
        return db
    }

    @After
    fun closeFixture() {
        fixture?.connection?.close()
    }

    /** Room content, table by table, read from the file once Room is closed. */
    private fun roomDump(): Map<String, Rows> {
        database.close()
        val c = BundledSQLiteDriver().open(context.getDatabasePath(MijoteDatabase.FILE_NAME).path)
        try {
            return V1Schema.TABLES.keys.associateWith { c.dump(it) }
        } finally {
            c.close()
            database = MijoteDatabase.build(context)
        }
    }

    private fun sourceDump(db: LegacyDb) = V1Schema.TABLES.keys.associateWith { db.connection.dump(it) }

    /** Source and Room hold the same rows, value for value (Room's app_meta adds the migration marker). */
    private fun assertSameRows(source: Map<String, Rows>, room: Map<String, Rows>) {
        for (table in V1Schema.TABLES.keys) {
            val target = room.getValue(table).filter { table != "app_meta" || it[0].second != LegacyMigrator.MARKER }
            assertEquals("table $table", source.getValue(table), target)
        }
        assertEquals(1, room.getValue("app_meta").count { it[0].second == LegacyMigrator.MARKER })
    }

    private fun clearFlag() = runBlocking { store.edit { it.remove(booleanPreferencesKey("legacyMigrated")) } }

    @Test
    fun copiesEveryRowFieldByFieldAndKeepsTheV1Files() = runBlocking {
        val db = installFixture()
        val originalMain = legacyFile.readBytes()
        val originalWal = File(legacyFile.path + "-wal").readBytes()
        // The shopping list is only in the -wal file: the main file alone has none.
        val mainOnly = File(context.cacheDir, "main-only.db").also { legacyFile.copyTo(it) }
        BundledSQLiteDriver().open(mainOnly.path).use { assertEquals(0, it.long("SELECT COUNT(*) FROM shopping_items")) }
        assertTrue(db.fts5)

        val result = migrator().migrateIfNeeded()

        assertEquals(MigrationResult(recipes = 4, photos = 1, mealPlanEntries = 2, collections = 2, shoppingItems = 4), result)
        assertSameRows(sourceDump(db), roomDump())
        for ((table, _) in V1Schema.TABLES) {
            assertTrue("$table not empty", db.connection.long("SELECT COUNT(*) FROM $table") > 0)
        }
        // v1 files renamed, never modified; annexes follow the SQLite naming of the .bak.
        assertFalse(legacyFile.exists())
        assertArrayEquals(originalMain, bakFile.readBytes())
        assertArrayEquals(originalWal, File(bakFile.path + "-wal").readBytes())
        assertTrue(File(bakFile.path + "-shm").exists())
        assertFalse(File(legacyFile.path + "-wal").exists())
        assertArrayEquals(PHOTO_BYTES, File(context.filesDir, photo).readBytes())
        assertFalse(File(context.noBackupFilesDir, "legacy-migration").exists())
        assertTrue(settings.isLegacyMigrated())
    }

    @Test
    fun fullTextIndexIsRebuiltAndAccentInsensitive() = runBlocking {
        installFixture()
        migrator().migrateIfNeeded()
        val dao = database.dao()
        val titles = { q: String -> runBlocking { dao.searchRecipeIds(q).map { dao.getRecipe(it)!!.title } } }
        assertEquals(setOf("Crêpes de la Chandeleur", "Quiche lorraine", "Omelette « baveuse » 🍳"), titles("oeufs").toSet())
        assertEquals(titles("oeufs").toSet(), titles("Œufs").toSet())
        assertEquals(listOf("Crêpes de la Chandeleur"), titles("crepes"))
        assertEquals(listOf("Crêpes de la Chandeleur"), titles("CHANDEL"))
        assertEquals(listOf("Curry de poulet au lait de coco"), titles("poulet coco"))
        assertEquals(listOf("Quiche lorraine"), titles("lorraine"))
        assertEquals(listOf("Omelette « baveuse » 🍳"), titles("ciboulette"))
        assertEquals(setOf("Omelette « baveuse » 🍳", "Curry de poulet au lait de coco"), titles("rapide").toSet())
        // Best match first: "lait" in a title outranks "lait" among ingredients.
        assertEquals("Curry de poulet au lait de coco", titles("lait").first())
        assertEquals(3, titles("lait").size)
        assertEquals(emptyList<String>(), titles("chocolat"))
    }

    /** End to end: a database written by the v1 code itself exports, once migrated, the backup v1 exported. */
    @Test
    fun realV1DatabaseGivesTheBackupV1Wrote() = runBlocking {
        javaClass.getResourceAsStream("/v1/mijoteSQLite.db")!!.use { input -> legacyFile.outputStream().use { input.copyTo(it) } }
        val v1Zip = File(context.cacheDir, "v1.zip")
        javaClass.getResourceAsStream("/v1/v1-backup.zip")!!.use { input -> v1Zip.outputStream().use { input.copyTo(it) } }
        val v1Photo = ZipFile(v1Zip).use { zip ->
            val entry = zip.entries().toList().single { it.name.endsWith(".jpg") }
            entry.name to zip.getInputStream(entry).readBytes()
        }
        File(context.filesDir, v1Photo.first).apply { parentFile?.mkdirs() }.writeBytes(v1Photo.second)

        val result = migrator().migrateIfNeeded()
        assertEquals(MigrationResult(recipes = 4, photos = 1, mealPlanEntries = 3, collections = 2, shoppingItems = 4), result)

        val out = ByteArrayOutputStream()
        BackupManager(context, database) { 1_765_432_100_123 }.export(out)
        val native = unzip(out.toByteArray())
        val v1 = unzip(v1Zip.readBytes())
        assertEquals(v1.getValue("data.json").decodeToString(), native.getValue("data.json").decodeToString())
        assertEquals(Json.parseToJsonElement(v1.getValue("manifest.json").decodeToString()), Json.parseToJsonElement(native.getValue("manifest.json").decodeToString()))
        assertEquals(v1.keys.filter { !it.endsWith("/") }.toSet(), native.keys)
        assertArrayEquals(v1Photo.second, native.getValue(v1Photo.first))
        // Search works on the migrated v1 data (the v1 FTS5 table was never read).
        assertEquals(4, database.dao().listFullRecipes().size)
        assertEquals(3, database.dao().searchRecipeIds("oeufs").size)
    }

    @Test
    fun relaunchAfterCommitBeforeRenameChangesNothing() = runBlocking {
        installFixture()
        val original = legacyFile.readBytes()
        val first = migrator().migrateIfNeeded()
        val rows = roomDump()
        // State left by a kill right after the commit: v1 file not renamed yet, no flag.
        bakFile.renameTo(legacyFile)
        File(bakFile.path + "-wal").renameTo(File(legacyFile.path + "-wal"))
        File(bakFile.path + "-shm").renameTo(File(legacyFile.path + "-shm"))
        clearFlag()
        reopenDatabase()

        assertEquals(first, migrator().migrateIfNeeded())

        assertEquals(rows, roomDump())
        assertArrayEquals(original, bakFile.readBytes())
        assertFalse(legacyFile.exists())
        assertFalse(File(bakFile.path + ".1").exists())
        assertTrue(settings.isLegacyMigrated())
    }

    @Test
    fun relaunchAfterRenameBeforeFlagChangesNothing() = runBlocking {
        installFixture()
        val first = migrator().migrateIfNeeded()
        val rows = roomDump()
        clearFlag()
        reopenDatabase()

        assertEquals(first, migrator().migrateIfNeeded())

        assertEquals(rows, roomDump())
        assertTrue(bakFile.exists())
        assertTrue(settings.isLegacyMigrated())
    }

    @Test
    fun relaunchInTheMiddleOfTheRenameFinishesIt() = runBlocking {
        installFixture()
        val wal = File(legacyFile.path + "-wal")
        val first = migrator().migrateIfNeeded()
        val rows = roomDump()
        // Killed after renaming the main file, before its -wal.
        File(bakFile.path + "-wal").renameTo(wal)
        clearFlag()

        assertEquals(first, migrator().migrateIfNeeded())

        assertEquals(rows, roomDump())
        assertFalse(wal.exists())
        assertTrue(File(bakFile.path + "-wal").exists())
    }

    @Test
    fun bakIsMigratedAgainWhenRoomLostItsCopy() = runBlocking {
        val db = installFixture()
        migrator().migrateIfNeeded()
        // No flag and no Room data, but the .bak (with its -wal) is there: copied again from it.
        database.close()
        context.deleteDatabase(MijoteDatabase.FILE_NAME)
        database = MijoteDatabase.build(context)
        clearFlag()

        val result = migrator().migrateIfNeeded()

        assertEquals(4, result!!.shoppingItems)
        assertSameRows(sourceDump(db), roomDump())
        assertTrue(bakFile.exists())
        assertFalse(legacyFile.exists())
    }

    @Test
    fun relaunchAfterSuccessIsANoOp() = runBlocking {
        installFixture()
        migrator().migrateIfNeeded()
        val rows = roomDump()
        assertNull(migrator().migrateIfNeeded())
        assertEquals(rows, roomDump())
    }

    @Test
    fun roomRowsWithoutMarkerAreReplacedByTheV1Data() = runBlocking {
        Seeder(context, database).seedIfNeeded("en")
        val db = installFixture()

        migrator().migrateIfNeeded()

        assertSameRows(sourceDump(db), roomDump())
    }

    @Test
    fun acceptsUserVersions1And2() {
        for (version in listOf(1, 2)) {
            runBlocking {
                legacyFile.delete()
                bakFile.delete()
                File(legacyFile.path + "-wal").delete()
                File(legacyFile.path + "-shm").delete()
                File(bakFile.path + "-wal").delete()
                File(bakFile.path + "-shm").delete()
                clearFlag()
                database.close()
                context.deleteDatabase(MijoteDatabase.FILE_NAME)
                database = MijoteDatabase.build(context)
                val db = installFixture(version, wal = false)
                assertEquals(version >= 2, db.fts5)

                assertEquals(4, migrator().migrateIfNeeded()!!.recipes)

                assertSameRows(sourceDump(db), roomDump())
                assertEquals(1, database.dao().searchRecipeIds("chandeleur").size)
                db.connection.close()
                fixture = null
            }
        }
    }

    @Test
    fun rejectsUnknownUserVersionsWithoutTouchingAnything() {
        for (version in listOf(0, 4)) {
            runBlocking {
                val db = installFixture(wal = false, name = "v$version")
                db.connection.exec("PRAGMA user_version = $version")
                db.copyTo(legacyFile)
                val bytes = legacyFile.readBytes()
                try {
                    migrator().migrateIfNeeded()
                    fail("version $version accepted")
                } catch (e: LegacyMigrationException) {
                    assertTrue(e.message!!.contains("$version"))
                }
                assertArrayEquals(bytes, legacyFile.readBytes())
                assertFalse(bakFile.exists())
                assertFalse(settings.isLegacyMigrated())
                assertEquals(0, database.dao().recipeCount())
                db.connection.close()
                fixture = null
            }
        }
    }

    @Test
    fun corruptedDatabaseFailsAndKeepsEverything() = runBlocking {
        legacyFile.parentFile!!.mkdirs()
        val garbage = Random(42).nextBytes(64 * 1024)
        legacyFile.writeBytes(garbage)
        File(context.filesDir, photo).apply { parentFile?.mkdirs() }.writeBytes(PHOTO_BYTES)

        val error = runCatching { migrator().migrateIfNeeded() }.exceptionOrNull()

        assertTrue("migration must fail", error != null)
        assertArrayEquals(garbage, legacyFile.readBytes())
        assertFalse(bakFile.exists())
        assertFalse(settings.isLegacyMigrated())
        assertEquals(0, database.dao().recipeCount())
        assertArrayEquals(PHOTO_BYTES, File(context.filesDir, photo).readBytes())
        assertFalse(File(context.noBackupFilesDir, "legacy-migration").exists())
        // The export cannot read it either, and says so instead of writing an empty backup.
        val exportError = runCatching { migrator().exportLegacy(ByteArrayOutputStream()) }.exceptionOrNull()
        assertTrue(exportError?.message.orEmpty().isNotBlank())
        assertArrayEquals(garbage, legacyFile.readBytes())
    }

    @Test
    fun exportsTheV1DatabaseAsAV1Backup() = runBlocking {
        installFixture()
        val original = legacyFile.readBytes()
        val zip = File(context.cacheDir, "export.zip")

        zip.outputStream().use { migrator().exportLegacy(it) }

        openBackupZip(zip).use { archive ->
            assertEquals(4, archive.data.recipes.size)
            assertEquals(3, archive.data.schemaVersion)
            assertEquals(4, archive.data.shopping.size)
            assertEquals(setOf(photo), archive.photos.keys)
            assertEquals(listOf("Du dimanche", "Vide"), archive.data.collections.map { it.name })
        }
        assertArrayEquals(original, legacyFile.readBytes())
        assertFalse(settings.isLegacyMigrated())
        assertEquals(0, database.dao().recipeCount())
    }

    @Test
    fun newInstallationIsSeededOnce() = runBlocking {
        assertNull(migrator().migrateIfNeeded())
        assertTrue(settings.isLegacyMigrated())
        val seeder = Seeder(context, database) { 1_765_000_000_000 }

        assertTrue(seeder.seedIfNeeded("fr"))
        assertFalse(seeder.seedIfNeeded("fr"))

        val recipes = database.dao().listFullRecipes()
        assertEquals(listOf("Crêpes de la Chandeleur", "Quiche lorraine", "Curry de poulet au lait de coco").sorted(), recipes.map { it.title }.sorted())
        assertEquals("1765000000000", database.dao().getMeta("seeded"))
        for (r in recipes) {
            assertTrue(r.photo!!.matches(Regex("images/[0-9a-f-]{36}\\.jpg")))
            assertTrue(File(context.filesDir, r.photo).length() > 1000)
        }
        val quiche = recipes.single { it.title == "Quiche lorraine" }
        assertEquals(listOf("Pâte brisée", "Garniture"), quiche.sections.map { it.name })
        assertNull(quiche.sections[1].items.last().quantity)
        assertEquals(listOf("classique", "four"), quiche.tags)
    }

    @Test
    fun englishSamplesFollowTheLanguage() = runBlocking {
        Seeder(context, database).seedIfNeeded("en")
        assertEquals(setOf("French crêpes", "Quiche Lorraine", "Coconut chicken curry"), database.dao().listFullRecipes().map { it.title }.toSet())
    }

    @Test
    fun validV1SettingsAreCopiedAndOtherKeysKept() = runBlocking {
        installFixture()
        val prefs = context.getSharedPreferences("CapacitorStorage", 0)
        prefs.edit()
            .putString(
                "mijote.settings",
                """{"state":{"theme":"dark","dynamicColor":false,"seedColor":"#3F6F3A","language":"en","recipeView":"list","magoListName":"Courses","keepScreenOn":false},"version":1}""",
            )
            .putString("mijote.other", "kept")
            .commit()

        migrator().migrateIfNeeded()

        assertEquals(
            Settings(ThemeMode.Dark, false, "#3F6F3A", LanguagePref.En, RecipeView.List, "Courses", keepScreenOn = false, hapticsEnabled = true),
            settings.current(),
        )
        assertEquals("kept", prefs.getString("mijote.other", null))
        assertTrue(prefs.contains("mijote.settings"))
    }

    @Test
    fun unreadableV1SettingsGiveDefaultsAndTheMigrationSucceeds() = runBlocking {
        installFixture()
        context.getSharedPreferences("CapacitorStorage", 0).edit().putString("mijote.settings", "{\"sta").commit()

        assertEquals(4, migrator().migrateIfNeeded()!!.recipes)

        assertEquals(Settings(), settings.current())
        assertTrue(settings.isLegacyMigrated())
    }

    @Test
    fun invalidV1SettingFieldsFallBackOneByOne() = runBlocking {
        installFixture()
        context.getSharedPreferences("CapacitorStorage", 0).edit()
            .putString("mijote.settings", """{"state":{"theme":"neon","dynamicColor":"yes","seedColor":"red","language":"en","keepScreenOn":false,"magoListName":3},"version":1}""")
            .commit()

        migrator().migrateIfNeeded()

        assertEquals(Settings(language = LanguagePref.En, keepScreenOn = false), settings.current())
    }

    private fun unzip(bytes: ByteArray): Map<String, ByteArray> = buildMap {
        ZipInputStream(bytes.inputStream()).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                put(entry.name, zip.readBytes())
            }
        }
    }

    private companion object {
        val PHOTO_BYTES = ByteArray(2048) { (it * 31).toByte() }
    }
}
