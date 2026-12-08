package com.karelisio.mijote.domain

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Port of v1 (tag v1.2.0) `tests/features/releases.test.ts`. */
class ReleasesTest {
    @Test
    fun `parses and compares semantic versions`() {
        assertEquals(listOf(1, 2, 3), parseVersion("v1.2.3"))
        assertEquals(listOf(1, 0, 0), parseVersion("1.0.0-beta"))
        assertNull(parseVersion("latest"))
        assertTrue(compareVersions("1.0.1", "1.0.0") > 0)
        assertTrue(compareVersions("v1.10.0", "1.9.9") > 0)
        assertEquals(0, compareVersions("1.0.0", "v1.0.0"))
        assertTrue(compareVersions("0.9.0", "1.0.0") < 0)
        assertEquals(0, compareVersions("nope", "1.0.0"))
        // v2: a release candidate is older than its release (v1 compared them as equal).
        assertTrue(compareVersions("2.0.0-rc.1", "2.0.0") < 0)
        assertTrue(compareVersions("v2.0.0", "2.0.0-rc.9") > 0)
        assertTrue(compareVersions("2.0.0-rc.10", "2.0.0-rc.9") > 0)
        assertTrue(compareVersions("2.0.0-rc.1", "1.9.9") > 0)
    }

    private val apk = """{"name":"mijote-v1.1.0.apk","browser_download_url":"https://github.com/x.apk","size":5000000,"digest":"sha256:${"AB".repeat(32)}"}"""
    private val aab = """{"name":"mijote-v1.1.0.aab","browser_download_url":"https://github.com/x.aab","size":10}"""

    private fun payload(
        assets: String = "[$aab,$apk]",
        tag: String = "\"v1.1.0\"",
        draft: Boolean = false,
        prerelease: Boolean = false,
    ) = Json.parseToJsonElement(
        """{"tag_name":$tag,"html_url":"https://github.com/Karelisio/Mijote/releases/tag/v1.1.0",""" +
            """"body":"## Mijote v1.1.0\n\n- feat: in-app updates (abc1234)\n- fix: something (def5678)\n\n**APK** : …",""" +
            """"draft":$draft,"prerelease":$prerelease,"assets":$assets}""",
    )

    @Test
    fun `picks the APK asset and cleans the notes`() {
        assertEquals(
            ReleaseInfo(
                version = "1.1.0",
                tag = "v1.1.0",
                notes = "- feat: in-app updates\n- fix: something",
                apkUrl = "https://github.com/x.apk",
                apkSize = 5_000_000,
                apkSha256 = "ab".repeat(32),
                htmlUrl = "https://github.com/Karelisio/Mijote/releases/tag/v1.1.0",
            ),
            parseRelease(payload()),
        )
    }

    @Test
    fun `ignores drafts, prereleases, missing APKs and bad tags`() {
        assertNull(parseRelease(payload(prerelease = true)))
        assertNull(parseRelease(payload(draft = true)))
        assertNull(parseRelease(payload(assets = "[$aab]")))
        assertNull(parseRelease(payload(tag = "\"nightly\"")))
        assertNull(parseRelease(payload(assets = """[{"name":"a.apk","browser_download_url":"http://insecure/a.apk"}]""")))
        assertNull(parseRelease(payload(assets = """[{"name":"a.apk","browser_download_url":"https://github.com.evil.io/a.apk"}]""")))
        assertNull(parseRelease(payload(assets = """[{"name":"a.apk","browser_download_url":"https://evil.io/github.com/a.apk"}]""")))
        assertNull(parseRelease(JsonNull))
    }

    @Test
    fun `reads the SHA-256 digest GitHub publishes for assets`() {
        assertEquals("0f".repeat(32), parseSha256Digest("sha256:${"0f".repeat(32)}"))
        assertNull(parseSha256Digest("sha512:abc"))
        assertNull(parseSha256Digest("sha256:not-hex"))
        assertNull(parseSha256Digest(null))
        val noDigest = apk.replace(""""digest":"sha256:${"AB".repeat(32)}"""", """"digest":null""")
        assertNull(parseRelease(payload(assets = "[$aab,$noDigest]"))?.apkSha256)
    }

    @Test
    fun `keeps at most 12 changelog lines`() {
        val body = (0 until 20).joinToString("\n") { "- change $it" }
        assertEquals(12, cleanNotes(body).split('\n').size)
    }
}
