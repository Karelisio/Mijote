package com.karelisio.mijote.ui.recipes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedAssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karelisio.mijote.R
import com.karelisio.mijote.data.settings.RecipeView
import com.karelisio.mijote.domain.RecipeSort
import com.karelisio.mijote.ui.common.EmptyState
import com.karelisio.mijote.ui.common.LocalAppSnackbar
import com.karelisio.mijote.ui.common.MIcon
import com.karelisio.mijote.ui.common.countText
import com.karelisio.mijote.ui.common.undoDelete

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RecipesScreen(
    vm: RecipesViewModel,
    onOpen: (String) -> Unit,
    onNew: () -> Unit,
    onImport: () -> Unit,
    onCookWith: () -> Unit,
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = LocalAppSnackbar.current
    val undo = undoDelete()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val gridState = rememberLazyGridState()
    val fabExpanded by remember { derivedStateOf { gridState.firstVisibleItemIndex == 0 } }
    var filtersOpen by rememberSaveable { mutableStateOf(false) }
    var collectionsOpen by rememberSaveable { mutableStateOf(false) }
    var addOpen by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(stringResource(R.string.recipes_title)) },
                actions = {
                    IconButton(
                        onClick = { vm.randomRecipeId()?.let(onOpen) },
                        enabled = state.all.isNotEmpty(),
                    ) { MIcon(R.drawable.ic_casino, stringResource(R.string.recipes_random)) }
                    SortButton(state.sort, vm::setSort)
                    val grid = state.view == RecipeView.Grid
                    IconButton(onClick = vm::toggleView) {
                        MIcon(
                            if (grid) R.drawable.ic_view_list else R.drawable.ic_grid_view,
                            stringResource(if (grid) R.string.recipes_view_list else R.string.recipes_view_grid),
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                text = { Text(stringResource(R.string.editor_new_title)) },
                icon = { MIcon(R.drawable.ic_add, null) },
                expanded = fabExpanded,
                onClick = { addOpen = true },
            )
        },
        snackbarHost = { SnackbarHost(snackbar.host) },
    ) { padding ->
        val grid = state.view == RecipeView.Grid
        LazyVerticalGrid(
            columns = if (grid) GridCells.Adaptive(164.dp) else GridCells.Adaptive(360.dp),
            state = gridState,
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding(),
                bottom = padding.calculateBottomPadding() + 96.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            header(state, vm, onFilters = { filtersOpen = true }, onCollections = { collectionsOpen = true }, onCookWith = onCookWith)
            when {
                !state.loaded -> Unit
                state.all.isEmpty() -> fullLine("empty") {
                    EmptyState(
                        icon = R.drawable.ic_restaurant_menu,
                        title = stringResource(R.string.recipes_empty_title),
                        body = stringResource(R.string.recipes_empty_body),
                        action = {
                            Button(onClick = { addOpen = true }) {
                                MIcon(R.drawable.ic_add, null, Modifier.size(18.dp))
                                Text(stringResource(R.string.editor_new_title), Modifier.padding(start = 8.dp))
                            }
                        },
                    )
                }
                state.results.isEmpty() -> fullLine("no-results") {
                    EmptyState(
                        icon = R.drawable.ic_search_off,
                        title = stringResource(R.string.recipes_no_results_title),
                        body = stringResource(R.string.recipes_no_results_body),
                    )
                }
                grid -> items(state.results, key = { it.id }) { r ->
                    RecipeCard(r, onClick = { onOpen(r.id) }, onFavorite = { vm.toggleFavorite(r) }, modifier = Modifier.animateItem())
                }
                else -> items(state.results, key = { it.id }) { r ->
                    SwipeToDelete(onDelete = { vm.delete(r.id, undo) }, modifier = Modifier.animateItem()) {
                        RecipeRow(r, onClick = { onOpen(r.id) }, onFavorite = { vm.toggleFavorite(r) })
                    }
                }
            }
        }
    }

    if (filtersOpen) FiltersSheet(state, onApply = vm::setFilters, onDismiss = { filtersOpen = false })
    if (collectionsOpen) {
        CollectionsSheet(
            collections = state.collections,
            onSelect = { vm.selectScope(it) },
            onCreate = vm::createCollection,
            onRename = vm::renameCollection,
            onDelete = vm::deleteCollection,
            onDismiss = { collectionsOpen = false },
        )
    }
    if (addOpen) AddRecipeSheet(onNew = onNew, onImport = onImport, onDismiss = { addOpen = false })
}

private fun LazyGridScope.fullLine(key: String, content: @Composable () -> Unit) =
    item(key = key, span = { GridItemSpan(maxLineSpan) }, contentType = key) { content() }

private fun LazyGridScope.header(
    state: RecipesUiState,
    vm: RecipesViewModel,
    onFilters: () -> Unit,
    onCollections: () -> Unit,
    onCookWith: () -> Unit,
) {
    fullLine("search") { SearchField(state.query, vm::setQuery) }
    fullLine("scopes") {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = state.filterCount > 0,
                    onClick = onFilters,
                    label = {
                        Text(
                            if (state.filterCount > 0) stringResource(R.string.recipes_filters_count, state.filterCount)
                            else stringResource(R.string.recipes_filters),
                        )
                    },
                    leadingIcon = { MIcon(R.drawable.ic_tune, null, Modifier.size(FilterChipDefaults.IconSize)) },
                )
            }
            item {
                FilterChip(
                    selected = state.scope == SCOPE_ALL,
                    onClick = { if (state.scope != SCOPE_ALL) vm.selectScope(SCOPE_ALL) },
                    label = { Text(stringResource(R.string.recipes_all)) },
                )
            }
            item {
                FilterChip(
                    selected = state.scope == SCOPE_FAVORITES,
                    onClick = { vm.selectScope(SCOPE_FAVORITES) },
                    label = { Text(stringResource(R.string.recipes_favorites)) },
                    leadingIcon = { MIcon(R.drawable.ic_favorite, null, Modifier.size(FilterChipDefaults.IconSize)) },
                )
            }
            items(state.collections, key = { it.id }) { c ->
                FilterChip(
                    selected = state.scope == c.id,
                    onClick = { vm.selectScope(c.id) },
                    label = { Text(c.name) },
                    leadingIcon = { MIcon(R.drawable.ic_bookmark, null, Modifier.size(FilterChipDefaults.IconSize)) },
                    modifier = Modifier.animateItem(),
                )
            }
            item {
                FilterChip(
                    selected = false,
                    onClick = onCollections,
                    label = { Text(stringResource(R.string.recipes_collections)) },
                    leadingIcon = { MIcon(R.drawable.ic_collections_bookmark, null, Modifier.size(FilterChipDefaults.IconSize)) },
                )
            }
        }
    }
    fullLine("cook-with") {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ElevatedAssistChip(
                onClick = onCookWith,
                label = { Text(stringResource(R.string.recipes_what_can_i_cook)) },
                leadingIcon = { MIcon(R.drawable.ic_kitchen, null, Modifier.size(FilterChipDefaults.IconSize)) },
            )
            if (state.all.isNotEmpty()) {
                Text(
                    countText(R.plurals.recipes_count, R.string.recipes_count_zero, state.results.size),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun SearchField(query: String, onChange: (String) -> Unit) {
    val focus = LocalFocusManager.current
    TextField(
        value = query,
        onValueChange = onChange,
        placeholder = { Text(stringResource(R.string.recipes_search_placeholder)) },
        leadingIcon = { MIcon(R.drawable.ic_search, null) },
        trailingIcon = if (query.isEmpty()) null else {
            { IconButton(onClick = { onChange("") }) { MIcon(R.drawable.ic_close, stringResource(R.string.common_close)) } }
        },
        singleLine = true,
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = MaterialTheme.colorScheme.surface.copy(alpha = 0f),
            unfocusedIndicatorColor = MaterialTheme.colorScheme.surface.copy(alpha = 0f),
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
    )
}

@Composable
private fun SortButton(sort: RecipeSort, onSort: (RecipeSort) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { open = true }) { MIcon(R.drawable.ic_sort, stringResource(R.string.recipes_sort)) }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            for (s in RecipeSort.entries) {
                DropdownMenuItem(
                    text = { Text(stringResource(sortLabel(s))) },
                    onClick = {
                        open = false
                        onSort(s)
                    },
                    trailingIcon = if (s == sort) {
                        { MIcon(R.drawable.ic_check, null) }
                    } else {
                        null
                    },
                )
            }
        }
    }
}

private fun sortLabel(s: RecipeSort) = when (s) {
    RecipeSort.RECENT -> R.string.recipes_sort_recent
    RecipeSort.TITLE -> R.string.recipes_sort_title
    RecipeSort.RATING -> R.string.recipes_sort_rating
    RecipeSort.TIME -> R.string.recipes_sort_time
}

/** List view: swipe left to delete (with Undo), as the v1 list. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeToDelete(onDelete: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val dismiss = rememberSwipeToDismissBoxState()
    LaunchedEffect(dismiss.currentValue) {
        if (dismiss.currentValue == SwipeToDismissBoxValue.EndToStart) onDelete()
    }
    SwipeToDismissBox(
        state = dismiss,
        enableDismissFromStartToEnd = false,
        modifier = modifier,
        backgroundContent = {
            Box(
                Modifier.fillMaxSize().background(MaterialTheme.colorScheme.errorContainer, MaterialTheme.shapes.extraLarge).padding(horizontal = 24.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                MIcon(R.drawable.ic_delete, stringResource(R.string.common_delete), tint = MaterialTheme.colorScheme.onErrorContainer)
            }
        },
    ) { content() }
}
