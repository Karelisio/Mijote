package com.karelisio.mijote.domain

import java.nio.charset.Charset
import kotlin.coroutines.cancellation.CancellationException

/* Import entry points and the pure part of fetching, as v1 (tag v1.2.0) `src/import/index.ts` and `fetchPage.ts`. */

/** Raw ingredient lines of one section ("" = default section). */
data class ImportedSection(val name: String, val lines: List<String>)

/** Output of every import path (URL, text, share) before user review. */
data class ImportedRecipe(
    val title: String,
    val imageUrl: String? = null,
    val servings: Int? = null,
    val prepMinutes: Int? = null,
    val cookMinutes: Int? = null,
    val category: String? = null,
    val tags: List<String> = emptyList(),
    val sourceUrl: String? = null,
    val sections: List<ImportedSection> = emptyList(),
    val steps: List<String> = emptyList(),
    val notes: String = "",
)

/**
 * An import failure the UI explains: `no_recipe`, `insecure_http` (an http:// page not available
 * over https: Android blocks clear-text traffic), `timeout`, `http_<status>`, `too_large`.
 */
class ImportException(val code: String) : Exception(code)

/** Network side of an import (`OkHttpPageFetcher`), with the request settings of v1. */
fun interface PageFetcher {
    /**
     * The page as text (see [decodeHtml]). Throws [ImportException] `http_<status>` on a non-2xx
     * reply and `timeout` when the site does not answer in time; any other exception is a
     * network failure.
     */
    suspend fun fetchText(url: String): String

    companion object {
        const val USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Mobile Safari/537.36"
        const val ACCEPT_LANGUAGE = "fr-FR,fr;q=0.9,en;q=0.8"
        const val CONNECT_TIMEOUT_MS = 15_000L
        const val READ_TIMEOUT_MS = 20_000L
    }
}

private val JSON_START = jsRegex("""^\s*[\[{]""")
private val HTTP_PREFIX = jsRegex("""^http://""", ignoreCase = true)
private val HTTP_STATUS = jsRegex("""^http_\d+$""")

/** A JSON reply (a recipe API, a schema.org document) is read like a page's JSON-LD block. */
fun asHtml(body: String): String {
    if (!JSON_START.containsMatchIn(body)) return body
    return "<script type=\"application/ld+json\">${body.replace("<", "\\u003c")}</script>"
}

/**
 * Fetches and parses a recipe page; an http:// link is tried over https first. Throws
 * [ImportException] `no_recipe`, `insecure_http`, `timeout` or `http_<status>`.
 */
suspend fun importFromUrl(url: String, fetcher: PageFetcher): ImportedRecipe {
    var target = url
    val body: String
    if (HTTP_PREFIX.containsMatchIn(url)) {
        val secure = url.replaceFirst(HTTP_PREFIX, "https://")
        body = try {
            fetcher.fetchText(secure).also { target = secure }
        } catch (e: CancellationException) {
            throw e
        } catch (e: ImportException) {
            // The site answered over https (e.g. 404): nothing to do with clear text.
            if (HTTP_STATUS.containsMatchIn(e.code)) throw e
            throw ImportException("insecure_http")
        } catch (e: Exception) {
            throw ImportException("insecure_http")
        }
    } else {
        body = fetcher.fetchText(url)
    }
    return parseRecipeHtml(asHtml(body), target) ?: throw ImportException("no_recipe")
}

private val SHARED_TEXT_URL_RE = jsRegex("""https?://\S+""")
private val TRAILING_URL_PUNCT_RE = jsRegex("""[).,;:!?]+$""")

/** First http(s) URL of arbitrary shared text ("Regarde cette recette https://... via Marmiton"). */
fun normalizeUrl(input: String): String? =
    SHARED_TEXT_URL_RE.find(input)?.value?.replace(TRAILING_URL_PUNCT_RE, "")

private val HEADER_CHARSET = Regex("""charset\s*=\s*["']?([\w.:-]+)""", RegexOption.IGNORE_CASE)
private val META_CHARSET = Regex("""<meta[^>]+charset\s*=\s*["']?([\w.:-]+)""", RegexOption.IGNORE_CASE)

/**
 * Page bytes → text (v1 let the WebView/Capacitor decode): byte order mark, then the
 * Content-Type charset, then a `<meta charset>` in the first 1024 bytes, else UTF-8.
 */
fun decodeHtml(bytes: ByteArray, contentType: String?): String {
    fun charset(name: String?): Charset? = name?.let { runCatching { Charset.forName(it) }.getOrNull() }
    val bom = when {
        bytes.size >= 3 && bytes[0] == 0xEF.toByte() && bytes[1] == 0xBB.toByte() && bytes[2] == 0xBF.toByte() -> Charsets.UTF_8 to 3
        bytes.size >= 2 && bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte() -> Charsets.UTF_16BE to 2
        bytes.size >= 2 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xFE.toByte() -> Charsets.UTF_16LE to 2
        else -> null
    }
    if (bom != null) return String(bytes, bom.second, bytes.size - bom.second, bom.first)
    val head = String(bytes, 0, minOf(bytes.size, 1024), Charsets.ISO_8859_1)
    val cs = charset(contentType?.let { HEADER_CHARSET.find(it)?.groupValues?.get(1) })
        ?: charset(META_CHARSET.find(head)?.groupValues?.get(1))
        ?: Charsets.UTF_8
    return String(bytes, cs)
}

/** What to do with content shared to Mijote: a link is fetched, anything else is parsed as text. */
sealed interface SharedImport {
    data class Link(val url: String) : SharedImport
    data class Text(val text: String) : SharedImport
}

/** v1 ImportPage: a link with little text around it is a link; the subject heads a shared text. */
fun classifyShare(text: String, subject: String): SharedImport {
    val link = normalizeUrl(text)
    val rest = if (link != null) text.replaceFirst(link, "").jsTrim() else text
    if (link != null && rest.length < 200) return SharedImport.Link(link)
    return SharedImport.Text(if (subject.isNotEmpty() && !text.startsWith(subject)) "$subject\n$text" else text)
}
