package com.karelisio.mijote.ui.importer

import android.net.Uri
import com.karelisio.mijote.domain.ImportException
import com.karelisio.mijote.domain.ImportedRecipe
import com.karelisio.mijote.domain.Incoming
import com.karelisio.mijote.domain.PageFetcher
import com.karelisio.mijote.domain.PendingImport
import com.karelisio.mijote.platform.TextRecognizer
import com.karelisio.mijote.ui.recipes.ViewModelTest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
class ImportViewModelTest : ViewModelTest() {
    private val page = """<script type="application/ld+json">
        {"@type":"Recipe","name":"Soupe","recipeIngredient":["2 carottes"],"recipeInstructions":"Cuire."}</script>"""
    private val recipeText = "Crêpes\nIngrédients\n250 g de farine\n3 œufs\nPréparation\nMélanger.\nCuire."
    private val pending = PendingImport()
    private val fetched = mutableListOf<String>()

    private fun importer(recognizer: TextRecognizer = TextRecognizer { "" }, fetch: (String) -> String = { page }) =
        track(
            ImportViewModel(
                fetcher = PageFetcher { url ->
                    fetched += url
                    fetch(url)
                },
                recognizer = recognizer,
                pending = pending,
            ),
        )

    /** Waits for the recipe handed to the review screen. */
    private fun ImportViewModel.reviewed(): ImportedRecipe = runBlocking {
        withTimeout(10_000) { review.first() }
        pending.draft!!
    }

    private fun ImportViewModel.error(): ImportError = state.await { !it.loading && it.error != null }.error!!

    @Test
    fun aLinkBecomesARecipe() {
        val vm = importer()
        vm.analyzeUrl("Regarde https://blog.example.com/soupe, trop bon !")
        val r = vm.reviewed()
        assertEquals("Soupe", r.title)
        assertEquals("https://blog.example.com/soupe", r.sourceUrl)
        assertEquals(listOf("https://blog.example.com/soupe"), fetched)
    }

    @Test
    fun networkFailuresAreExplained() {
        assertEquals(ImportError.Network, importer { throw IOException("offline") }.apply { analyzeUrl("https://a.example.com/") }.error())
        assertEquals(ImportError.Timeout, importer { throw ImportException("timeout") }.apply { analyzeUrl("https://a.example.com/") }.error())
        assertEquals(ImportError.Network, importer { throw ImportException("http_500") }.apply { analyzeUrl("https://a.example.com/") }.error())
        assertEquals(ImportError.Insecure, importer { throw IOException("cleartext") }.apply { analyzeUrl("http://old.example.com/") }.error())
        assertEquals(ImportError.NoRecipe, importer { "<p>Rien</p>" }.apply { analyzeUrl("https://a.example.com/") }.error())
        assertEquals(ImportError.Empty, importer().apply { analyzeUrl("pas de lien") }.error())
        assertNull(pending.draft)
    }

    @Test
    fun pastedTextBecomesARecipe() {
        val vm = importer()
        vm.analyzeText("   ")
        assertEquals(ImportError.Empty, vm.error())
        vm.setText(recipeText)
        vm.analyzeText()
        val r = vm.reviewed()
        assertEquals("Crêpes", r.title)
        assertEquals(listOf("250 g de farine", "3 œufs"), r.sections.single().lines)
        assertEquals(listOf("Mélanger.", "Cuire."), r.steps)
    }

    @Test
    fun aPhotoIsReadThenParsedAsText() {
        val uris = mutableListOf<Uri>()
        val vm = importer(recognizer = { uri -> uris += uri; recipeText })
        vm.analyzeImage(Uri.parse("content://media/42"))
        assertEquals("Crêpes", vm.reviewed().title)
        assertEquals(listOf(Uri.parse("content://media/42")), uris)
        assertEquals(ImportMode.Text, vm.state.value.mode)
        assertEquals(recipeText, vm.state.value.text)
    }

    @Test
    fun aPhotoWithoutTextIsExplained() {
        assertEquals(ImportError.NoText, importer(recognizer = { "  " }).apply { analyzeImage(Uri.parse("content://media/1")) }.error())
        assertEquals(ImportError.NoText, importer(recognizer = { throw IOException("unreadable") }).apply { analyzeImage(Uri.parse("content://media/2")) }.error())
    }

    @Test
    fun aSharedLinkWaitingForTheScreenIsImported() {
        pending.offer(Incoming.SharedText("Regarde https://blog.example.com/soupe", "Soupe"))
        val vm = importer()
        assertEquals("Soupe", vm.reviewed().title)
        assertEquals(ImportMode.Url, vm.state.value.mode)
        assertNull(pending.incoming.value)
    }

    @Test
    fun aSharedTextIsParsedWithItsSubjectAsTitle() {
        val vm = importer()
        pending.offer(Incoming.SharedText("Ingrédients\n2 œufs\nPréparation\nBattre.", "Omelette"))
        assertEquals("Omelette", vm.reviewed().title)
        assertEquals(emptyList<String>(), fetched)
    }

    @Test
    fun theBrowserPageIsParsedWithoutDownloadingItAgain() {
        val vm = importer()
        vm.importPage("https://www.marmiton.org/soupe.aspx", page)
        assertEquals("https://www.marmiton.org/soupe.aspx", vm.reviewed().sourceUrl)
        assertEquals(emptyList<String>(), fetched)

        // Nothing usable in the rendered page: the server version of the URL is fetched.
        val again = importer()
        again.importPage("https://www.marmiton.org/soupe.aspx", "<p>chargement…</p>")
        assertEquals("Soupe", again.reviewed().title)
        assertEquals(listOf("https://www.marmiton.org/soupe.aspx"), fetched)
    }
}
