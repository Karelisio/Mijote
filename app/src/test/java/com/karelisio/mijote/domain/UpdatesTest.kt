package com.karelisio.mijote.domain

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** In-app update policy: 6-hour launch cadence, the decision to prompt, download hosts, a real payload. */
class UpdatesTest {
    private val hour = 3_600_000L
    private val now = 1_765_000_000_000L

    private fun release(tag: String) = ReleaseInfo(tag.removePrefix("v"), tag, "- x", "https://github.com/a/b/releases/download/$tag/m.apk", 1, null, "")

    @Test
    fun `checks at launch at most every 6 hours`() {
        assertEquals(6 * hour, AUTO_CHECK_INTERVAL_MS)
        assertTrue(isAutoCheckDue(0, now))
        assertFalse(isAutoCheckDue(now - hour, now))
        assertFalse(isAutoCheckDue(now - 6 * hour + 1, now))
        assertTrue(isAutoCheckDue(now - 6 * hour, now))
        assertTrue(isAutoCheckDue(now - 30 * hour, now))
        // Clock set back by hand: checked again rather than waiting days.
        assertTrue(isAutoCheckDue(now + hour, now))
    }

    @Test
    fun `prompts for a newer release unless Later was chosen for it`() {
        assertEquals(UpdateDecision.UpToDate, decideUpdate(null, "1.2.0", null, silent = true))
        assertEquals(UpdateDecision.UpToDate, decideUpdate(release("v1.2.0"), "1.2.0", null, silent = false))
        assertEquals(UpdateDecision.UpToDate, decideUpdate(release("v1.1.9"), "1.2.0", null, silent = false))
        // A release candidate installed: its final release is an update.
        assertEquals(UpdateDecision.Available(release("v2.0.0"), true), decideUpdate(release("v2.0.0"), "2.0.0-rc.3", null, silent = true))
        assertEquals(UpdateDecision.Available(release("v2.0.0"), true), decideUpdate(release("v2.0.0"), "1.2.0", null, silent = true))
        assertEquals(UpdateDecision.Available(release("v2.0.0"), false), decideUpdate(release("v2.0.0"), "1.2.0", "v2.0.0", silent = true))
        // "Later" is per release, and "Check now" always shows the sheet.
        assertEquals(UpdateDecision.Available(release("v2.0.1"), true), decideUpdate(release("v2.0.1"), "1.2.0", "v2.0.0", silent = true))
        assertEquals(UpdateDecision.Available(release("v2.0.0"), true), decideUpdate(release("v2.0.0"), "1.2.0", "v2.0.0", silent = false))
    }

    @Test
    fun `downloads from github then its asset hosts only, over https`() {
        val apk = "https://github.com/Karelisio/Mijote/releases/download/v2.0.0/mijote-v2.0.0.apk"
        assertTrue(isAllowedDownloadHost(apk, first = true))
        assertTrue(isAllowedDownloadHost("https://release-assets.githubusercontent.com/github-production-release-asset/1?sig=x", first = false))
        assertTrue(isAllowedDownloadHost("https://objects.githubusercontent.com/github-production-release-asset-2e65be/1", first = false))
        assertFalse(isAllowedDownloadHost("https://release-assets.githubusercontent.com/x", first = true))
        assertFalse(isAllowedDownloadHost("http://release-assets.githubusercontent.com/x", first = false))
        assertFalse(isAllowedDownloadHost("http://github.com/x.apk", first = true))
        assertFalse(isAllowedDownloadHost("https://github.com.evil.example/x.apk", first = true))
        assertFalse(isAllowedDownloadHost("https://evil.example/x.apk", first = false))
        assertFalse(isAllowedDownloadHost("not a url", first = false))
    }

    @Test
    fun `reads a real GitHub latest release payload`() {
        val text = UpdatesTest::class.java.getResource("/fixtures/github/release-latest.json")!!.readText()
        val release = parseRelease(Json.parseToJsonElement(text))!!
        assertEquals("2.0.0", release.version)
        assertEquals("v2.0.0", release.tag)
        // The APK asset, not the first one (checksums.txt).
        assertEquals("https://github.com/Karelisio/Mijote/releases/download/v2.0.0/mijote-v2.0.0.apk", release.apkUrl)
        assertEquals(36_289_412L, release.apkSize)
        assertEquals("6e3b8f0a1c2d4e5f60718293a4b5c6d7e8f90123456789abcdef0123456789ab", release.apkSha256)
        assertEquals("https://github.com/Karelisio/Mijote/releases/tag/v2.0.0", release.htmlUrl)
        // Bullet lines only (CRLF body), commit hashes removed.
        assertEquals(
            listOf(
                "- feat(intro): animated onboarding and permission pages",
                "- feat(settings): **language**, theme and `seed color`",
                "- fix(timers): exact alarms after a reboot",
                "- see [the guide](https://github.com/Karelisio/Mijote#readme)\r",
            ),
            release.notes.split('\n'),
        )
        assertEquals(UpdateDecision.Available(release, true), decideUpdate(release, "2.0.0-rc.2", "v1.2.0", silent = true))
        assertNull(parseRelease(Json.parseToJsonElement(text.replace("\"prerelease\": false", "\"prerelease\": true"))))
    }
}
