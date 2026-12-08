package com.karelisio.mijote.ui.recipes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.karelisio.mijote.R
import com.karelisio.mijote.domain.CATEGORIES
import com.karelisio.mijote.domain.Collection
import com.karelisio.mijote.domain.EMPTY_FILTERS
import com.karelisio.mijote.domain.RecipeFilters
import com.karelisio.mijote.ui.common.ConfirmDialog
import com.karelisio.mijote.ui.common.MIcon
import com.karelisio.mijote.ui.common.RatingStars
import com.karelisio.mijote.ui.common.SheetItem
import com.karelisio.mijote.ui.common.TextPromptDialog
import com.karelisio.mijote.ui.common.categoryLabel
import com.karelisio.mijote.ui.common.countText
import kotlinx.coroutines.launch

private val TIMES = listOf(15, 30, 45, 60, 90)

/** Filters draft with a live result count, applied on "Show N recipes" (v1 `FiltersSheet`). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FiltersSheet(state: RecipesUiState, onApply: (RecipeFilters) -> Unit, onDismiss: () -> Unit) {
    var draft by remember { mutableStateOf(state.filters) }
    fun <T> List<T>.toggle(v: T) = if (v in this) this - v else this + v
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
            Text(stringResource(R.string.recipes_filters), style = MaterialTheme.typography.headlineSmall)
            Block(stringResource(R.string.recipes_categories)) {
                for (c in CATEGORIES) {
                    FilterChip(
                        selected = c in draft.categories,
                        onClick = { draft = draft.copy(categories = draft.categories.toggle(c)) },
                        label = { Text(stringResource(categoryLabel(c))) },
                    )
                }
            }
            Block(stringResource(R.string.recipes_max_time)) {
                FilterChip(
                    selected = draft.maxMinutes == null,
                    onClick = { draft = draft.copy(maxMinutes = null) },
                    label = { Text(stringResource(R.string.recipes_any_time)) },
                )
                for (m in TIMES) {
                    FilterChip(
                        selected = draft.maxMinutes == m,
                        onClick = { draft = draft.copy(maxMinutes = m) },
                        label = { Text(stringResource(R.string.recipes_max_minutes, m)) },
                    )
                }
            }
            if (state.tags.isNotEmpty()) {
                Block(stringResource(R.string.recipes_tags)) {
                    for (tag in state.tags) {
                        FilterChip(
                            selected = tag in draft.tags,
                            onClick = { draft = draft.copy(tags = draft.tags.toggle(tag)) },
                            label = { Text(stringResource(R.string.common_tag, tag)) },
                        )
                    }
                }
            }
            SectionTitle(stringResource(R.string.recipes_min_rating))
            RatingStars(draft.minRating, { draft = draft.copy(minRating = it) })
            Row(
                Modifier.fillMaxWidth().padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.recipes_favorites_only), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Switch(checked = draft.favoritesOnly, onCheckedChange = { draft = draft.copy(favoritesOnly = it) })
            }
            Row(
                Modifier.fillMaxWidth().padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            ) {
                TextButton(onClick = { draft = EMPTY_FILTERS }) { Text(stringResource(R.string.common_reset)) }
                Button(onClick = {
                    onApply(draft)
                    onDismiss()
                }) {
                    Text(countText(R.plurals.recipes_show_results, R.string.recipes_show_results_zero, state.preview(draft)))
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 20.dp, bottom = 8.dp),
    )
}

@Composable
private fun Block(title: String, chips: @Composable () -> Unit) {
    SectionTitle(title)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { chips() }
}

/** Collections: open one, create, rename, delete (v1 `CollectionsSheet`). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionsSheet(
    collections: List<Collection>,
    onSelect: (String) -> Unit,
    onCreate: (String) -> Unit,
    onRename: (String, String) -> Unit,
    onDelete: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var creating by remember { mutableStateOf(false) }
    var renaming by remember { mutableStateOf<Collection?>(null) }
    var deleting by remember { mutableStateOf<Collection?>(null) }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.verticalScroll(rememberScrollState()).navigationBarsPadding()) {
            Text(
                stringResource(R.string.recipes_collections),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            )
            if (collections.isEmpty()) {
                Text(
                    stringResource(R.string.collections_empty),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                )
            }
            for (c in collections) {
                SheetItem(
                    icon = R.drawable.ic_bookmark,
                    headline = c.name,
                    supporting = countText(R.plurals.recipes_count, R.string.recipes_count_zero, c.recipeCount),
                    trailing = {
                        CollectionMenu(onRename = { renaming = c }, onDelete = { deleting = c })
                    },
                    onClick = {
                        onSelect(c.id)
                        onDismiss()
                    },
                )
            }
            FilledTonalButton(onClick = { creating = true }, modifier = Modifier.padding(24.dp)) {
                MIcon(R.drawable.ic_add, null, Modifier.size(18.dp))
                Text(stringResource(R.string.recipes_new_collection), Modifier.padding(start = 8.dp))
            }
        }
    }
    if (creating) {
        TextPromptDialog(
            title = stringResource(R.string.recipes_new_collection),
            label = stringResource(R.string.collections_name),
            confirmLabel = stringResource(R.string.common_create),
            onSubmit = onCreate,
            onDismiss = { creating = false },
        )
    }
    renaming?.let { c ->
        TextPromptDialog(
            title = stringResource(R.string.collections_rename_title),
            label = stringResource(R.string.collections_name),
            confirmLabel = stringResource(R.string.common_save),
            initial = c.name,
            onSubmit = { onRename(c.id, it) },
            onDismiss = { renaming = null },
        )
    }
    deleting?.let { c ->
        ConfirmDialog(
            title = stringResource(R.string.collections_delete_confirm_title),
            body = stringResource(R.string.collections_delete_confirm_body),
            confirmLabel = stringResource(R.string.common_delete),
            onConfirm = { onDelete(c.id) },
            onDismiss = { deleting = null },
            danger = true,
        )
    }
}

@Composable
private fun CollectionMenu(onRename: () -> Unit, onDelete: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { open = true }) { MIcon(R.drawable.ic_more_vert, stringResource(R.string.common_more)) }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.common_rename)) },
                leadingIcon = { MIcon(R.drawable.ic_edit, null) },
                onClick = {
                    open = false
                    onRename()
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.common_delete), color = MaterialTheme.colorScheme.error) },
                leadingIcon = { MIcon(R.drawable.ic_delete, null, tint = MaterialTheme.colorScheme.error) },
                onClick = {
                    open = false
                    onDelete()
                },
            )
        }
    }
}

/** The collections a recipe belongs to, toggled at once (v1 `RecipeCollectionsSheet`). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeCollectionsSheet(
    collections: List<Collection>,
    selected: List<String>,
    onToggle: (String) -> Unit,
    onCreate: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var creating by remember { mutableStateOf(false) }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.verticalScroll(rememberScrollState()).navigationBarsPadding()) {
            Text(
                stringResource(R.string.collections_choose),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            )
            if (collections.isEmpty()) {
                Text(
                    stringResource(R.string.collections_empty),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                )
            }
            for (c in collections) {
                SheetItem(
                    icon = R.drawable.ic_bookmark,
                    headline = c.name,
                    trailing = { Checkbox(checked = c.id in selected, onCheckedChange = null) },
                    onClick = { onToggle(c.id) },
                )
            }
            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)) {
                TextButton(onClick = { creating = true }) { Text(stringResource(R.string.recipes_new_collection)) }
                Button(onClick = onDismiss) { Text(stringResource(R.string.common_done)) }
            }
        }
    }
    if (creating) {
        TextPromptDialog(
            title = stringResource(R.string.recipes_new_collection),
            label = stringResource(R.string.collections_name),
            confirmLabel = stringResource(R.string.common_create),
            onSubmit = onCreate,
            onDismiss = { creating = false },
        )
    }
}

/** FAB menu: write a recipe, or import one (milestone 5). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRecipeSheet(onNew: () -> Unit, onImport: () -> Unit, onDismiss: () -> Unit) {
    val scope = rememberCoroutineScope()
    val sheet = rememberBottomSheetState(SheetValue.Hidden)
    fun pick(action: () -> Unit) {
        scope.launch { sheet.hide() }.invokeOnCompletion {
            onDismiss()
            action()
        }
    }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheet) {
        Column(Modifier.navigationBarsPadding().padding(bottom = 16.dp)) {
            Text(
                stringResource(R.string.editor_new_title),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            )
            SheetItem(
                icon = R.drawable.ic_edit,
                headline = stringResource(R.string.recipes_new_manual),
                onClick = { pick(onNew) },
            )
            SheetItem(
                icon = R.drawable.ic_link,
                headline = stringResource(R.string.recipes_new_import),
                onClick = { pick(onImport) },
            )
        }
    }
}
