package com.karelisio.mijote.data.db

import android.content.Context
import androidx.room3.withWriteTransaction
import com.karelisio.mijote.domain.newId
import com.karelisio.mijote.domain.sampleRecipes
import java.io.File
import java.io.IOException

/** Sample recipes of a new installation (v1 `seedOnFirstLaunch` + `createSamplePhotos`). */
class Seeder(
    private val context: Context,
    private val database: MijoteDatabase,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    /**
     * Adds the samples in [lang] ("fr" or "en") unless app_meta 'seeded' is set: recipes and flag in
     * one transaction, so an interrupted seeding is retried, never duplicated.
     */
    suspend fun seedIfNeeded(lang: String): Boolean {
        val dao = database.dao()
        if (dao.getMeta(SEEDED) != null) return false
        val photos = SAMPLE_PHOTOS.map(::copySamplePhoto)
        val now = clock()
        return database.withWriteTransaction {
            if (dao.getMeta(SEEDED) != null) return@withWriteTransaction false
            sampleRecipes(lang, now).forEachIndexed { i, r -> dao.saveRecipe(r.copy(photo = photos[i])) }
            dao.setMeta(SEEDED, now.toString())
            true
        }
    }

    /** Settings → "Sample recipes": adds them again (new ids each time), whatever 'seeded' says (v1). */
    suspend fun addSamples(lang: String) {
        val dao = database.dao()
        val photos = SAMPLE_PHOTOS.map(::copySamplePhoto)
        val now = clock()
        database.withWriteTransaction {
            sampleRecipes(lang, now).forEachIndexed { i, r -> dao.saveRecipe(r.copy(photo = photos[i])) }
        }
    }

    /** Copies a bundled photo to `images/<id>.jpg`, like the photos v1 stored; null when it fails. */
    private fun copySamplePhoto(asset: String): String? = try {
        val path = "images/${newId()}.jpg"
        val target = File(context.filesDir, path)
        target.parentFile?.mkdirs()
        context.assets.open("samples/$asset").use { input -> target.outputStream().use { input.copyTo(it) } }
        path
    } catch (_: IOException) {
        null
    }

    companion object {
        const val SEEDED = "seeded"
        /** Same order as the sample recipes. */
        private val SAMPLE_PHOTOS = listOf("crepes.jpg", "quiche.jpg", "curry.jpg")
    }
}
