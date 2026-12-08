package com.karelisio.mijote.domain

/* Stored recipe photos, the pure part of v1 (tag v1.2.0) `src/platform/images.ts`. */

/** Photos are stored as `images/<id>.jpg` in the app files directory. */
const val IMAGE_DIR = "images"

/** v1 `compressImage`: longest side at most 1600 px, JPEG quality 0.82. */
const val IMAGE_MAX_SIZE = 1600
const val IMAGE_JPEG_QUALITY = 82

/**
 * Photos are written before their recipe is saved (import review, editor photo pick, backup
 * restore), so a recent unreferenced file may still be about to be used.
 */
const val ORPHAN_GRACE_MS = 24 * 3600 * 1000L

/** [mtime]: last modification time in ms, 0 when unknown. */
data class StoredImage(val path: String, val mtime: Long)

/** Images safe to delete: unreferenced and older than the grace period (unknown mtime: kept). */
fun selectOrphanImages(images: List<StoredImage>, referenced: List<String>, now: Long): List<String> {
    val keep = referenced.toSet()
    return images.filter { it.path !in keep && it.mtime > 0 && now - it.mtime > ORPHAN_GRACE_MS }.map { it.path }
}
