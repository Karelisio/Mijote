package com.karelisio.mijote.ui.shopping

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Badge
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karelisio.mijote.R
import com.karelisio.mijote.domain.AISLES
import com.karelisio.mijote.domain.AISLE_EMOJI
import com.karelisio.mijote.domain.ShoppingItem
import com.karelisio.mijote.domain.draftsToText
import com.karelisio.mijote.domain.formatAmount
import com.karelisio.mijote.platform.shareText
import com.karelisio.mijote.ui.common.ConfirmDialog
import com.karelisio.mijote.ui.common.EmptyState
import com.karelisio.mijote.ui.common.LocalAppSnackbar
import com.karelisio.mijote.ui.common.MIcon
import com.karelisio.mijote.ui.common.listPadding
import com.karelisio.mijote.ui.common.StrikeText
import com.karelisio.mijote.ui.common.SwipeToDelete
import com.karelisio.mijote.ui.common.AnimatedCount
import com.karelisio.mijote.ui.common.rememberPop
import com.karelisio.mijote.ui.common.scaledBy
import com.karelisio.mijote.ui.common.countText
import com.karelisio.mijote.ui.common.currentLang
import com.karelisio.mijote.ui.common.rememberHaptics
import com.karelisio.mijote.ui.common.rememberSendToMago

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ShoppingScreen(vm: ShoppingViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = LocalAppSnackbar.current
    val resources = LocalResources.current
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val sendToMago = rememberSendToMago()
    val lang = currentLang()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var editing by remember { mutableStateOf<ShoppingItem?>(null) }
    var confirmClear by rememberSaveable { mutableStateOf(false) }
    val title = stringResource(R.string.shopping_title)
    val undo = stringResource(R.string.common_undo)
    val checkedTitle = stringResource(R.string.shopping_checked)

    val removed: (List<ShoppingItem>) -> Unit = { items ->
        val message = if (items.size == 1) resources.getString(R.string.shopping_removed)
        else resources.getQuantityString(R.plurals.shopping_cleared, items.size, items.size)
        snackbar.showAction(message, undo, onAction = { vm.restore(items) })
    }
    val cleared: (List<ShoppingItem>) -> Unit = { items ->
        haptics.confirm()
        snackbar.showAction(resources.getQuantityString(R.plurals.shopping_cleared, items.size, items.size), undo, onAction = { vm.restore(items) })
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(title) },
                actions = {
                    if (state.items.isNotEmpty()) {
                        OverflowMenu(
                            canClearChecked = state.checked.isNotEmpty(),
                            onShare = { shareText(context, title, draftsToText(state.openDrafts, title, lang, resources.getString(R.string.share_footer))) },
                            onClearChecked = { vm.clearChecked(cleared) },
                            onClearAll = { confirmClear = true },
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        snackbarHost = { SnackbarHost(snackbar.host) },
    ) { padding ->
        LazyColumn(
            contentPadding = listPadding(padding, bottom = 32.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(key = "add") {
                AddField(onAdd = { text -> vm.add(text).also { if (it) haptics.confirm() } })
            }
            if (state.items.isNotEmpty()) {
                item(key = "summary") {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AnimatedCount(state.remaining, Modifier.weight(1f)) { n ->
                            Text(
                                countText(R.plurals.shopping_remaining, R.string.shopping_remaining_zero, n),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        FilledTonalButton(onClick = { sendToMago(state.openDrafts, title) }, enabled = state.remaining > 0) {
                            MIcon(R.drawable.ic_send, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.shopping_send_to_mago))
                        }
                    }
                }
            }
            if (state.loaded && state.items.isEmpty()) {
                item(key = "empty") {
                    EmptyState(
                        icon = null,
                        title = stringResource(R.string.shopping_empty_title),
                        body = stringResource(R.string.shopping_empty_body),
                    )
                }
            }
            state.groups.forEach { g ->
                section("aisle-${g.aisle}", resources.getString(R.string.shopping_aisle_title, AISLE_EMOJI.getValue(g.aisle), resources.getString(aisleLabel(g.aisle))), g.items.size)
                items(g.items, key = { it.id }) { item ->
                    ItemRow(
                        item,
                        lang,
                        onToggle = { haptics.toggle(!item.checked); vm.toggle(item) },
                        onEdit = { editing = item },
                        onDelete = { vm.remove(listOf(item), removed) },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
            if (state.checked.isNotEmpty()) {
                section("checked", checkedTitle, state.checked.size) {
                    TextButton(onClick = { vm.clearChecked(cleared) }) { Text(stringResource(R.string.common_delete)) }
                }
                items(state.checked, key = { it.id }) { item ->
                    ItemRow(
                        item,
                        lang,
                        onToggle = { haptics.toggle(!item.checked); vm.toggle(item) },
                        onEdit = { editing = item },
                        onDelete = { vm.remove(listOf(item), removed) },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }

    editing?.let { item ->
        EditItemSheet(
            item,
            lang,
            onSave = { name, amount, note, aisle -> vm.edit(item, name, amount, note, aisle) },
            onDismiss = { editing = null },
        )
    }
    if (confirmClear) {
        ConfirmDialog(
            title = stringResource(R.string.shopping_clear_all_confirm),
            body = countText(R.plurals.shopping_remaining, R.string.shopping_remaining_zero, state.remaining),
            confirmLabel = stringResource(R.string.shopping_clear_all),
            icon = R.drawable.ic_delete,
            danger = true,
            onConfirm = { vm.clearAll(cleared) },
            onDismiss = { confirmClear = false },
        )
    }
}

private fun LazyListScope.section(key: String, title: String, count: Int, trailing: (@Composable () -> Unit)? = null) {
    item(key = key) {
        Row(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 16.dp, bottom = 4.dp).animateItem(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Badge(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer) {
                AnimatedCount(count) { Text(it.toString()) }
            }
            Spacer(Modifier.weight(1f))
            trailing?.invoke()
        }
    }
}

@Composable
private fun AddField(onAdd: (String) -> Boolean) {
    var text by rememberSaveable { mutableStateOf("") }
    val submit = { if (onAdd(text)) text = "" }
    TextField(
        value = text,
        onValueChange = { text = it },
        placeholder = { Text(stringResource(R.string.shopping_add_placeholder)) },
        leadingIcon = { MIcon(R.drawable.ic_add, null) },
        trailingIcon = if (text.isBlank()) null else {
            { IconButton(onClick = submit) { MIcon(R.drawable.ic_check, stringResource(R.string.common_add)) } }
        },
        singleLine = true,
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { submit() }),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
    )
}

@Composable
private fun ItemRow(
    item: ShoppingItem,
    lang: String,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val amount = formatAmount(item.quantity, null, item.unit, lang)
    val details = listOfNotNull(
        item.note.ifEmpty { null },
        item.recipeTitles.takeIf { it.isNotEmpty() }?.let { stringResource(R.string.shopping_for_recipes, it.joinToString(", ")) },
    ).joinToString(" · ")
    SwipeToDelete(onDelete = onDelete, modifier = modifier.padding(horizontal = 12.dp, vertical = 2.dp), shape = MaterialTheme.shapes.large) {
        Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow) {
            Row(
                // Tapping the row is a shortcut; the checkbox and the edit button are the accessible controls.
                Modifier.fillMaxWidth().clickable(onClick = onToggle).padding(start = 4.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(checked = item.checked, onCheckedChange = { onToggle() }, modifier = Modifier.scaledBy(rememberPop(item.checked)))
                Column(Modifier.weight(1f).padding(vertical = 6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StrikeText(
                            AnnotatedString(item.name),
                            struck = item.checked,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            struckColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (amount.isNotEmpty()) {
                            Text(amount, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    if (details.isNotEmpty()) {
                        Text(
                            details,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                IconButton(onClick = onEdit) { MIcon(R.drawable.ic_edit, stringResource(R.string.shopping_edit_item), Modifier.size(20.dp)) }
            }
        }
    }
}

@Composable
private fun OverflowMenu(canClearChecked: Boolean, onShare: () -> Unit, onClearChecked: () -> Unit, onClearAll: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { open = true }) { MIcon(R.drawable.ic_more_vert, stringResource(R.string.common_more)) }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            @Composable
            fun entry(icon: Int, label: Int, danger: Boolean = false, action: () -> Unit) {
                val color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                DropdownMenuItem(
                    text = { Text(stringResource(label), color = color) },
                    leadingIcon = { MIcon(icon, null, tint = color) },
                    onClick = {
                        open = false
                        action()
                    },
                )
            }
            entry(R.drawable.ic_share, R.string.shopping_share_text, action = onShare)
            if (canClearChecked) entry(R.drawable.ic_done_all, R.string.shopping_clear_checked, action = onClearChecked)
            entry(R.drawable.ic_delete, R.string.shopping_clear_all, danger = true, action = onClearAll)
        }
    }
}

/** Name, "quantity / unit", note and aisle of an item (v1 `EditItemSheet`). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditItemSheet(item: ShoppingItem, lang: String, onSave: (String, String, String, String) -> Unit, onDismiss: () -> Unit) {
    var name by rememberSaveable { mutableStateOf(item.name) }
    var amount by rememberSaveable { mutableStateOf(formatAmount(item.quantity, null, item.unit, lang)) }
    var note by rememberSaveable { mutableStateOf(item.note) }
    var aisle by rememberSaveable { mutableStateOf(item.aisle) }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.padding(horizontal = 24.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.shopping_edit_item), style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(name, { name = it }, label = { Text(stringResource(R.string.shopping_name)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(amount, { amount = it }, label = { Text(stringResource(R.string.shopping_amount)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(note, { note = it }, label = { Text(stringResource(R.string.shopping_note)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Text(stringResource(R.string.shopping_aisle), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AISLES.forEach { a ->
                    FilterChip(
                        selected = aisle == a,
                        onClick = { aisle = a },
                        label = { Text(stringResource(R.string.shopping_aisle_title, AISLE_EMOJI.getValue(a), stringResource(aisleLabel(a)))) },
                    )
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) }
                TextButton(
                    onClick = {
                        onSave(name, amount, note, aisle)
                        onDismiss()
                    },
                    enabled = name.isNotBlank(),
                ) { Text(stringResource(R.string.common_save)) }
            }
        }
    }
}

/** Badge of the bottom bar: items left, nothing when the list is done. */
@Composable
fun ShoppingBadge(count: Int) {
    if (count > 0) Badge { Text(if (count > 99) "99+" else count.toString()) }
}

@StringRes
private fun aisleLabel(aisle: String): Int = when (aisle) {
    "produce" -> R.string.aisle_produce
    "bakery" -> R.string.aisle_bakery
    "meat" -> R.string.aisle_meat
    "fish" -> R.string.aisle_fish
    "dairy" -> R.string.aisle_dairy
    "frozen" -> R.string.aisle_frozen
    "pantry" -> R.string.aisle_pantry
    "spices" -> R.string.aisle_spices
    "drinks" -> R.string.aisle_drinks
    "household" -> R.string.aisle_household
    else -> R.string.aisle_other
}
