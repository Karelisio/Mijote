package com.karelisio.mijote.ui.importer

import android.net.Uri
import android.util.Log
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karelisio.mijote.domain.ImportException
import com.karelisio.mijote.domain.ImportedRecipe
import com.karelisio.mijote.domain.Incoming
import com.karelisio.mijote.domain.PageFetcher
import com.karelisio.mijote.domain.PendingImport
import com.karelisio.mijote.domain.SharedImport
import com.karelisio.mijote.domain.asHtml
import com.karelisio.mijote.domain.classifyShare
import com.karelisio.mijote.domain.importFromUrl
import com.karelisio.mijote.domain.normalizeUrl
import com.karelisio.mijote.domain.parseRecipeHtml
import com.karelisio.mijote.domain.parseRecipeText
import com.karelisio.mijote.platform.TextRecognizer
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

enum class ImportMode { Browse, Url, Text, Photo }

/** What the import screen explains (v1 messages; [NoText]: nothing readable on a photo). */
enum class ImportError { Empty, NoRecipe, Insecure, Timeout, Network, NoText }

data class ImportUiState(
    val mode: ImportMode = ImportMode.Browse,
    val url: String = "",
    val text: String = "",
    val loading: Boolean = false,
    val error: ImportError? = null,
)

/** v1 `ImportPage`: a link, a text, a photo, a page of the in-app browser or a share → review. */
class ImportViewModel(
    private val fetcher: PageFetcher,
    private val recognizer: TextRecognizer,
    private val pending: PendingImport,
) : ViewModel() {
    private val _state = MutableStateFlow(ImportUiState())
    val state: StateFlow<ImportUiState> = _state.asStateFlow()

    private val _review = Channel<Unit>(Channel.CONFLATED)

    /** Emits when a recipe waits in [PendingImport.draft] for the review screen. */
    val review: Flow<Unit> = _review.receiveAsFlow()

    /** The analysis in progress: a new one cancels it, leaving the screen too. */
    private var job: Job? = null

    init {
        // Content shared from another app, now or while the screen is open.
        viewModelScope.launch {
            pending.incoming.collect { item ->
                when (item) {
                    is Incoming.SharedText -> if (pending.take(item)) share(item.text, item.subject)
                    is Incoming.SharedImage -> if (pending.take(item)) analyzeImage(item.uri.toUri())
                    else -> Unit
                }
            }
        }
    }

    fun setMode(mode: ImportMode) = _state.update { it.copy(mode = mode, error = null) }

    fun setUrl(url: String) = _state.update { it.copy(url = url) }

    fun setText(text: String) = _state.update { it.copy(text = text) }

    fun analyzeUrl(raw: String = state.value.url) {
        val target = normalizeUrl(raw) ?: return fail(ImportError.Empty)
        launch { importFromUrl(target, fetcher) }
    }

    fun analyzeText(raw: String = state.value.text) {
        if (raw.isBlank()) return fail(ImportError.Empty)
        val r = parseRecipeText(raw)
        if (r.title.isEmpty() && r.steps.isEmpty() && r.sections.none { it.lines.isNotEmpty() }) return fail(ImportError.NoRecipe)
        done(r)
    }

    /** Photo → text recognition → the text tab, analysed as pasted text. */
    fun analyzeImage(uri: Uri) {
        job?.cancel()
        _state.update { it.copy(mode = ImportMode.Photo, loading = true, error = null) }
        job = viewModelScope.launch {
            val text = try {
                recognizer.recognize(uri)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "text recognition failed", e)
                ""
            }
            _state.update { it.copy(loading = false) }
            if (text.isBlank()) return@launch fail(ImportError.NoText)
            _state.update { it.copy(mode = ImportMode.Text, text = text) }
            analyzeText(text)
        }
    }

    /** "Import this recipe" in the browser: the rendered page, else the server version of its URL. */
    fun importPage(url: String, html: String?) {
        val recipe = html?.let { parseRecipeHtml(asHtml(it), url) }
        if (recipe != null) return done(recipe)
        _state.update { it.copy(mode = ImportMode.Url, url = url) }
        analyzeUrl(url)
    }

    /** Shared content: a link is fetched, anything else is parsed as text (v1). */
    fun share(text: String, subject: String) {
        when (val s = classifyShare(text, subject)) {
            is SharedImport.Link -> {
                _state.update { it.copy(mode = ImportMode.Url, url = s.url, error = null) }
                analyzeUrl(s.url)
            }
            is SharedImport.Text -> {
                _state.update { it.copy(mode = ImportMode.Text, text = s.text, error = null) }
                analyzeText(s.text)
            }
        }
    }

    private fun launch(block: suspend () -> ImportedRecipe) {
        job?.cancel()
        _state.update { it.copy(loading = true, error = null) }
        job = viewModelScope.launch {
            try {
                done(block())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (e !is ImportException) Log.w(TAG, "import failed", e)
                fail(
                    when ((e as? ImportException)?.code) {
                        "no_recipe" -> ImportError.NoRecipe
                        "insecure_http" -> ImportError.Insecure
                        "timeout" -> ImportError.Timeout
                        else -> ImportError.Network
                    },
                )
            }
        }
    }

    private fun done(recipe: ImportedRecipe) {
        pending.draft = recipe
        _state.update { it.copy(loading = false, error = null) }
        _review.trySend(Unit)
    }

    private fun fail(error: ImportError) = _state.update { it.copy(loading = false, error = error) }

    private companion object {
        const val TAG = "Mijote"
    }
}
