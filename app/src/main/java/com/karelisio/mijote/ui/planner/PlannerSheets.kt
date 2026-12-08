package com.karelisio.mijote.ui.planner

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.karelisio.mijote.R
import com.karelisio.mijote.domain.MEAL_SLOTS
import com.karelisio.mijote.domain.PrepKind
import com.karelisio.mijote.domain.RecipeSummary
import com.karelisio.mijote.domain.addDays
import com.karelisio.mijote.domain.formatDay
import com.karelisio.mijote.domain.normalizeText
import com.karelisio.mijote.domain.toIsoDate
import com.karelisio.mijote.ui.common.MIcon
import com.karelisio.mijote.ui.common.RecipeImage
import com.karelisio.mijote.ui.common.Stepper
import com.karelisio.mijote.ui.common.currentLang
import java.util.Calendar
import java.util.TimeZone

fun slotLabel(slot: String): Int = when (slot) {
    "breakfast" -> R.string.slot_breakfast
    "lunch" -> R.string.slot_lunch
    else -> R.string.slot_dinner
}

fun prepText(kind: PrepKind?): Int = when (kind) {
    PrepKind.MARINATE -> R.string.reminder_marinate
    PrepKind.SOAK -> R.string.reminder_soak
    PrepKind.OVERNIGHT -> R.string.reminder_overnight
    PrepKind.THAW, null -> R.string.reminder_default
}

/** "dim. 7 déc., 20:00" in the device's locale and 12/24 h format. */
fun formatReminder(context: android.content.Context, at: Long): String {
    val locale = context.resources.configuration.locales[0]
    val pattern = android.text.format.DateFormat.getBestDateTimePattern(
        locale,
        if (android.text.format.DateFormat.is24HourFormat(context)) "EEEdMMMHHmm" else "EEEdMMMhmma",
    )
    return java.text.SimpleDateFormat(pattern, locale).format(java.util.Date(at))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SlotPicker(slot: String, onSlot: (String) -> Unit) {
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        MEAL_SLOTS.forEachIndexed { i, s ->
            SegmentedButton(
                selected = slot == s,
                onClick = { onSlot(s) },
                shape = SegmentedButtonDefaults.itemShape(i, MEAL_SLOTS.size),
            ) { Text(stringResource(slotLabel(s)), maxLines = 1, overflow = TextOverflow.Ellipsis) }
        }
    }
}

/** A meal for a day: a recipe (searchable list) or a free text (v1 `AddMealSheet`). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMealSheet(
    initialSlot: String,
    recipes: List<RecipeSummary>,
    onAdd: (slot: String, recipeId: String?, text: String, servings: Int?) -> Unit,
    onDismiss: () -> Unit,
) {
    var slot by rememberSaveable { mutableStateOf(initialSlot) }
    var servings by rememberSaveable { mutableIntStateOf(2) }
    var query by rememberSaveable { mutableStateOf("") }
    var free by rememberSaveable { mutableStateOf("") }
    val shown = remember(recipes, query) {
        val q = normalizeText(query)
        if (q.isEmpty()) recipes else recipes.filter { normalizeText(it.title).contains(q) }
    }
    val add = { recipeId: String?, text: String, n: Int? ->
        onAdd(slot, recipeId, text, n)
        onDismiss()
    }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.planner_add_meal), style = MaterialTheme.typography.titleLarge)
            SlotPicker(slot) { slot = it }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.planner_servings), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Stepper(servings, { servings = it }) { Text(servings.toString(), style = MaterialTheme.typography.titleMedium) }
            }
            TextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(stringResource(R.string.planner_pick_recipe)) },
                leadingIcon = { MIcon(R.drawable.ic_search, null) },
                singleLine = true,
                shape = CircleShape,
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        LazyColumn(Modifier.heightIn(max = 320.dp).padding(top = 8.dp)) {
            items(shown, key = { it.id }) { r ->
                Row(
                    Modifier.fillMaxWidth().clickable { add(r.id, "", servings) }.padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    RecipeImage(r.photo, r.category, Modifier.size(44.dp).clip(MaterialTheme.shapes.medium), iconSize = 20.dp)
                    Text(r.title, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    if (r.favorite) MIcon(R.drawable.ic_favorite_filled, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
        Column(Modifier.padding(horizontal = 20.dp).padding(top = 8.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.planner_free_text), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = free,
                    onValueChange = { free = it },
                    placeholder = { Text(stringResource(R.string.planner_free_text_placeholder)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { if (free.isNotBlank()) add(null, free.trim(), null) }),
                    modifier = Modifier.weight(1f),
                )
                FilledTonalButton(onClick = { add(null, free.trim(), null) }, enabled = free.isNotBlank()) { Text(stringResource(R.string.common_add)) }
            }
        }
    }
}

/** Plans one recipe on one of the next 14 days (v1 `AddToPlanSheet`). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddToPlanSheet(servings: Int, onAdd: (date: String, slot: String, servings: Int) -> Unit, onDismiss: () -> Unit) {
    val lang = currentLang()
    // "Today" and the proposed meal are computed when the sheet opens.
    val now = remember { System.currentTimeMillis() }
    val today = remember(now) { toIsoDate(now) }
    val days = remember(today) { (0 until 14).map { addDays(today, it) } }
    var date by rememberSaveable { mutableStateOf(today) }
    var slot by rememberSaveable { mutableStateOf(if (Calendar.getInstance().get(Calendar.HOUR_OF_DAY) < 14) "lunch" else "dinner") }
    var n by rememberSaveable { mutableIntStateOf(servings) }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.recipe_add_to_planner), style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 20.dp))
            Text(stringResource(R.string.planner_date), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 20.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp)) {
                itemsIndexed(days) { i, d ->
                    val label = when (i) {
                        0 -> stringResource(R.string.common_today)
                        1 -> stringResource(R.string.common_tomorrow)
                        else -> formatDay(d, lang, "EEE d")
                    }
                    FilterChip(selected = d == date, onClick = { date = d }, label = { Text(label) })
                }
            }
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.planner_slot), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                SlotPicker(slot) { slot = it }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.planner_servings), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Stepper(n, { n = it }) { Text(n.toString(), style = MaterialTheme.typography.titleMedium) }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) }
                    Spacer(Modifier.size(8.dp))
                    Button(onClick = {
                        onDismiss()
                        onAdd(date, slot, n)
                    }) {
                        MIcon(R.drawable.ic_event, null, Modifier.size(18.dp))
                        Spacer(Modifier.size(8.dp))
                        Text(stringResource(R.string.common_add))
                    }
                }
            }
        }
    }
}

/** Text, day and time of a preparation reminder; [onDelete] only for an existing one. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderSheet(draft: ReminderDraft, onSave: (Long, String) -> Unit, onDelete: () -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val defaultText = stringResource(prepText(draft.kind))
    var text by rememberSaveable { mutableStateOf(draft.text ?: defaultText) }
    var at by rememberSaveable { mutableLongStateOf(draft.at) }
    var pickDate by remember { mutableStateOf(false) }
    var pickTime by remember { mutableStateOf(false) }
    val past = at <= System.currentTimeMillis()
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MIcon(R.drawable.ic_notifications_active, null, tint = MaterialTheme.colorScheme.primary)
                Text(stringResource(R.string.reminder_title), style = MaterialTheme.typography.titleLarge)
            }
            if (draft.kind != null && !draft.existing) {
                Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.tertiaryContainer) {
                    Text(
                        stringResource(R.string.reminder_suggestion),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    )
                }
            }
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text(stringResource(R.string.reminder_text)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedButton(onClick = { pickDate = true }, modifier = Modifier.fillMaxWidth()) {
                MIcon(R.drawable.ic_event, null, Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text(formatReminder(context, at))
            }
            OutlinedButton(onClick = { pickTime = true }, modifier = Modifier.fillMaxWidth()) {
                MIcon(R.drawable.ic_schedule, null, Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text(stringResource(R.string.reminder_time))
            }
            if (past) Text(stringResource(R.string.reminder_past), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (draft.existing) {
                    TextButton(onClick = {
                        onDismiss()
                        onDelete()
                    }) { Text(stringResource(R.string.reminder_remove), color = MaterialTheme.colorScheme.error) }
                }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) }
                Button(
                    onClick = {
                        onDismiss()
                        onSave(at, text.ifBlank { defaultText })
                    },
                    enabled = !past,
                ) { Text(stringResource(R.string.common_save)) }
            }
        }
    }

    val calendar = Calendar.getInstance().apply { timeInMillis = at }
    if (pickDate) {
        // The date picker works on UTC midnights.
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
        }
        val state = rememberDatePickerState(initialSelectedDateMillis = utc.timeInMillis)
        DatePickerDialog(
            onDismissRequest = { pickDate = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { picked ->
                        val day = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = picked }
                        at = (calendar.clone() as Calendar).apply {
                            set(day.get(Calendar.YEAR), day.get(Calendar.MONTH), day.get(Calendar.DAY_OF_MONTH))
                        }.timeInMillis
                    }
                    pickDate = false
                }) { Text(stringResource(R.string.common_done)) }
            },
            dismissButton = { TextButton(onClick = { pickDate = false }) { Text(stringResource(R.string.common_cancel)) } },
        ) { DatePicker(state) }
    }
    if (pickTime) {
        val state = rememberTimePickerState(
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            android.text.format.DateFormat.is24HourFormat(context),
        )
        AlertDialog(
            onDismissRequest = { pickTime = false },
            title = { Text(stringResource(R.string.reminder_time)) },
            text = { TimePicker(state) },
            confirmButton = {
                TextButton(onClick = {
                    at = (calendar.clone() as Calendar).apply {
                        set(Calendar.HOUR_OF_DAY, state.hour)
                        set(Calendar.MINUTE, state.minute)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }.timeInMillis
                    pickTime = false
                }) { Text(stringResource(R.string.common_done)) }
            },
            dismissButton = { TextButton(onClick = { pickTime = false }) { Text(stringResource(R.string.common_cancel)) } },
        )
    }
}
