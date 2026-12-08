package com.karelisio.mijote.ui.importer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import com.karelisio.mijote.data.ImageStore
import com.karelisio.mijote.data.OkHttpPageFetcher
import com.karelisio.mijote.domain.PendingImport
import com.karelisio.mijote.platform.TextRecognizer
import com.karelisio.mijote.ui.recipes.RecipeEditorViewModel
import com.karelisio.mijote.ui.recipes.ViewModelTest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.tls.HandshakeCertificates
import okhttp3.tls.HeldCertificate
import okio.Buffer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** A recipe page served over https → import → review (photo downloaded and stored) → saved recipe. */
@RunWith(RobolectricTestRunner::class)
class ImportEndToEndTest : ViewModelTest() {
    private val server = MockWebServer()
    private val images by lazy { ImageStore(context) }
    private lateinit var fetcher: OkHttpPageFetcher
    private val pending = PendingImport()
    private val photo by lazy { context.assets.open("samples/crepes.jpg").use { it.readBytes() } }

    @Before
    fun startServer() {
        val certificate = HeldCertificate.Builder().addSubjectAlternativeName("localhost").build()
        server.useHttps(HandshakeCertificates.Builder().heldCertificate(certificate).build().sslSocketFactory())
        server.start()
        val trust = HandshakeCertificates.Builder().addTrustedCertificate(certificate.certificate).build()
        fetcher = OkHttpPageFetcher(OkHttpPageFetcher.newClient().newBuilder().sslSocketFactory(trust.sslSocketFactory(), trust.trustManager).build())
    }

    @After
    fun stopServer() = server.close()

    private fun url(path: String) = server.url(path).newBuilder().host("localhost").build().toString()

    /** generic-blog.html, its og:image pointing at the local server. */
    private fun servePage() {
        val html = javaClass.classLoader!!.getResource("fixtures/generic-blog.html")!!.readText()
            .replace("https://blog.example.com/images/cheesecake.jpg", url("/images/cheesecake.jpg"))
        server.enqueue(MockResponse.Builder().addHeader("Content-Type", "text/html; charset=utf-8").body(html).build())
        server.enqueue(MockResponse.Builder().addHeader("Content-Type", "image/jpeg").body(Buffer().write(photo)).build())
    }

    private fun importDraft() = runBlocking {
        val importer = ImportViewModel(fetcher, TextRecognizer { "" }, pending)
        importer.analyzeUrl(url("/recettes/cheesecake-citron"))
        withTimeout(10_000) { importer.review.first() }
        pending.draft!!
    }

    private fun review(store: ViewModelStore): RecipeEditorViewModel {
        val draft = importDraft()
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                RecipeEditorViewModel(repo, images, null, "fr", draft) { images.download(it, fetcher) } as T
        }
        return ViewModelProvider(store, factory)[RecipeEditorViewModel::class.java]
    }

    @Test
    fun aServedPageIsSavedWithItsPhotoStoredLocally() {
        servePage()
        val vm = review(ViewModelStore())
        val state = vm.state.await { it.loaded }
        assertTrue(state.review)
        assertEquals("Cheesecake au citron", state.edit.title)
        assertEquals(url("/recettes/cheesecake-citron"), state.edit.sourceUrl)
        assertEquals("dessert", state.edit.category)
        val photoPath = requireNotNull(state.edit.photo)
        assertTrue(images.file(photoPath).length() > 0)
        assertFalse(state.photoFailed)

        val id = awaitCallback<String> { done -> vm.save(onSaved = done) }
        val saved = runBlocking { repo.get(id) }!!
        assertEquals("Cheesecake au citron", saved.title)
        assertEquals(photoPath, saved.photo)
        assertEquals(url("/recettes/cheesecake-citron"), saved.sourceUrl)
        assertEquals(listOf("Pâte", "Garniture"), saved.sections.map { it.name })
        assertEquals(4, saved.steps.size)
        assertEquals("/recettes/cheesecake-citron", server.takeRequest().url.encodedPath)
        assertEquals("/images/cheesecake.jpg", server.takeRequest().url.encodedPath)
    }

    @Test
    fun cancellingTheReviewDeletesTheDownloadedPhoto() {
        servePage()
        val store = ViewModelStore()
        val photoPath = review(store).state.await { it.loaded }.edit.photo!!
        assertTrue(images.file(photoPath).exists())
        store.clear()
        assertFalse(images.file(photoPath).exists())
        assertEquals(0, runBlocking { database.dao().recipeCount() })
    }

    @Test
    fun aPhotoThatCannotBeDownloadedIsReported() {
        val html = """<script type="application/ld+json">{"@type":"Recipe","name":"Soupe","image":"${url("/gone.jpg")}",
            "recipeIngredient":["2 carottes"],"recipeInstructions":"Cuire."}</script>"""
        server.enqueue(MockResponse.Builder().body(html).build())
        server.enqueue(MockResponse.Builder().code(404).build())
        val state = review(ViewModelStore()).state.await { it.loaded }
        assertNull(state.edit.photo)
        assertTrue(state.photoFailed)
        assertEquals("Soupe", state.edit.title)
    }
}
