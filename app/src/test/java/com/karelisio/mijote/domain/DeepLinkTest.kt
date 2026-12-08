package com.karelisio.mijote.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

/** Port of v1 (tag v1.2.0) `tests/app/deepLink.test.ts` (`takeLaunchPath` → [LaunchLink], one per process). */
class DeepLinkTest {
    @Test
    fun `handles a shortcut launch URL only once`() {
        val launch = LaunchLink()
        val calls = AtomicInteger()
        val getLaunchUrl = { calls.incrementAndGet(); "mijote://shopping" }
        assertEquals("/shopping", launch.take(getLaunchUrl))
        // The launch intent keeps coming back: later navigations must not go back to it.
        assertNull(launch.take(getLaunchUrl))
        assertNull(launch.take(getLaunchUrl))
        assertEquals(1, calls.get())
    }

    @Test
    fun `navigates once when taken twice concurrently`() {
        val launch = LaunchLink()
        val pool = Executors.newFixedThreadPool(2)
        val results = pool.invokeAll(List(2) { Callable { launch.take { "mijote://recipes/new" } } }).map { it.get() }
        pool.shutdown()
        assertEquals(listOf("/recipes/new"), results.filterNotNull())
        assertEquals(1, results.count { it == null })
    }

    @Test
    fun `returns null for a plain launch`() {
        val launch = LaunchLink()
        val calls = AtomicInteger()
        val getLaunchUrl = { calls.incrementAndGet(); null }
        assertNull(launch.take(getLaunchUrl))
        assertNull(launch.take(getLaunchUrl))
        assertEquals(1, calls.get())
    }

    // v2 addition: deepLinkToPath had no v1 test.

    @Test
    fun `maps shortcuts and links to in-app paths`() {
        assertEquals("/recipes/new", deepLinkToPath("mijote://recipes/new/"))
        assertEquals("/recipes", deepLinkToPath("mijote://"))
        assertEquals("/recipes", deepLinkToPath("mijote://unknown"))
        assertEquals("/import?url=x", deepLinkToPath("https://mijote.app/import?url=x"))
        assertNull(deepLinkToPath("mago://import"))
    }
}
