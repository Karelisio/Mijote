package com.karelisio.mijote.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import com.karelisio.mijote.domain.IMAGE_DIR
import com.karelisio.mijote.domain.IMAGE_JPEG_QUALITY
import com.karelisio.mijote.domain.IMAGE_MAX_SIZE
import com.karelisio.mijote.domain.StoredImage
import com.karelisio.mijote.domain.newId
import com.karelisio.mijote.domain.safeHttpUrl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import kotlin.math.max

/** Recipe photos in `filesDir/images/`, referenced by their relative path as in v1. */
class ImageStore(private val context: Context) {
    private val dir get() = File(context.filesDir, IMAGE_DIR)

    fun file(path: String) = File(context.filesDir, path)

    /**
     * Downscales [uri] to [IMAGE_MAX_SIZE] px on its longest side (EXIF orientation applied),
     * re-encodes it as JPEG and stores it; returns its relative path (v1 `saveImage`).
     */
    suspend fun importImage(uri: Uri): String = withContext(Dispatchers.IO) {
        val bitmap = loadBitmap(uri, IMAGE_MAX_SIZE)
        val path = "$IMAGE_DIR/${newId()}.jpg"
        val target = file(path)
        target.parentFile?.mkdirs()
        target.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, IMAGE_JPEG_QUALITY, it) }
        bitmap.recycle()
        path
    }

    /** A downloaded picture (import review), stored like [importImage]. */
    suspend fun importBytes(bytes: ByteArray): String = withContext(Dispatchers.IO) {
        val temp = File.createTempFile("download", ".img", context.cacheDir)
        try {
            temp.writeBytes(bytes)
            importImage(Uri.fromFile(temp))
        } finally {
            temp.delete()
        }
    }

    /**
     * The photo of an imported page (og:image, JSON-LD image), downloaded then stored like
     * [importImage]; null when its URL is not https.
     */
    suspend fun download(url: String, fetcher: OkHttpPageFetcher): String? {
        val safe = safeHttpUrl(url)?.takeIf { it.startsWith("https://", ignoreCase = true) } ?: return null
        return importBytes(fetcher.fetchBytes(safe))
    }

    /** [uri] decoded upright, its longest side at most [maxSize] px (also used for text recognition). */
    suspend fun loadBitmap(uri: Uri, maxSize: Int): Bitmap = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        val longest = max(bounds.outWidth, bounds.outHeight)
        if (longest <= 0) throw IOException("not an image: $uri")
        var sample = 1
        while (longest / (sample * 2) >= maxSize) sample *= 2
        val decoded = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: throw IOException("unreadable image: $uri")
        val orientation = try {
            resolver.openInputStream(uri)?.use { ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, 0) } ?: 0
        } catch (_: IOException) {
            0
        }
        val scale = minOf(1f, maxSize.toFloat() / max(decoded.width, decoded.height))
        val matrix = orientationMatrix(orientation).apply { postScale(scale, scale) }
        val bitmap = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
        if (bitmap !== decoded) decoded.recycle()
        bitmap
    }

    /** A content:// URI the camera app writes its picture to (`TakePicture`). */
    fun cameraUri(): Uri {
        val capture = File(context.cacheDir, "camera/capture.jpg")
        capture.parentFile?.mkdirs()
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", capture)
    }

    suspend fun delete(path: String) = withContext(Dispatchers.IO) { file(path).delete() }

    suspend fun list(): List<StoredImage> = withContext(Dispatchers.IO) {
        dir.listFiles().orEmpty().filter { it.isFile }.map { StoredImage("$IMAGE_DIR/${it.name}", it.lastModified()) }
    }

    private fun orientationMatrix(orientation: Int) = Matrix().apply {
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                postRotate(90f)
                postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                postRotate(270f)
                postScale(-1f, 1f)
            }
        }
    }
}
