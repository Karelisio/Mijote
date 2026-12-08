package com.karelisio.mijote.data.update

import com.karelisio.mijote.data.DataTest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import okio.Buffer
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.security.MessageDigest

/** Installs into a list instead of PackageInstaller. */
private class FakeInstaller(@Volatile var allowed: Boolean = true) : ApkInstall {
    val installed = mutableListOf<ByteArray>()

    override fun canInstall() = allowed

    override fun install(apk: File) {
        synchronized(installed) { installed += apk.readBytes() }
    }
}

/**
 * UpdateManager against a local server standing in for GitHub (every request is sent there, so the
 * real host checks on github.com URLs still apply), a fake installer and an injected clock.
 */
@RunWith(RobolectricTestRunner::class)
class UpdateManagerTest : DataTest() {
    private val server = MockWebServer()
    private val apkBytes = ByteArray(300_000) { (it % 251).toByte() }
    private val sha = MessageDigest.getInstance("SHA-256").digest(apkBytes).joinToString("") { "%02x".format(it) }
    private val fixture = UpdateManagerTest::class.java.getResource("/fixtures/github/release-latest.json")!!.readText()
    private val installer = FakeInstaller()
    private val managerScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var now = 1_765_000_000_000L
    private val apk = File(context.cacheDir, "updates/mijote-update.apk")
    private lateinit var manager: UpdateManager

    @Before
    fun start() {
        server.start()
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            val url = chain.request().url
            chain.proceed(chain.request().newBuilder().url(server.url(url.encodedPath + (url.encodedQuery?.let { "?$it" } ?: ""))).build())
        }.build()
        manager = UpdateManager(settings, UpdateClient(client), installer, apk, "1.2.0", managerScope) { now }
    }

    @After
    fun stop() {
        managerScope.cancel()
        server.close()
    }

    private fun release(digest: String = "sha256:$sha", tag: String = "v2.0.0") = MockResponse.Builder()
        .addHeader("Content-Type", "application/json")
        .body(fixture.replace("sha256:6E3B8F0A1C2D4E5F60718293A4B5C6D7E8F90123456789ABCDEF0123456789AB", digest).replace("v2.0.0", tag))
        .build()

    private fun enqueueApk() {
        server.enqueue(MockResponse.Builder().code(302).addHeader("Location", "https://release-assets.githubusercontent.com/github-production-release-asset/1?sig=abc").build())
        server.enqueue(MockResponse.Builder().body(Buffer().write(apkBytes)).build())
    }

    private fun await(predicate: (UpdateState) -> Boolean): UpdateState = runBlocking { withTimeout(10_000) { manager.state.first(predicate) } }

    private fun until(condition: () -> Boolean) = runBlocking { withTimeout(10_000) { while (!condition()) delay(20) } }

    @Test
    fun checksDownloadsThroughTheRedirectVerifiesAndInstalls() = runBlocking {
        server.enqueue(release())
        manager.checkNow()
        val available = await { it.status == UpdateStatus.Available }
        assertTrue(available.prompt)
        assertEquals("2.0.0", available.latest!!.version)
        assertEquals(now, settings.updateCheck.first().lastCheck)

        enqueueApk()
        manager.install()
        until { synchronized(installer.installed) { installer.installed.isNotEmpty() } && !apk.exists() }
        assertArrayEquals(apkBytes, installer.installed.single())
        assertEquals(UpdateStatus.Installing, manager.state.value.status)
        assertEquals(1f, manager.state.value.progress)

        assertEquals("/repos/Karelisio/Mijote/releases/latest", server.takeRequest().url.encodedPath)
        assertEquals("/Karelisio/Mijote/releases/download/v2.0.0/mijote-v2.0.0.apk", server.takeRequest().url.encodedPath)
        assertEquals("/github-production-release-asset/1", server.takeRequest().url.encodedPath)

        // The system installer cancelled: "Update" is offered again; a success closes the sheet.
        manager.installFinished(false)
        assertEquals(UpdateStatus.Available, manager.state.value.status)
        manager.installFinished(true)
        assertFalse(manager.state.value.prompt)
    }

    @Test
    fun anAlteredDownloadIsNeverInstalled() {
        server.enqueue(release(digest = "sha256:" + "0".repeat(64)))
        manager.checkNow()
        await { it.status == UpdateStatus.Available }
        enqueueApk()
        manager.install()
        await { it.status == UpdateStatus.Error }
        assertTrue(manager.state.value.prompt)
        assertTrue(installer.installed.isEmpty())
        assertFalse(apk.exists())
    }

    @Test
    fun laterIsRememberedAtLaunchButNotOnDemand() = runBlocking {
        server.enqueue(release())
        manager.check(silent = true)
        assertTrue(manager.state.value.prompt)
        manager.later()
        assertFalse(manager.state.value.prompt)
        until { runBlocking { settings.updateCheck.first().dismissedTag } == "v2.0.0" }

        server.enqueue(release())
        manager.check(silent = true)
        assertEquals(UpdateStatus.Available, manager.state.value.status)
        assertFalse(manager.state.value.prompt)
        // Settings shows "Version 2.0.0 available": a tap opens the sheet.
        manager.show()
        assertTrue(manager.state.value.prompt)
        manager.later()

        server.enqueue(release())
        manager.check(silent = false)
        assertTrue(manager.state.value.prompt)

        // A newer release than the dismissed one is shown again at launch.
        server.enqueue(release(tag = "v2.0.1"))
        manager.check(silent = true)
        assertTrue(manager.state.value.prompt)
        assertEquals("v2.0.1", manager.state.value.latest!!.tag)
    }

    @Test
    fun launchChecksAreSixHoursApartAndSilent() = runBlocking {
        settings.setLastUpdateCheck(now - 3_600_000)
        manager.checkOnLaunch()
        delay(300)
        assertEquals(0, server.requestCount)
        assertEquals(UpdateStatus.Idle, manager.state.value.status)

        now += 5 * 3_600_000
        server.enqueue(MockResponse.Builder().code(500).build())
        manager.checkOnLaunch()
        until { server.requestCount == 1 }
        // A failed launch check shows nothing.
        await { it.status == UpdateStatus.Idle }

        server.enqueue(MockResponse.Builder().code(500).build())
        manager.checkNow()
        await { it.status == UpdateStatus.Error }

        server.enqueue(release(tag = "v1.2.0"))
        manager.checkNow()
        val upToDate = await { it.status == UpdateStatus.UpToDate }
        assertNull(upToDate.latest)
        assertEquals(now, settings.updateCheck.first().lastCheck)
    }

    @Test
    fun missingInstallPermissionOpensSettingsThenResumes() {
        installer.allowed = false
        server.enqueue(release())
        manager.checkNow()
        await { it.status == UpdateStatus.Available }
        manager.install()
        val waiting = manager.state.value
        assertTrue(waiting.needsPermission && waiting.prompt)
        assertEquals(UpdateStatus.Available, waiting.status)
        // Back without allowing it: still waiting, nothing downloaded.
        manager.onResume()
        assertEquals(1, server.requestCount)
        assertTrue(manager.state.value.needsPermission)

        installer.allowed = true
        enqueueApk()
        manager.onResume()
        until { synchronized(installer.installed) { installer.installed.isNotEmpty() } }
        assertArrayEquals(apkBytes, installer.installed.single())
        assertFalse(manager.state.value.needsPermission)
    }
}
