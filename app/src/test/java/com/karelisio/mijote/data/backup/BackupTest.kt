package com.karelisio.mijote.data.backup

import com.karelisio.mijote.data.DataTest
import com.karelisio.mijote.data.db.Seeder
import com.karelisio.mijote.domain.ShoppingItem
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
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
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

@RunWith(RobolectricTestRunner::class)
class BackupTest : DataTest() {
    private var now = 1_765_000_000_000
    private val backups by lazy { BackupManager(context, database) { now } }
    private val dao get() = database.dao()

    /** Samples + a collection, two meals and a shopping item, like the v1 `populatedDb`. */
    private suspend fun populate() {
        Seeder(context, database) { now }.seedIfNeeded("fr")
        val first = dao.listFullRecipes().first()
        dao.createCollection("col-1", "Du dimanche", "bookmark", 1_700_000_000_000)
        dao.setRecipeCollections(first.id, listOf("col-1"), 1_700_000_000_001)
        dao.addMeal("meal-1", "2026-10-01", "dinner", first.id, "", 2)
        dao.addMeal("meal-2", "2026-10-02", "lunch", null, "Restes", null)
        dao.upsertShoppingItems(listOf(ShoppingItem("shop-1", "citron", 2.0, recipeTitles = listOf("Crêpes"), position = 1, createdAt = 5)))
    }

    private fun resource(name: String): File =
        File(context.cacheDir, name).also { f -> javaClass.getResourceAsStream("/v1/$name")!!.use { i -> f.outputStream().use { i.copyTo(it) } } }

    private fun exportBytes(): ByteArray = ByteArrayOutputStream().also { runBlocking { backups.export(it) } }.toByteArray()

    private fun zipOf(vararg entries: Pair<String, String>): File = File(context.cacheDir, "test-${entries.size}.zip").also { f ->
        ZipOutputStream(f.outputStream()).use { zip ->
            for ((name, text) in entries) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(text.toByteArray())
                zip.closeEntry()
            }
        }
    }

    private fun codeOf(block: () -> Unit): String = try {
        block()
        "no error"
    } catch (e: BackupError) {
        e.code.key
    }

    @Test
    fun importsABackupWrittenByV1() = runBlocking {
        Seeder(context, database).seedIfNeeded("en") // replaced by the restore
        val zip = resource("v1-backup.zip")
        val v1Data = ZipFile(zip).use { Json.parseToJsonElement(it.getInputStream(it.getEntry("data.json")).readBytes().decodeToString()) }
        val photo = ZipFile(zip).use { z -> z.entries().toList().single { it.name.endsWith(".jpg") }.let { it.name to z.getInputStream(it).readBytes() } }

        backups.restore(zip)

        // What v1 wrote comes back out, except the photo missing from the archive (dropped, as v1).
        val expected = v1Data.jsonObject.toMutableMap()
        expected["exportedAt"] = JsonPrimitive(now)
        expected["recipes"] = JsonArray(
            v1Data.jsonObject.getValue("recipes").jsonArray.map { r ->
                val o = r.jsonObject
                if ((o["photo"] as? JsonPrimitive)?.content == "images/missing-file.jpg") JsonObject(o + ("photo" to JsonNull)) else o
            },
        )
        val native = ZipFile(File(context.cacheDir, "out.zip").also { it.writeBytes(exportBytes()) }).use {
            Json.parseToJsonElement(it.getInputStream(it.getEntry("data.json")).readBytes().decodeToString())
        }
        assertEquals(JsonObject(expected), native)
        assertArrayEquals(photo.second, File(context.filesDir, photo.first).readBytes())
        assertTrue(File(context.filesDir, "backups/${BackupManager.SAFETY_NAME}").isFile)
        assertEquals(3, dao.searchRecipeIds("oeufs").size)
        assertEquals(listOf("Du dimanche", "Vide"), dao.listCollections().map { it.name })
        assertEquals(listOf(2, 0), dao.listCollections().map { it.recipeCount })
    }

    @Test
    fun roundTripsTheWholeDatabase() = runBlocking {
        populate()
        val before = collectBackupData(dao, 3, now)
        val zip = File(context.cacheDir, "round.zip").also { it.writeBytes(exportBytes()) }
        dao.clearUserData()
        Seeder(context, database).seedIfNeeded("en")

        backups.restore(zip)

        assertEquals(before, collectBackupData(dao, 3, now))
        assertEquals(1, dao.searchRecipeIds("quiche").size)
        assertEquals(1, dao.searchRecipeIds("crepes").size)
    }

    @Test
    fun writesTheV1ArchiveLayout() = runBlocking {
        populate()
        val zip = File(context.cacheDir, "layout.zip").also { it.writeBytes(exportBytes()) }
        ZipFile(zip).use { z ->
            val names = z.entries().toList().map { it.name }
            assertEquals(listOf("data.json", "manifest.json"), names.take(2))
            val photos = z.entries().toList().filter { it.name.startsWith("images/") }
            assertEquals(3, photos.size)
            assertTrue(photos.all { it.method == ZipEntry.STORED })
            assertEquals(ZipEntry.DEFLATED, z.getEntry("data.json").method)
            val data = z.getInputStream(z.getEntry("data.json")).readBytes().decodeToString()
            assertTrue(data.startsWith("""{"app":"Mijote","format":1,"schemaVersion":3,"exportedAt":1765000000000,"recipes":[{"id":"""))
            assertTrue(data.contains(""""quantity":250,"quantityMax":null,"unit":"g","name":"farine","note":"""""))
            assertTrue(data.contains(""""recipeTitles":["Crêpes"]"""))
            val manifest = z.getInputStream(z.getEntry("manifest.json")).readBytes().decodeToString()
            assertEquals(
                "{\n  \"app\": \"Mijote\",\n  \"format\": 1,\n  \"schemaVersion\": 3,\n  \"exportedAt\": \"2025-12-06T05:46:40.000Z\",\n" +
                    "  \"recipes\": 3,\n  \"images\": 3\n}",
                manifest,
            )
        }
    }

    @Test
    fun dropsMissingPhotosUnsafePathsAndUnsafeLinks() = runBlocking {
        populate()
        val recipes = dao.listFullRecipes()
        dao.saveRecipe(recipes[0].copy(photo = "images/missing.jpg", sourceUrl = "javascript:alert(1)"))
        dao.saveRecipe(recipes[1].copy(photo = "../../etc/passwd", sourceUrl = "https://www.marmiton.org/x"))
        val zip = File(context.cacheDir, "unsafe.zip").also { it.writeBytes(exportBytes()) }

        openBackupZip(zip).use { archive ->
            val byId = archive.data.recipes.associateBy { it.id }
            assertNull(byId.getValue(recipes[0].id).photo)
            assertNull(byId.getValue(recipes[0].id).sourceUrl)
            assertNull(byId.getValue(recipes[1].id).photo)
            assertEquals("https://www.marmiton.org/x", byId.getValue(recipes[1].id).sourceUrl)
            assertEquals(setOf(recipes[2].photo), archive.photos.keys)
        }
    }

    @Test
    fun tellsADamagedArchiveFromAForeignOrNewerOne() {
        val valid = """"recipes":[],"collections":[],"mealPlan":[],"shopping":[]"""
        val random = File(context.cacheDir, "random.zip").also { it.writeBytes(byteArrayOf(1, 2, 3, 4)) }
        assertEquals("corrupted", codeOf { openBackupZip(random) })
        assertEquals("corrupted", codeOf { openBackupZip(zipOf("data.json" to """{"app":"Mijote",""")) })
        assertEquals("invalid", codeOf { openBackupZip(zipOf("manifest.json" to "{}")) })
        assertEquals("invalid", codeOf { parseBackupData("""{"app":"Other"}""") })
        assertEquals("invalid", codeOf { parseBackupData("""{"app":"Mijote","format":"1",$valid}""") })
        assertEquals("newer", codeOf { parseBackupData("""{"app":"Mijote","format":2,$valid}""") })
        assertEquals("newer", codeOf { parseBackupData("""{"app":"Mijote","format":1,"schemaVersion":4,$valid}""") })
        assertEquals("invalid", codeOf { parseBackupData("""{"app":"Mijote","format":1,"recipes":[{}],"collections":[],"mealPlan":[],"shopping":[]}""") })
        assertEquals("invalid", codeOf { parseBackupData("""{"app":"Mijote","format":1,"recipes":[]}""") })
        assertEquals("no error", codeOf { parseBackupData("""{"app":"Mijote","format":1,"schemaVersion":2,$valid}""") })
    }

    @Test
    fun aFailedRestoreLeavesTheDataAsItWas() = runBlocking {
        populate()
        val before = collectBackupData(dao, 3, now)
        val corrupted = File(context.cacheDir, "bad.zip").also { it.writeBytes(ByteArray(100) { 7 }) }
        try {
            backups.restore(corrupted)
            fail()
        } catch (e: BackupError) {
            assertEquals(BackupError.Code.Corrupted, e.code)
        }
        assertEquals(before, collectBackupData(dao, 3, now))
    }

    @Test
    fun noSafetyCopyMeansNothingIsReplaced() = runBlocking {
        populate()
        val zip = File(context.cacheDir, "good.zip").also { it.writeBytes(exportBytes()) }
        dao.deleteRecipe(dao.listFullRecipes().first().id)
        val before = collectBackupData(dao, 3, now)
        File(context.filesDir, BackupManager.BACKUP_DIR).writeText("not a directory")
        try {
            backups.restore(zip)
            fail()
        } catch (e: BackupError) {
            assertEquals(BackupError.Code.SafetyFailed, e.code)
        }
        assertEquals(before, collectBackupData(dao, 3, now))
    }

    @Test
    fun keepsFiveBackupsPlusThePreRestoreCopyAndListsV1Ones() = runBlocking {
        populate()
        val dir = File(context.filesDir, BackupManager.BACKUP_DIR).apply { mkdirs() }
        // Left by v1 (same names), and a file that is not a backup.
        File(dir, "mijote-20250101-080000.zip").apply { writeBytes(exportBytes()); setLastModified(1_000) }
        File(dir, "notes.txt").writeText("x")
        backups.backupNow()
        backups.restore(backups.listBackups().first().file) // writes the safety copy
        repeat(6) {
            now += 1000
            backups.backupNow()
        }
        val list = backups.listBackups()
        assertEquals(5, list.count { !it.isSafetyCopy })
        assertEquals(1, list.count { it.isSafetyCopy })
        assertFalse(File(dir, "mijote-20250101-080000.zip").exists())
        assertTrue(File(dir, "notes.txt").exists())
        assertEquals(now.toString(), dao.getMeta(BackupManager.LAST_BACKUP_AT))
        assertTrue(list.zipWithNext().all { (a, b) -> a.date >= b.date })
    }

    @Test
    fun listsBackupsLeftByV1() {
        val dir = File(context.filesDir, BackupManager.BACKUP_DIR).apply { mkdirs() }
        File(dir, "mijote-20251201-101010.zip").writeText("zip")
        File(dir, BackupManager.SAFETY_NAME).writeText("zip")
        assertEquals(setOf("mijote-20251201-101010.zip", BackupManager.SAFETY_NAME), backups.listBackups().map { it.file.name }.toSet())
    }

    @Test
    fun dailyBackupRunsOncePerDayAndNotForAnEmptyCookbook() = runBlocking {
        assertFalse(backups.runAutoBackupIfDue())
        populate()
        assertTrue(backups.runAutoBackupIfDue())
        now += 3_600_000
        assertFalse(backups.runAutoBackupIfDue())
        now += 24 * 3_600_000
        assertTrue(backups.runAutoBackupIfDue())
        assertEquals(2, backups.listBackups().size)
    }
}
