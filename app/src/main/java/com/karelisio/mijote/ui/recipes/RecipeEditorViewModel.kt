package com.karelisio.mijote.ui.recipes

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karelisio.mijote.data.ImageStore
import com.karelisio.mijote.data.RecipeRepository
import com.karelisio.mijote.domain.EditSection
import com.karelisio.mijote.domain.EditState
import com.karelisio.mijote.domain.ImportedRecipe
import com.karelisio.mijote.domain.Recipe
import com.karelisio.mijote.domain.Step
import com.karelisio.mijote.domain.emptyState
import com.karelisio.mijote.domain.ingredientFromText
import com.karelisio.mijote.domain.newId
import com.karelisio.mijote.domain.recipeFromState
import com.karelisio.mijote.domain.stateFromImported
import com.karelisio.mijote.domain.stateFromRecipe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

data class RecipeEditorUiState(
    val loaded: Boolean = false,
    /** Editing a recipe that does not exist (deleted, stale link): never an empty "new" editor. */
    val notFound: Boolean = false,
    val isNew: Boolean = true,
    val edit: EditState = EditState(),
    val dirty: Boolean = false,
    val titleError: Boolean = false,
    val saving: Boolean = false,
    /** Id of the ingredient or step just added, to focus it. */
    val focusId: String? = null,
    /** Reviewing an imported recipe before its first save. */
    val review: Boolean = false,
    /** The photo of the imported page could not be downloaded (shown once). */
    val photoFailed: Boolean = false,
)

/**
 * Recipe editor (v1 `RecipeEditor` + `RecipeForm`): [id] null creates a recipe, pre-filled from
 * [imported] on the import review screen, whose photo [downloadPhoto] stores locally (v1
 * `ImportReviewPage`); that photo is deleted again when the recipe is not saved with it.
 */
class RecipeEditorViewModel(
    private val repo: RecipeRepository,
    private val images: ImageStore,
    private val id: String?,
    private val lang: String,
    private val imported: ImportedRecipe? = null,
    private val downloadPhoto: suspend (url: String) -> String? = { null },
) : ViewModel() {
    private var base: Recipe? = null
    private var baseline: EditState? = null
    private var downloaded: String? = null
    private val _state = MutableStateFlow(RecipeEditorUiState(isNew = id == null, review = imported != null))
    val state: StateFlow<RecipeEditorUiState> = _state.asStateFlow()

    /** Tags already used, most frequent first, for the suggestions. */
    val knownTags: StateFlow<List<String>> = repo.summaries
        .map { all -> all.flatMap { it.tags }.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.map { it.key } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            val initial = when {
                imported != null -> stateFromImported(imported).copy(photo = imported.imageUrl?.let { importPhoto(it) })
                id == null -> emptyState()
                else -> repo.get(id)?.also { base = it }?.let { stateFromRecipe(it, lang) }
            }
            if (initial == null) {
                _state.update { it.copy(loaded = true, notFound = true) }
            } else {
                baseline = initial
                _state.update { it.copy(loaded = true, edit = initial) }
            }
        }
    }

    fun update(transform: (EditState) -> EditState) {
        _state.update {
            val edit = transform(it.edit)
            it.copy(edit = edit, dirty = edit != baseline)
        }
    }

    private fun updateSection(sectionId: String, transform: (EditSection) -> EditSection) =
        update { s -> s.copy(sections = s.sections.map { if (it.id == sectionId) transform(it) else it }) }

    // --- ingredients

    fun setIngredientText(sectionId: String, itemId: String, text: String) =
        updateSection(sectionId) { sec -> sec.copy(items = sec.items.map { if (it.id == itemId) ingredientFromText(text, itemId) else it }) }

    /** A new empty line after [afterId] (end of the section when null), focused. */
    fun addIngredient(sectionId: String, afterId: String? = null) {
        val item = ingredientFromText("")
        updateSection(sectionId) { sec ->
            val at = afterId?.let { a -> sec.items.indexOfFirst { it.id == a } + 1 }?.takeIf { it > 0 } ?: sec.items.size
            sec.copy(items = sec.items.toMutableList().apply { add(at, item) })
        }
        _state.update { it.copy(focusId = item.id) }
    }

    fun removeIngredient(sectionId: String, itemId: String) =
        updateSection(sectionId) { sec -> sec.copy(items = sec.items.filter { it.id != itemId }) }

    fun moveIngredient(sectionId: String, itemId: String, delta: Int) =
        updateSection(sectionId) { sec -> sec.copy(items = sec.items.moved(sec.items.indexOfFirst { it.id == itemId }, delta)) }

    /** "Paste a list": one ingredient per line, replacing the empty lines (v1). */
    fun pasteIngredients(sectionId: String, text: String) {
        val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.isEmpty()) return
        updateSection(sectionId) { sec -> sec.copy(items = sec.items.filter { it.text.isNotBlank() } + lines.map { ingredientFromText(it) }) }
    }

    fun addSection() = update { s -> s.copy(sections = s.sections + EditSection(newId(), "", listOf(ingredientFromText("")))) }

    fun renameSection(sectionId: String, name: String) = updateSection(sectionId) { it.copy(name = name) }

    fun removeSection(sectionId: String) = update { s -> s.copy(sections = s.sections.filter { it.id != sectionId }) }

    // --- steps

    fun setStepText(stepId: String, text: String) =
        update { s -> s.copy(steps = s.steps.map { if (it.id == stepId) it.copy(text = text) else it }) }

    fun addStep() {
        val step = Step(newId(), "")
        update { s -> s.copy(steps = s.steps + step) }
        _state.update { it.copy(focusId = step.id) }
    }

    fun removeStep(stepId: String) = update { s -> s.copy(steps = s.steps.filter { it.id != stepId }) }

    fun moveStep(stepId: String, delta: Int) = update { s -> s.copy(steps = s.steps.moved(s.steps.indexOfFirst { it.id == stepId }, delta)) }

    // --- photo

    private suspend fun importPhoto(url: String): String? = try {
        downloadPhoto(url).also { downloaded = it }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w("Mijote", "imported photo not downloaded", e)
        _state.update { it.copy(photoFailed = true) }
        null
    }

    fun photoFailedShown() = _state.update { it.copy(photoFailed = false) }

    /** Review left without saving the downloaded photo: it goes (v1 left it to the orphan sweep). */
    override fun onCleared() {
        downloaded?.takeIf { it != base?.photo }?.let { images.file(it).delete() }
    }

    /** Compresses and stores the picked / taken picture; [onError] when it cannot be read. */
    fun setPhoto(uri: Uri, onError: () -> Unit) {
        viewModelScope.launch {
            try {
                val path = images.importImage(uri)
                update { it.copy(photo = path) }
            } catch (e: Exception) {
                Log.e("Mijote", "photo not imported", e)
                onError()
            }
        }
    }

    // --- save

    /** Saves, unless the title is empty (then the error shows); [onSaved] gets the recipe id. */
    fun save(onSaved: (String) -> Unit, onError: () -> Unit = {}) {
        val current = _state.value
        if (current.saving || !current.loaded || current.notFound) return
        if (current.edit.title.isBlank()) {
            _state.update { it.copy(titleError = true) }
            return
        }
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            try {
                val recipe = recipeFromState(current.edit, base)
                repo.save(recipe, previousPhoto = base?.photo)
                base = recipe
                baseline = current.edit
                _state.update { it.copy(saving = false, dirty = it.edit != current.edit) }
                onSaved(recipe.id)
            } catch (e: Exception) {
                Log.e("Mijote", "recipe not saved", e)
                _state.update { it.copy(saving = false) }
                onError()
            }
        }
    }

    fun focusConsumed() = _state.update { it.copy(focusId = null) }
}

/** The list with element [index] moved by [delta], unchanged when out of bounds. */
private fun <T> List<T>.moved(index: Int, delta: Int): List<T> {
    val to = index + delta
    if (index !in indices || to !in indices) return this
    return toMutableList().apply { add(to, removeAt(index)) }
}
