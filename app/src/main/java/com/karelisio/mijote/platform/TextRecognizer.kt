package com.karelisio.mijote.platform

import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.karelisio.mijote.data.ImageStore
import kotlinx.coroutines.suspendCancellableCoroutine

/** Text on a picture (a recipe page photographed or shared). */
fun interface TextRecognizer {
    /** The text, one line per recognised line, blocks in reading order; "" when there is none. */
    suspend fun recognize(uri: Uri): String
}

/** ML Kit with its Latin model bundled in the APK: on the device, offline, no Play services. */
class MlKitTextRecognizer(private val images: ImageStore) : TextRecognizer {
    override suspend fun recognize(uri: Uri): String {
        // Downscaled first: a full camera picture can exhaust memory, and 2048 px is enough to read.
        val bitmap = images.loadBitmap(uri, MAX_SIZE)
        val client = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        try {
            val text = suspendCancellableCoroutine { cont ->
                client.process(InputImage.fromBitmap(bitmap, 0))
                    .addOnSuccessListener { cont.resumeWith(Result.success(it)) }
                    .addOnFailureListener { cont.resumeWith(Result.failure(it)) }
            }
            return text.textBlocks.joinToString("\n") { block -> block.lines.joinToString("\n") { it.text } }
        } finally {
            // The bitmap is left to the GC: after a cancellation ML Kit may still be reading it.
            client.close()
        }
    }

    private companion object {
        const val MAX_SIZE = 2048
    }
}
