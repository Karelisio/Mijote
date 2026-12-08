package com.karelisio.mijote.data.update

import com.karelisio.mijote.domain.RELEASES_API
import com.karelisio.mijote.domain.ReleaseInfo
import com.karelisio.mijote.domain.isAllowedDownloadHost
import com.karelisio.mijote.domain.parseRelease
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

class UpdateException(val code: String) : IOException(code)

/** GitHub "latest release" and the APK download (github.com only, then GitHub's asset hosts). */
class UpdateClient(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build(),
    private val apiUrl: String = RELEASES_API,
    private val allowHost: (url: String, first: Boolean) -> Boolean = ::isAllowedDownloadHost,
) {
    /** The latest APK release (drafts and prereleases ignored), null when there is none. */
    suspend fun latest(): ReleaseInfo? = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(apiUrl)
            .header("Accept", "application/vnd.github+json")
            .header("X-GitHub-Api-Version", "2022-11-28")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw UpdateException("http_${response.code}")
            parseRelease(Json.parseToJsonElement(response.body.string()))
        }
    }

    /**
     * Downloads [url] into [dest], following redirects by hand so that every host is checked, and
     * checks the file against [sha256] when GitHub published one. [dest] is deleted on failure.
     */
    suspend fun download(url: String, sha256: String?, dest: File, onProgress: (Float) -> Unit) = withContext(Dispatchers.IO) {
        val noRedirects = client.newBuilder().followRedirects(false).followSslRedirects(false).build()
        try {
            var current = url
            for (hop in 0..MAX_REDIRECTS) {
                if (!allowHost(current, hop == 0)) throw UpdateException("bad_url")
                val response = noRedirects.newCall(Request.Builder().url(current).build()).execute()
                if (response.isRedirect) {
                    val location = response.header("Location")
                    response.close()
                    current = location?.let { response.request.url.resolve(it)?.toString() } ?: throw UpdateException("bad_url")
                    continue
                }
                response.use {
                    if (!it.isSuccessful) throw UpdateException("http_${it.code}")
                    val total = it.body.contentLength()
                    val digest = MessageDigest.getInstance("SHA-256")
                    dest.parentFile?.mkdirs()
                    it.body.byteStream().use { input ->
                        dest.outputStream().use { out ->
                            val buffer = ByteArray(64 * 1024)
                            var done = 0L
                            while (true) {
                                ensureActive()
                                val read = input.read(buffer)
                                if (read < 0) break
                                out.write(buffer, 0, read)
                                digest.update(buffer, 0, read)
                                done += read
                                if (total > 0) onProgress((done.toFloat() / total).coerceIn(0f, 1f))
                            }
                        }
                    }
                    val hex = digest.digest().joinToString("") { b -> "%02x".format(b) }
                    if (sha256 != null && !sha256.equals(hex, ignoreCase = true)) throw UpdateException("checksum")
                }
                return@withContext
            }
            throw UpdateException("redirects")
        } catch (e: Throwable) {
            // A partial or altered file must never be installed later.
            dest.delete()
            throw e
        }
    }

    private companion object {
        const val MAX_REDIRECTS = 5
    }
}
