package com.karelisio.mijote.data

import com.karelisio.mijote.domain.ImportException
import com.karelisio.mijote.domain.PageFetcher
import com.karelisio.mijote.domain.decodeHtml
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.io.InterruptedIOException
import java.util.concurrent.TimeUnit

/** [PageFetcher] over OkHttp with the v1 request settings (mobile Chrome user agent, French first). */
class OkHttpPageFetcher(val client: OkHttpClient = newClient()) : PageFetcher {
    override suspend fun fetchText(url: String): String {
        val (bytes, contentType) = get(url, MAX_PAGE_BYTES)
        return decodeHtml(bytes, contentType)
    }

    /** A recipe photo, same rules as [fetchText] (v1 `fetchBinary`). */
    suspend fun fetchBytes(url: String): ByteArray = get(url, MAX_IMAGE_BYTES).first

    /** Body and Content-Type; cancelling the coroutine cancels the call. */
    private suspend fun get(url: String, limit: Long): Pair<ByteArray, String?> {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", PageFetcher.USER_AGENT)
            .header("Accept-Language", PageFetcher.ACCEPT_LANGUAGE)
            .build()
        try {
            return suspendCancellableCoroutine { cont ->
                val call = client.newCall(request)
                cont.invokeOnCancellation { call.cancel() }
                call.enqueue(object : Callback {
                    override fun onFailure(call: Call, e: IOException) = cont.resumeWith(Result.failure(e))

                    override fun onResponse(call: Call, response: Response) =
                        cont.resumeWith(runCatching { response.use { read(it, limit) } })
                })
            }
        } catch (e: InterruptedIOException) {
            // SocketTimeoutException (connect / read) and OkHttp's own "timeout".
            throw ImportException("timeout")
        }
    }

    private fun read(response: Response, limit: Long): Pair<ByteArray, String?> {
        if (!response.isSuccessful) throw ImportException("http_${response.code}")
        val source = response.body.source()
        if (source.request(limit + 1)) throw ImportException("too_large")
        return source.readByteArray() to response.header("Content-Type")
    }

    companion object {
        /** v1 had no limit (the WebView held the page): 10 MB stops a runaway download. */
        const val MAX_PAGE_BYTES = 10L * 1024 * 1024
        const val MAX_IMAGE_BYTES = 20L * 1024 * 1024

        fun newClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(PageFetcher.CONNECT_TIMEOUT_MS, TimeUnit.MILLISECONDS)
            .readTimeout(PageFetcher.READ_TIMEOUT_MS, TimeUnit.MILLISECONDS)
            .build()
    }
}
