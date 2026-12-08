package com.karelisio.mijote.platform

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.karelisio.mijote.domain.ShoppingDraft
import com.karelisio.mijote.domain.buildMagoPayload
import com.karelisio.mijote.domain.buildMagoUrl
import java.io.File

/** The Android share sheet for a text (v1 `shareText`). */
fun shareText(context: Context, title: String, text: String) {
    val send = Intent(Intent.ACTION_SEND).setType("text/plain")
        .putExtra(Intent.EXTRA_SUBJECT, title)
        .putExtra(Intent.EXTRA_TEXT, text)
    context.startActivity(Intent.createChooser(send, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}

/** The share sheet for a file of the cache (FileProvider `cache` path), read access granted. */
fun shareFile(context: Context, file: File, mimeType: String, title: String) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val send = Intent(Intent.ACTION_SEND).setType(mimeType)
        .putExtra(Intent.EXTRA_STREAM, uri)
        .putExtra(Intent.EXTRA_SUBJECT, title)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    send.clipData = ClipData.newRawUri(title, uri)
    context.startActivity(Intent.createChooser(send, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}

/** A file of the cache's `share/` folder, created empty (the folder handed to other apps). */
fun shareCacheFile(context: Context, name: String): File = File(context.cacheDir, "share").apply { mkdirs() }.let { File(it, name) }

/**
 * Opens Mago's `mago://import?data=…` link with the merged items (v1 `sendToMago`); false when no
 * app handles it (Mago not installed): the caller offers a text share instead.
 */
fun openMago(context: Context, drafts: List<ShoppingDraft>, listName: String?, lang: String): Boolean {
    val url = buildMagoUrl(buildMagoPayload(drafts, listName, lang))
    val intent = Intent(Intent.ACTION_VIEW, url.toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    if (intent.resolveActivity(context.packageManager) == null) return false
    return try {
        context.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    }
}
