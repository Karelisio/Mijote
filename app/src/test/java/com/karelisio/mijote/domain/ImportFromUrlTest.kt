package com.karelisio.mijote.domain

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.IOException

/**
 * Port of the pure part of v1 (tag v1.2.0) `tests/import/fetchPage.test.ts` ("importFromUrl on the device").
 * The three "fetchText on the device" cases (time limits, JSON reply, timeout/abort) test the
 * HTTP client: they move to the OkHttp fetcher (milestone 5).
 */
class ImportFromUrlTest {
    private val recipe = """{"@type":"Recipe","name":"Soupe","recipeIngredient":["2 carottes"],"recipeInstructions":"Cuire."}"""
    private val page = "<script type=\"application/ld+json\">$recipe</script>"

    /** Records the requested URLs and answers with `reply`. */
    private class FakeFetcher(val reply: (String) -> String) : PageFetcher {
        val calls = mutableListOf<String>()
        override suspend fun fetchText(url: String): String {
            calls += url
            return reply(url)
        }
    }

    private fun failure(fetcher: PageFetcher, url: String): String =
        assertThrows(ImportException::class.java) { runBlocking { importFromUrl(url, fetcher) } }.code

    @Test
    fun `tries https first for an http link`() = runBlocking {
        val fetcher = FakeFetcher { page }
        val r = importFromUrl("http://blog.example.com/soupe", fetcher)
        assertEquals("https://blog.example.com/soupe", fetcher.calls[0])
        assertEquals("https://blog.example.com/soupe", r.sourceUrl)
    }

    @Test
    fun `explains that a clear-text-only site cannot be loaded`() {
        val fetcher = FakeFetcher { throw IOException("SSLHandshakeException") }
        assertEquals("insecure_http", failure(fetcher, "http://old.example.com/soupe"))
        assertEquals(1, fetcher.calls.size)
    }

    @Test
    fun `reports an http error of the https site as is`() {
        assertEquals("http_404", failure(FakeFetcher { throw ImportException("http_404") }, "http://blog.example.com/gone"))
    }

    @Test
    fun `reads a recipe from a JSON reply`() = runBlocking {
        val r = importFromUrl("https://api.example.com/r/1", FakeFetcher { recipe })
        assertEquals("Soupe", r.title)
        assertEquals(listOf("Cuire."), r.steps)
    }

    @Test
    fun `keeps "-script-" inside JSON from breaking out of the script block`() {
        val html = asHtml("""{"name":"a</script><img src=x>"}""")
        assertEquals(1, Regex("</script>").findAll(html).count())
    }

    // v2 additions: the pure parts that replace what Capacitor/WebView did in v1.

    @Test
    fun `decodes a page with its declared charset`() {
        val latin1 = "<html><head><meta charset=\"iso-8859-1\"></head><body>Crème brûlée</body></html>".toByteArray(Charsets.ISO_8859_1)
        assertEquals(true, "Crème brûlée" in decodeHtml(latin1, "text/html"))
        assertEquals(true, "Crème brûlée" in decodeHtml("Crème brûlée".toByteArray(Charsets.ISO_8859_1), "text/html; charset=ISO-8859-1"))
        assertEquals("Crème", decodeHtml(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()) + "Crème".toByteArray(), "text/html; charset=latin1"))
        assertEquals("Crème", decodeHtml("Crème".toByteArray(), null))
    }

    @Test
    fun `fetches a shared link and parses any other shared text`() {
        assertEquals(SharedImport.Link("https://www.marmiton.org/r.aspx"), classifyShare("Regarde https://www.marmiton.org/r.aspx !", ""))
        assertEquals(SharedImport.Text("Crêpes\n250 g de farine"), classifyShare("250 g de farine", "Crêpes"))
        assertEquals(SharedImport.Text("Crêpes\n250 g"), classifyShare("Crêpes\n250 g", "Crêpes"))
        assertEquals("https://example.com/a", normalizeUrl("via https://example.com/a)."))
    }
}
