package com.karelisio.mijote.domain

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.longOrNull
import java.net.URL

/* GitHub-release based updates, as v1 (tag v1.2.0) `src/features/update/releases.ts`. */

const val RELEASES_API = "https://api.github.com/repos/Karelisio/Mijote/releases/latest"

/** Settings → About → Source code. */
const val SOURCE_URL = "https://github.com/Karelisio/Mijote"

data class ReleaseInfo(
    val version: String,
    val tag: String,
    val notes: String,
    val apkUrl: String,
    val apkSize: Long,
    /** Hex SHA-256 of the APK from the asset's "digest" ("sha256:…"), when GitHub provides it. */
    val apkSha256: String?,
    val htmlUrl: String,
)

private val VERSION_RE = jsRegex("""^v?(\d+)\.(\d+)\.(\d+)""")
private val PRERELEASE_RE = jsRegex("""^v?\d+\.\d+\.\d+-([0-9A-Za-z.-]+)""")

/** "v1.2.3" / "1.2.3-beta" → [1, 2, 3]; null when not a version. */
fun parseVersion(v: String): List<Int>? =
    VERSION_RE.find(v.jsTrim())?.groupValues?.drop(1)?.map(::jsInt)

/** Semver order of prerelease identifiers ("rc.2" > "rc.1"; numbers before words). */
private fun comparePrerelease(a: String, b: String): Int {
    val pa = a.split('.')
    val pb = b.split('.')
    for (i in 0 until minOf(pa.size, pb.size)) {
        val na = pa[i].toIntOrNull()
        val nb = pb[i].toIntOrNull()
        val c = when {
            na != null && nb != null -> na.compareTo(nb)
            na != null -> -1
            nb != null -> 1
            else -> pa[i].compareTo(pb[i])
        }
        if (c != 0) return c
    }
    return pa.size.compareTo(pb.size)
}

/**
 * > 0 when a is newer than b; unparseable versions compare as equal. Unlike v1, a prerelease is
 * older than its release (2.0.0-rc.1 < 2.0.0), as in semver.
 */
fun compareVersions(a: String, b: String): Int {
    val pa = parseVersion(a) ?: return 0
    val pb = parseVersion(b) ?: return 0
    for (i in 0..2) if (pa[i] != pb[i]) return pa[i] - pb[i]
    val ra = PRERELEASE_RE.find(a.jsTrim())?.groupValues?.get(1)
    val rb = PRERELEASE_RE.find(b.jsTrim())?.groupValues?.get(1)
    return when {
        ra == null && rb == null -> 0
        ra == null -> 1
        rb == null -> -1
        else -> comparePrerelease(ra, rb)
    }
}

private val SHA256_RE = jsRegex("""^sha256:([0-9a-f]{64})$""", ignoreCase = true)

/** "sha256:ABC…" → "abc…"; null for another algorithm or a malformed value. */
fun parseSha256Digest(digest: String?): String? =
    digest?.let { SHA256_RE.find(it.jsTrim()) }?.groupValues?.get(1)?.lowercase()

/** Release assets are downloaded from github.com only (the download side enforces it too). */
fun isGithubDownloadUrl(url: String): Boolean = runCatching {
    val u = URL(url)
    u.protocol == "https" && u.host.lowercase() == "github.com"
}.getOrDefault(false)

private val JsonElement?.bool: Boolean? get() = (this as? JsonPrimitive)?.takeIf { !it.isString }?.booleanOrNull

/** Extracts the APK release from a GitHub "latest release" API payload. */
fun parseRelease(json: JsonElement?): ReleaseInfo? {
    val r = json as? JsonObject ?: return null
    val tag = r["tag_name"].string
    if (r["draft"].bool == true || r["prerelease"].bool == true || tag == null) return null
    if (parseVersion(tag) == null) return null
    val apk = (r["assets"] as? JsonArray).orEmpty().filterIsInstance<JsonObject>().firstOrNull { a ->
        val name = a["name"].string
        val url = a["browser_download_url"].string
        name != null && name.lowercase().endsWith(".apk") && url != null && isGithubDownloadUrl(url)
    } ?: return null
    return ReleaseInfo(
        version = tag.removePrefix("v"),
        tag = tag,
        notes = r["body"].string?.let(::cleanNotes).orEmpty(),
        apkUrl = apk["browser_download_url"].string!!,
        apkSize = (apk["size"] as? JsonPrimitive)?.takeIf { !it.isString }?.let { it.longOrNull ?: it.content.toDoubleOrNull()?.toLong() } ?: 0,
        apkSha256 = parseSha256Digest(apk["digest"].string),
        htmlUrl = r["html_url"].string.orEmpty(),
    )
}

private val COMMIT_HASH_RE = jsRegex("""\s*\([0-9a-f]{7,}\)\s*$""")

/** Keeps the changelog readable in a dialog: bullet lines without commit hashes. */
fun cleanNotes(body: String): String =
    body.split('\n').filter { it.startsWith("- ") }.map { it.replaceFirst(COMMIT_HASH_RE, "") }.take(12).joinToString("\n")
