package com.karelisio.mijote.data

import com.karelisio.mijote.domain.ImportException
import com.karelisio.mijote.domain.PageFetcher
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okio.Buffer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.concurrent.TimeUnit

/** Port of v1 (tag v1.2.0) `tests/import/fetchPage.test.ts` "fetchText on the device", over a local HTTP server. */
class OkHttpPageFetcherTest {
    private val server = MockWebServer()
    private val fetcher = OkHttpPageFetcher()
    private val recipe = """{"@type":"Recipe","name":"Soupe","recipeIngredient":["2 carottes"],"recipeInstructions":"Cuire."}"""

    @Before
    fun start() = server.start()

    @After
    fun stop() = server.close()

    private fun failure(fetcher: OkHttpPageFetcher, path: String): String =
        assertThrows(ImportException::class.java) { runBlocking { fetcher.fetchText(server.url(path).toString()) } }.code

    @Test
    fun `passes time limits and the v1 headers to the request`() = runBlocking {
        assertEquals(15_000, fetcher.client.connectTimeoutMillis)
        assertEquals(20_000, fetcher.client.readTimeoutMillis)
        server.enqueue(MockResponse.Builder().body("<html></html>").build())
        assertEquals("<html></html>", fetcher.fetchText(server.url("/").toString()))
        val request = server.takeRequest()
        assertEquals(PageFetcher.USER_AGENT, request.headers["User-Agent"])
        assertEquals("fr-FR,fr;q=0.9,en;q=0.8", request.headers["Accept-Language"])
    }

    @Test
    fun `keeps a JSON reply as JSON text`() = runBlocking {
        server.enqueue(MockResponse.Builder().addHeader("Content-Type", "application/json").body(recipe).build())
        val text = fetcher.fetchText(server.url("/r/1").toString())
        assertEquals(Json.parseToJsonElement(recipe), Json.parseToJsonElement(text))
    }

    @Test
    fun `reports a timeout and an abort`() {
        val slow = OkHttpPageFetcher(fetcher.client.newBuilder().readTimeout(200, TimeUnit.MILLISECONDS).build())
        server.enqueue(MockResponse.Builder().body("late").headersDelay(2, TimeUnit.SECONDS).build())
        assertEquals("timeout", failure(slow, "/slow"))

        server.enqueue(MockResponse.Builder().body("late").headersDelay(5, TimeUnit.SECONDS).build())
        runBlocking {
            val request = async { fetcher.fetchText(server.url("/slow").toString()) }
            delay(100)
            request.cancel()
            // Cancelled at once, not when the server answers.
            val result = withTimeout(1_000) { runCatching { request.await() } }
            assertTrue(result.exceptionOrNull() is CancellationException)
        }
    }

    @Test
    fun `reports an http error status`() {
        server.enqueue(MockResponse.Builder().code(404).build())
        assertEquals("http_404", failure(fetcher, "/gone"))
    }

    @Test
    fun `refuses a page over the size limit`() {
        server.enqueue(MockResponse.Builder().body(Buffer().write(ByteArray(OkHttpPageFetcher.MAX_PAGE_BYTES.toInt() + 1))).build())
        assertEquals("too_large", failure(fetcher, "/huge"))
    }

    @Test
    fun `decodes the charset the server declares`() = runBlocking {
        server.enqueue(
            MockResponse.Builder()
                .addHeader("Content-Type", "text/html; charset=ISO-8859-1")
                .body(Buffer().write("<p>Crème brûlée</p>".toByteArray(Charsets.ISO_8859_1)))
                .build(),
        )
        assertEquals("<p>Crème brûlée</p>", fetcher.fetchText(server.url("/").toString()))
    }
}
