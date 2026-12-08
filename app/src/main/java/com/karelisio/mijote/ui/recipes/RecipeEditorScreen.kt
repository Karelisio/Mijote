package com.karelisio.mijote.ui.recipes

import android.content.ActivityNotFoundException
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karelisio.mijote.R
import com.karelisio.mijote.domain.CATEGORIES
import com.karelisio.mijote.domain.DIFFICULTIES
import com.karelisio.mijote.domain.EditIngredient
import com.karelisio.mijote.domain.EditSection
import com.karelisio.mijote.domain.Step
import com.karelisio.mijote.domain.formatAmount
import com.karelisio.mijote.ui.common.ConfirmDialog
import com.karelisio.mijote.ui.common.EmptyState
import com.karelisio.mijote.ui.common.LocalAppSnackbar
import com.karelisio.mijote.ui.common.MIcon
import com.karelisio.mijote.ui.common.RecipeImage
import com.karelisio.mijote.ui.common.SheetItem
import com.karelisio.mijote.ui.common.Stepper
import com.karelisio.mijote.ui.common.appContainer
import com.karelisio.mijote.ui.common.categoryLabel
import com.karelisio.mijote.ui.common.currentLang
import com.karelisio.mijote.ui.common.difficultyLabel
import com.karelisio.mijote.ui.common.rememberHaptics

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeEditorScreen(vm: RecipeEditorViewModel, onClose: () -> Unit, onSaved: (id: String, isNew: Boolean) -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val knownTags by vm.knownTags.collectAsStateWithLifecycle()
    val snackbar = LocalAppSnackbar.current
    val error = stringResource(R.string.common_error)
    val saved = stringResource(R.string.editor_saved)
    var confirmLeave by rememberSaveable { mutableStateOf(false) }
    val leave = { if (state.dirty) confirmLeave = true else onClose() }
    BackHandler(enabled = state.dirty && !confirmLeave) { confirmLeave = true }
    val haptics = rememberHaptics()
    val save = {
        // Refused without a title (the field says why).
        if (state.loaded && state.edit.title.isBlank()) haptics.reject()
        vm.save(onSaved = { id ->
            haptics.confirm()
            snackbar.show(saved)
            onSaved(id, state.isNew)
        }, onError = {
            haptics.reject()
            snackbar.show(error)
        })
    }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val photoFailed = stringResource(R.string.import_image_failed)
    LaunchedEffect(state.photoFailed) {
        if (state.photoFailed) {
            snackbar.show(photoFailed)
            vm.photoFailedShown()
        }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    val title = when {
                        state.review -> R.string.import_review_title
                        state.isNew -> R.string.editor_new_title
                        else -> R.string.editor_edit_title
                    }
                    Text(stringResource(title))
                },
                navigationIcon = { IconButton(onClick = leave) { MIcon(R.drawable.ic_close, stringResource(R.string.common_close)) } },
                actions = {
                    TextButton(onClick = save, enabled = state.loaded && !state.notFound && !state.saving) {
                        Text(stringResource(R.string.common_save), fontWeight = FontWeight.SemiBold)
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        snackbarHost = { SnackbarHost(snackbar.host) },
    ) { padding ->
        when {
            !state.loaded -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            state.notFound -> EmptyState(R.drawable.ic_search_off, stringResource(R.string.recipe_not_found), Modifier.padding(padding))
            else -> Column(
                Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                EditorForm(state, vm, knownTags, onPhotoError = { snackbar.show(error) })
                Button(
                    onClick = save,
                    enabled = !state.saving,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(ButtonDefaults.MediumContainerHeight),
                ) {
                    MIcon(R.drawable.ic_check, null)
                    Text(stringResource(R.string.common_save), Modifier.padding(start = 8.dp), style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.navigationBarsPadding().height(24.dp))
            }
        }
    }

    if (confirmLeave) {
        ConfirmDialog(
            title = stringResource(R.string.editor_discard_title),
            body = stringResource(R.string.editor_discard_body),
            confirmLabel = stringResource(R.string.editor_discard),
            danger = true,
            onConfirm = onClose,
            onDismiss = { confirmLeave = false },
        )
    }
}

@Composable
private fun EditorForm(state: RecipeEditorUiState, vm: RecipeEditorViewModel, knownTags: List<String>, onPhotoError: () -> Unit) {
    val s = state.edit
    PhotoField(s.photo, s.category, onPhoto = { vm.setPhoto(it, onPhotoError) }, onRemove = { vm.update { e -> e.copy(photo = null) } })
    OutlinedTextField(
        value = s.title,
        onValueChange = { t -> vm.update { it.copy(title = t) } },
        label = { Text(stringResource(R.string.editor_title)) },
        isError = state.titleError && s.title.isBlank(),
        supportingText = if (state.titleError && s.title.isBlank()) {
            { Text(stringResource(R.string.editor_title_required)) }
        } else {
            null
        },
        singleLine = true,
        textStyle = MaterialTheme.typography.titleLarge,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        modifier = Modifier.fillMaxWidth(),
    )
    Label(stringResource(R.string.editor_category))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (c in CATEGORIES) {
            FilterChip(selected = s.category == c, onClick = { vm.update { it.copy(category = c) } }, label = { Text(stringResource(categoryLabel(c))) })
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.editor_servings), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Stepper(s.servings, { n -> vm.update { it.copy(servings = n) } }) {
            Text(s.servings.toString(), style = MaterialTheme.typography.titleMedium)
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        MinutesField(s.prep, R.string.editor_prep, Modifier.weight(1f)) { v -> vm.update { it.copy(prep = v) } }
        MinutesField(s.cook, R.string.editor_cook, Modifier.weight(1f)) { v -> vm.update { it.copy(cook = v) } }
    }
    Label(stringResource(R.string.editor_difficulty))
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        DIFFICULTIES.forEachIndexed { i, d ->
            SegmentedButton(
                selected = s.difficulty == d,
                // Tapping the selected level clears it (no difficulty).
                onClick = { vm.update { it.copy(difficulty = if (it.difficulty == d) null else d) } },
                shape = SegmentedButtonDefaults.itemShape(i, DIFFICULTIES.size),
            ) { Text(stringResource(difficultyLabel(d))) }
        }
    }

    Heading(stringResource(R.string.editor_ingredients))
    s.sections.forEachIndexed { si, section ->
        SectionEditor(section, si, showName = s.sections.size > 1 || section.name.isNotEmpty(), state.focusId, vm)
    }
    OutlinedButton(onClick = vm::addSection) {
        MIcon(R.drawable.ic_playlist_add, null, Modifier.size(18.dp))
        Text(stringResource(R.string.editor_add_section), Modifier.padding(start = 8.dp))
    }

    Heading(stringResource(R.string.editor_steps))
    s.steps.forEachIndexed { i, step ->
        StepEditor(step, i, s.steps.size, focus = state.focusId == step.id, vm)
    }
    TextButton(onClick = vm::addStep) {
        MIcon(R.drawable.ic_add, null, Modifier.size(18.dp))
        Text(stringResource(R.string.editor_add_step), Modifier.padding(start = 8.dp))
    }

    Heading(stringResource(R.string.editor_notes))
    OutlinedTextField(
        value = s.notes,
        onValueChange = { t -> vm.update { it.copy(notes = t) } },
        label = { Text(stringResource(R.string.editor_notes)) },
        minLines = 3,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        modifier = Modifier.fillMaxWidth(),
    )
    TagsField(s.tags, knownTags) { t -> vm.update { it.copy(tags = t) } }
    OutlinedTextField(
        value = s.sourceUrl,
        onValueChange = { t -> vm.update { it.copy(sourceUrl = t) } },
        label = { Text(stringResource(R.string.editor_source_url)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun Label(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun Heading(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 12.dp))
}

@Composable
private fun MinutesField(value: String, label: Int, modifier: Modifier, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { v -> onChange(v.filter(Char::isDigit).take(4)) },
        label = { Text(stringResource(label)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier,
    )
}

/** Photo area: camera (TakePicture + FileProvider), gallery (photo picker) or removal. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PhotoField(photo: String?, category: String, onPhoto: (Uri) -> Unit, onRemove: () -> Unit) {
    val images = appContainer().images
    var sheet by remember { mutableStateOf(false) }
    // The capture file (always the same URI) is only resolved when the camera is used.
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok -> if (ok) onPhoto(images.cameraUri()) }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> uri?.let(onPhoto) }
    val shape = RoundedCornerShape(28.dp)
    val label = stringResource(if (photo == null) R.string.editor_photo else R.string.editor_change_photo)
    Box(Modifier.fillMaxWidth().aspectRatio(16f / 10f).clip(shape).clickable(onClickLabel = label) { sheet = true }) {
        if (photo != null) {
            RecipeImage(photo, category, Modifier.fillMaxSize())
            FilledTonalIconButton(onClick = { sheet = true }, modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp)) {
                MIcon(R.drawable.ic_edit, label)
            }
        } else {
            Column(
                Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainerHigh),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier.size(72.dp).background(MaterialTheme.colorScheme.primaryContainer, MaterialShapes.Cookie9Sided.toShape()),
                    contentAlignment = Alignment.Center,
                ) { MIcon(R.drawable.ic_add_photo_alternate, null, Modifier.size(32.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer) }
                Text(label, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
    if (sheet) {
        ModalBottomSheet(onDismissRequest = { sheet = false }) {
            Column(Modifier.navigationBarsPadding().padding(bottom = 16.dp)) {
                SheetItem(
                    icon = R.drawable.ic_photo_camera,
                    headline = stringResource(R.string.editor_take_photo),
                    onClick = {
                        sheet = false
                        try {
                            camera.launch(images.cameraUri())
                        } catch (_: ActivityNotFoundException) {
                            // No camera app: the gallery remains.
                        }
                    },
                )
                SheetItem(
                    icon = R.drawable.ic_image,
                    headline = stringResource(R.string.editor_choose_photo),
                    onClick = {
                        sheet = false
                        gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                )
                if (photo != null) {
                    SheetItem(
                        icon = R.drawable.ic_delete,
                        headline = stringResource(R.string.editor_remove_photo),
                        onClick = {
                            sheet = false
                            onRemove()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionEditor(section: EditSection, index: Int, showName: Boolean, focusId: String?, vm: RecipeEditorViewModel) {
    var pasting by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (showName) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = section.name,
                    onValueChange = { vm.renameSection(section.id, it) },
                    label = { Text(stringResource(R.string.editor_section_name)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                if (index > 0) {
                    IconButton(onClick = { vm.removeSection(section.id) }) {
                        MIcon(R.drawable.ic_delete, stringResource(R.string.editor_remove_section))
                    }
                }
            }
        }
        section.items.forEachIndexed { i, item ->
            IngredientEditor(
                item,
                canUp = i > 0,
                canDown = i < section.items.lastIndex,
                focus = focusId == item.id,
                onText = { vm.setIngredientText(section.id, item.id, it) },
                onNext = { vm.addIngredient(section.id, item.id) },
                onMove = { vm.moveIngredient(section.id, item.id, it) },
                onRemove = { vm.removeIngredient(section.id, item.id) },
                onFocused = vm::focusConsumed,
            )
        }
        FlowRow {
            TextButton(onClick = { vm.addIngredient(section.id) }) {
                MIcon(R.drawable.ic_add, null, Modifier.size(18.dp))
                Text(stringResource(R.string.editor_add_ingredient), Modifier.padding(start = 8.dp))
            }
            TextButton(onClick = { pasting = true }) {
                MIcon(R.drawable.ic_content_paste, null, Modifier.size(18.dp))
                Text(stringResource(R.string.editor_paste_lines), Modifier.padding(start = 8.dp))
            }
        }
    }
    if (pasting) PasteDialog(onAdd = { vm.pasteIngredients(section.id, it) }, onDismiss = { pasting = false })
}

/** One typed line, parsed live: the amount the parser read is shown under it (v1). */
@Composable
private fun IngredientEditor(
    item: EditIngredient,
    canUp: Boolean,
    canDown: Boolean,
    focus: Boolean,
    onText: (String) -> Unit,
    onNext: () -> Unit,
    onMove: (Int) -> Unit,
    onRemove: () -> Unit,
    onFocused: () -> Unit,
) {
    val lang = currentLang()
    val amount = formatAmount(item.data, lang)
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(focus) {
        if (focus) {
            focusRequester.requestFocus()
            onFocused()
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = item.text,
            onValueChange = onText,
            placeholder = { Text(stringResource(R.string.editor_paste_lines_hint)) },
            supportingText = if (item.text.isNotBlank() && (amount.isNotEmpty() || item.data.note.isNotEmpty())) {
                {
                    Text(
                        listOf(amount, item.data.name, item.data.note).filter { it.isNotEmpty() }.joinToString(" · "),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            } else {
                null
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { onNext() }),
            modifier = Modifier.weight(1f).focusRequester(focusRequester),
        )
        MoveButtons(canUp, canDown, onMove)
        IconButton(onClick = onRemove) { MIcon(R.drawable.ic_close, stringResource(R.string.common_delete)) }
    }
}

@Composable
private fun MoveButtons(canUp: Boolean, canDown: Boolean, onMove: (Int) -> Unit) {
    Column {
        IconButton(onClick = { onMove(-1) }, enabled = canUp, modifier = Modifier.size(48.dp)) {
            MIcon(R.drawable.ic_keyboard_arrow_up, stringResource(R.string.editor_move_up))
        }
        IconButton(onClick = { onMove(1) }, enabled = canDown, modifier = Modifier.size(48.dp)) {
            MIcon(R.drawable.ic_keyboard_arrow_down, stringResource(R.string.editor_move_down))
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StepEditor(step: Step, index: Int, count: Int, focus: Boolean, vm: RecipeEditorViewModel) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(focus) {
        if (focus) {
            focusRequester.requestFocus()
            vm.focusConsumed()
        }
    }
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            Modifier.padding(top = 12.dp).size(32.dp).background(MaterialTheme.colorScheme.primaryContainer, MaterialShapes.Cookie6Sided.toShape()),
            contentAlignment = Alignment.Center,
        ) { Text((index + 1).toString(), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onPrimaryContainer) }
        OutlinedTextField(
            value = step.text,
            onValueChange = { vm.setStepText(step.id, it) },
            placeholder = { Text(stringResource(R.string.editor_step_placeholder)) },
            minLines = 2,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.weight(1f).focusRequester(focusRequester),
        )
        Column {
            MoveButtons(index > 0, index < count - 1) { vm.moveStep(step.id, it) }
            IconButton(onClick = { vm.removeStep(step.id) }, modifier = Modifier.size(48.dp)) {
                MIcon(R.drawable.ic_close, stringResource(R.string.common_delete))
            }
        }
    }
}

/** Tags as typed ("a, b"), with the known tags matching the word being typed as suggestions. */
@Composable
private fun TagsField(value: String, known: List<String>, onChange: (String) -> Unit) {
    val parts = value.split(',')
    val typing = parts.last().trim().lowercase()
    val used = parts.dropLast(1).map { it.trim().lowercase() }.toSet()
    val suggestions = known.filter { it !in used && it != typing && (typing.isEmpty() || it.startsWith(typing)) }.take(8)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            label = { Text(stringResource(R.string.editor_tags)) },
            supportingText = { Text(stringResource(R.string.editor_tags_hint)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        if (suggestions.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (tag in suggestions) {
                    SuggestionChip(
                        onClick = { onChange((parts.dropLast(1).map { it.trim() } + tag).joinToString(", ") + ", ") },
                        label = { Text(stringResource(R.string.common_tag, tag)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun PasteDialog(onAdd: (String) -> Unit, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.editor_paste_lines)) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text(stringResource(R.string.editor_paste_lines_hint)) },
                minLines = 6,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(onClick = {
                onDismiss()
                onAdd(text)
            }) { Text(stringResource(R.string.common_add)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) } },
    )
}
