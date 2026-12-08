package com.karelisio.mijote.data.backup

import com.karelisio.mijote.data.db.CollectionEntity
import com.karelisio.mijote.data.db.CollectionRecipeEntity
import com.karelisio.mijote.data.db.MealPlanEntity
import com.karelisio.mijote.data.db.MijoteDao
import com.karelisio.mijote.data.db.MijoteDatabase
import com.karelisio.mijote.domain.MealPlanEntry
import com.karelisio.mijote.domain.Recipe
import com.karelisio.mijote.domain.ShoppingItem
import com.karelisio.mijote.domain.safeHttpUrl
import androidx.room3.withWriteTransaction
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.put
import java.io.File
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipException
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

/*
 * The v1 backup archive (tag v1.2.0: src/features/backup/backupData.ts), byte-compatible both ways:
 * data.json (the BackupData below), manifest.json, and the photos at their relative path.
 */

const val BACKUP_FORMAT = 1

/** Why a backup cannot be restored (v1 `BackupErrorCode`). */
class BackupError(val code: Code, cause: Throwable? = null) : Exception("backup: ${code.key}", cause) {
    enum class Code(val key: String) { Corrupted("corrupted"), Invalid("invalid"), Newer("newer"), SafetyFailed("safety_failed") }
}

@Serializable
data class BackupCollection(
    val id: String,
    val name: String,
    val icon: String = "bookmark",
    val position: Int = 0,
    val createdAt: Long = 0,
    val recipeIds: List<String> = emptyList(),
)

@Serializable
data class BackupData(
    val app: String = "Mijote",
    val format: Int = BACKUP_FORMAT,
    val schemaVersion: Int = MijoteDatabase.V1_SCHEMA_VERSION,
    val exportedAt: Long = 0,
    val recipes: List<Recipe> = emptyList(),
    val collections: List<BackupCollection> = emptyList(),
    val mealPlan: List<MealPlanEntry> = emptyList(),
    val shopping: List<ShoppingItem> = emptyList(),
)

/** Writes every key, nulls included, like `JSON.stringify`; reads tolerantly. */
internal val backupJson = Json {
    encodeDefaults = true
    ignoreUnknownKeys = true
    coerceInputValues = true
}

/** Everything in the database, as v1 `collectBackupData`. */
suspend fun collectBackupData(dao: MijoteDao, schemaVersion: Int, now: Long): BackupData {
    val recipes = dao.listFullRecipes()
    val members = dao.collectionMembers()
    return BackupData(
        schemaVersion = schemaVersion,
        exportedAt = now,
        recipes = recipes,
        collections = dao.collectionRows().map { c ->
            BackupCollection(c.id, c.name, c.icon, c.position, c.createdAt, members.filter { it.collectionId == c.id }.map { it.recipeId })
        },
        mealPlan = dao.allMeals(),
        shopping = dao.listShopping(),
    )
}

private fun JsonElement?.isJsonNumber() = this is JsonPrimitive && !isString && doubleOrNull != null

private fun JsonElement?.isJsonString() = this is JsonPrimitive && isString

/** Structural validation of an untrusted data.json, in the order of v1 `parseBackupData`. */
fun parseBackupData(text: String): BackupData {
    val raw = try {
        Json.parseToJsonElement(text)
    } catch (e: Exception) {
        throw BackupError(BackupError.Code.Corrupted, e)
    }
    val invalid = BackupError(BackupError.Code.Invalid)
    if (raw !is JsonObject || (raw["app"] as? JsonPrimitive)?.takeIf { it.isString }?.content != "Mijote" ||
        !raw["format"].isJsonNumber()
    ) {
        throw invalid
    }
    // Written by a newer Mijote: its data may not fit this version's database.
    if ((raw["format"] as JsonPrimitive).doubleOrNull!! > BACKUP_FORMAT) throw BackupError(BackupError.Code.Newer)
    val schema = raw["schemaVersion"]
    if (schema.isJsonNumber() && (schema as JsonPrimitive).doubleOrNull!! > MijoteDatabase.V1_SCHEMA_VERSION) {
        throw BackupError(BackupError.Code.Newer)
    }
    for (key in listOf("recipes", "collections", "mealPlan", "shopping")) if (raw[key] !is JsonArray) throw invalid
    for (r in raw["recipes"] as JsonArray) {
        if (r !is JsonObject || !r["id"].isJsonString() || !r["title"].isJsonString() || r["sections"] !is JsonArray || r["steps"] !is JsonArray) {
            throw invalid
        }
    }
    val data = try {
        backupJson.decodeFromJsonElement(BackupData.serializer(), raw)
    } catch (e: Exception) {
        throw BackupError(BackupError.Code.Invalid, e)
    }
    // Only http(s) sources: an archive must not bring a javascript: link into the app.
    return data.copy(recipes = data.recipes.map { it.copy(sourceUrl = safeHttpUrl(it.sourceUrl)) })
}

/** Plain photo paths inside images/ only (no traversal), as v1. */
private val PHOTO_PATH = Regex("^images/[\\w-]+\\.(jpe?g|png|webp)$", RegexOption.IGNORE_CASE)

fun isSafePhotoPath(path: String) = PHOTO_PATH.matches(path)

/**
 * Writes the archive. Photos (`filesDir`-relative path → file) are JPEGs, already compressed: stored
 * as they are, like v1; data.json and manifest.json are deflated. Missing photo files are skipped.
 */
fun writeBackupZip(data: BackupData, filesDir: File, out: OutputStream) {
    val photos = data.recipes.mapNotNull { it.photo }.distinct()
        .filter { isSafePhotoPath(it) && File(filesDir, it).isFile }
    ZipOutputStream(out).use { zip ->
        zip.putNextEntry(ZipEntry("data.json"))
        zip.write(backupJson.encodeToString(BackupData.serializer(), data).toByteArray())
        zip.closeEntry()
        val manifest = buildJsonObject {
            put("app", data.app)
            put("format", data.format)
            put("schemaVersion", data.schemaVersion)
            put("exportedAt", isoDate(data.exportedAt))
            put("recipes", data.recipes.size)
            put("images", photos.size)
        }
        zip.putNextEntry(ZipEntry("manifest.json"))
        zip.write(prettyJson.encodeToString(JsonObject.serializer(), manifest).toByteArray())
        zip.closeEntry()
        for (path in photos) {
            val bytes = File(filesDir, path).readBytes()
            zip.putNextEntry(
                ZipEntry(path).apply {
                    method = ZipEntry.STORED
                    size = bytes.size.toLong()
                    compressedSize = bytes.size.toLong()
                    crc = CRC32().apply { update(bytes) }.value
                },
            )
            zip.write(bytes)
            zip.closeEntry()
        }
    }
}

/** `JSON.stringify(manifest, null, 2)`. */
private val prettyJson = Json {
    prettyPrint = true
    prettyPrintIndent = "  "
}

/** `new Date(ms).toISOString()`: UTC with milliseconds. */
internal fun isoDate(ms: Long): String =
    SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }.format(Date(ms))

/** A validated archive: its data, and the photos it holds (path → zip entry). */
class BackupArchive(private val zip: ZipFile, val data: BackupData, val photos: Map<String, ZipEntry>) : AutoCloseable {
    /** Writes the photos into `filesDir`, at their relative path. */
    fun extractPhotos(filesDir: File) {
        for ((path, entry) in photos) {
            val target = File(filesDir, path)
            target.parentFile?.mkdirs()
            zip.getInputStream(entry).use { input -> target.outputStream().use { input.copyTo(it) } }
        }
    }

    override fun close() = zip.close()
}

/** Opens and validates an archive; recipes whose photo is not in it lose their photo, as v1. */
fun openBackupZip(file: File): BackupArchive {
    val zip = try {
        ZipFile(file)
    } catch (e: Exception) {
        throw BackupError(BackupError.Code.Corrupted, e)
    }
    try {
        val entry = zip.getEntry("data.json") ?: throw BackupError(BackupError.Code.Invalid)
        val text = try {
            zip.getInputStream(entry).use { it.readBytes().decodeToString() }
        } catch (e: ZipException) {
            throw BackupError(BackupError.Code.Corrupted, e)
        }
        val data = parseBackupData(text)
        val photos = data.recipes.mapNotNull { it.photo }.distinct()
            .filter { isSafePhotoPath(it) }
            .mapNotNull { path -> zip.getEntry(path)?.let { path to it } }
            .toMap()
        val kept = data.copy(recipes = data.recipes.map { if (it.photo != null && it.photo !in photos) it.copy(photo = null) else it })
        return BackupArchive(zip, kept, photos)
    } catch (e: Exception) {
        zip.close()
        throw e
    }
}

/** Replaces the whole database content with the backup, in one transaction (v1 `restoreBackupData`). */
suspend fun restoreBackupData(database: MijoteDatabase, data: BackupData) {
    val dao = database.dao()
    database.withWriteTransaction {
        dao.clearUserData()
        for (r in data.recipes) dao.saveRecipe(r)
        val recipeIds = data.recipes.map { it.id }.toSet()
        for (c in data.collections) {
            dao.insertCollection(CollectionEntity(c.id, c.name, c.icon, c.position, c.createdAt))
            for (rid in c.recipeIds.filter { it in recipeIds }) dao.insertCollectionRecipe(CollectionRecipeEntity(c.id, rid, c.createdAt))
        }
        data.mealPlan.forEachIndexed { i, m ->
            if (m.recipeId == null || m.recipeId in recipeIds) {
                dao.insertMeal(MealPlanEntity(m.id, m.date, m.slot, m.recipeId, m.text, m.servings, i))
            }
        }
        dao.upsertShoppingItems(data.shopping)
    }
}
