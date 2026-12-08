package com.karelisio.mijote.ui.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karelisio.mijote.data.DeletedRecipe
import com.karelisio.mijote.data.RecipeRepository
import com.karelisio.mijote.data.settings.RecipeView
import com.karelisio.mijote.data.settings.SettingsRepository
import com.karelisio.mijote.domain.Collection
import com.karelisio.mijote.domain.EMPTY_FILTERS
import com.karelisio.mijote.domain.RecipeFilters
import com.karelisio.mijote.domain.RecipeSort
import com.karelisio.mijote.domain.RecipeSummary
import com.karelisio.mijote.domain.activeFilterCount
import com.karelisio.mijote.domain.filterRecipes
import com.karelisio.mijote.domain.pickRandom
import com.karelisio.mijote.domain.sortRecipes
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** The scope "all", "favorites" or a collection id (v1 `Scope`). */
const val SCOPE_ALL = "all"
const val SCOPE_FAVORITES = "favorites"

data class RecipesUiState(
    val loaded: Boolean = false,
    /** Every recipe (filter preview, tags, "random" when nothing matches). */
    val all: List<RecipeSummary> = emptyList(),
    val results: List<RecipeSummary> = emptyList(),
    val collections: List<Collection> = emptyList(),
    val membership: Map<String, Set<String>> = emptyMap(),
    /** Tags by number of recipes, then name (filters sheet). */
    val tags: List<String> = emptyList(),
    val query: String = "",
    val filters: RecipeFilters = EMPTY_FILTERS,
    val scope: String = SCOPE_ALL,
    val sort: RecipeSort = RecipeSort.RECENT,
    val view: RecipeView = RecipeView.Grid,
) {
    val filterCount get() = activeFilterCount(filters)
    val narrowed get() = query.isNotBlank() || filterCount > 0 || scope != SCOPE_ALL

    /** Number of recipes [draft] would show in the current scope (filters sheet button). */
    fun preview(draft: RecipeFilters) = filterRecipes(all, draft, scope, membership, null).size
}

private data class Inputs(val query: String, val filters: RecipeFilters, val scope: String, val sort: RecipeSort, val view: RecipeView)

@OptIn(ExperimentalCoroutinesApi::class)
class RecipesViewModel(private val repo: RecipeRepository, private val settings: SettingsRepository) : ViewModel() {
    private val query = MutableStateFlow("")
    private val filters = MutableStateFlow(EMPTY_FILTERS)
    private val scope = MutableStateFlow(SCOPE_ALL)
    private val sort = MutableStateFlow(RecipeSort.RECENT)

    private val summaries = repo.summaries.shareIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), replay = 1)

    /** Full-text matches, as typed (short pause between keys); searched again when recipes change. */
    private val searchIds = combine(query.map { it.trim() }.distinctUntilChanged(), summaries) { q, _ -> q }
        .mapLatest { q ->
            if (q.isEmpty()) {
                null
            } else {
                delay(SEARCH_DELAY_MS)
                repo.search(q)
            }
        }

    private val inputs = combine(query, filters, scope, sort, settings.settings.map { it.recipeView }, ::Inputs)

    val state: StateFlow<RecipesUiState> = combine(summaries, repo.collections, repo.membership, searchIds, inputs) { all, collections, membership, ids, i ->
        // A deleted collection must not leave the list filtered on nothing.
        val scope = if (i.scope == SCOPE_ALL || i.scope == SCOPE_FAVORITES || collections.any { it.id == i.scope }) i.scope else SCOPE_ALL
        RecipesUiState(
            loaded = true,
            all = all,
            results = sortRecipes(filterRecipes(all, i.filters, scope, membership, ids), i.sort),
            collections = collections,
            membership = membership,
            tags = all.flatMap { it.tags }.groupingBy { it }.eachCount().entries
                .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
                .map { it.key },
            query = i.query,
            filters = i.filters,
            scope = scope,
            sort = i.sort,
            view = i.view,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecipesUiState())

    fun setQuery(q: String) {
        query.value = q
    }

    fun setFilters(f: RecipeFilters) {
        filters.value = f
    }

    /** Selecting the active scope again goes back to "all", as the v1 chips. */
    fun selectScope(s: String) {
        scope.value = if (scope.value == s) SCOPE_ALL else s
    }

    fun setSort(s: RecipeSort) {
        sort.value = s
    }

    fun toggleView() {
        viewModelScope.launch {
            settings.update { it.copy(recipeView = if (it.recipeView == RecipeView.Grid) RecipeView.List else RecipeView.Grid) }
        }
    }

    fun toggleFavorite(r: RecipeSummary) {
        viewModelScope.launch { repo.setFavorite(r.id, !r.favorite) }
    }

    fun delete(id: String, onDeleted: (DeletedRecipe) -> Unit) {
        viewModelScope.launch { repo.delete(id)?.let(onDeleted) }
    }

    /** A random recipe among the results, or among all recipes when nothing matches. */
    fun randomRecipeId(): String? {
        val s = state.value
        return pickRandom(s.results.ifEmpty { s.all })?.id
    }

    fun createCollection(name: String) {
        viewModelScope.launch { repo.createCollection(name) }
    }

    fun renameCollection(id: String, name: String) {
        viewModelScope.launch { repo.renameCollection(id, name) }
    }

    fun deleteCollection(id: String) {
        if (scope.value == id) scope.value = SCOPE_ALL
        viewModelScope.launch { repo.deleteCollection(id) }
    }

    private companion object {
        const val SEARCH_DELAY_MS = 120L
    }
}
