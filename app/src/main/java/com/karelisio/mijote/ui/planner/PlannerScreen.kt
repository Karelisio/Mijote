package com.karelisio.mijote.ui.planner

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karelisio.mijote.R
import com.karelisio.mijote.data.db.PrepReminderEntity
import com.karelisio.mijote.domain.MealPlanEntry
import com.karelisio.mijote.domain.RecipeSummary
import com.karelisio.mijote.domain.formatDay
import com.karelisio.mijote.ui.common.EmptyState
import com.karelisio.mijote.ui.common.LocalAppSnackbar
import com.karelisio.mijote.ui.common.MIcon
import com.karelisio.mijote.ui.common.listPadding
import com.karelisio.mijote.ui.common.RecipeImage
import com.karelisio.mijote.ui.common.SwipeToDelete
import com.karelisio.mijote.ui.common.currentLang
import com.karelisio.mijote.ui.common.rememberHaptics
import com.karelisio.mijote.ui.common.rememberSendToMago
import com.karelisio.mijote.ui.cooking.rememberNotificationPermissionRequest
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PlannerScreen(vm: PlannerViewModel, onOpenRecipe: (String) -> Unit, onOpenShopping: () -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = LocalAppSnackbar.current
    val resources = LocalResources.current
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val sendToMago = rememberSendToMago()
    val askNotifications = rememberNotificationPermissionRequest()
    val lang = currentLang()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val listState = rememberLazyListState()
    val fabExpanded by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 } }
    var addFor by remember { mutableStateOf<Pair<String, String>?>(null) }
    var reminder by remember { mutableStateOf<ReminderDraft?>(null) }
    val weekList = stringResource(R.string.mago_week_list)
    val undo = stringResource(R.string.common_undo)
    val sendWeek = { vm.weekDrafts { sendToMago(it, weekList) } }
    val openReminder: (ReminderDraft) -> Unit = { reminder = it }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(stringResource(R.string.planner_title)) },
                actions = {
                    if (state.meals.isNotEmpty()) {
                        IconButton(onClick = sendWeek) { MIcon(R.drawable.ic_send, stringResource(R.string.planner_send_to_mago)) }
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        floatingActionButton = {
            if (state.hasRecipes) {
                ExtendedFloatingActionButton(
                    text = { Text(stringResource(R.string.planner_generate_list)) },
                    icon = { MIcon(R.drawable.ic_shopping_cart, null) },
                    expanded = fabExpanded,
                    onClick = {
                        vm.generateList { n ->
                            if (n > 0) {
                                haptics.confirm()
                                snackbar.showAction(
                                    resources.getQuantityString(R.plurals.planner_generated, n, n),
                                    resources.getString(R.string.nav_shopping),
                                    onAction = { onOpenShopping() },
                                )
                            } else {
                                haptics.reject()
                                snackbar.show(resources.getString(R.string.planner_generated_zero))
                            }
                        }
                    },
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbar.host) },
    ) { padding ->
        LazyColumn(
            state = listState,
            contentPadding = listPadding(padding, horizontal = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(key = "week") {
                WeekNav(state, lang, onPrevious = { haptics.tick(); vm.previousWeek() }, onNext = { haptics.tick(); vm.nextWeek() }, onThisWeek = vm::thisWeek)
            }
            if (state.loaded && state.meals.isEmpty()) {
                item(key = "empty") {
                    EmptyState(
                        icon = null,
                        title = stringResource(R.string.planner_empty_title),
                        body = stringResource(R.string.planner_empty_body),
                    )
                }
            }
            items(state.days, key = { it }) { day ->
                DayCard(
                    day = day,
                    today = day == state.today,
                    meals = state.meals.filter { it.date == day },
                    recipes = state.recipes,
                    reminders = state.reminders,
                    lang = lang,
                    onAdd = { slot -> addFor = day to slot },
                    onOpen = onOpenRecipe,
                    onMove = { meal, up -> haptics.tick(); vm.move(meal, up) },
                    onReminder = { meal -> vm.reminderDraft(meal, openReminder) },
                    onDelete = { meal ->
                        vm.remove(meal) { removed ->
                            snackbar.showAction(resources.getString(R.string.planner_removed), undo, onAction = { vm.restore(removed) })
                        }
                    },
                    modifier = Modifier.animateItem(),
                )
            }
            if (state.meals.isNotEmpty()) {
                item(key = "mago") {
                    Box(Modifier.fillMaxWidth().padding(8.dp), contentAlignment = Alignment.Center) {
                        FilledTonalButton(onClick = sendWeek) {
                            MIcon(R.drawable.ic_send, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.planner_send_to_mago))
                        }
                    }
                }
            }
        }
    }

    addFor?.let { (day, slot) ->
        AddMealSheet(
            initialSlot = slot,
            recipes = state.pickable,
            onAdd = { s, recipeId, text, servings ->
                haptics.confirm()
                vm.add(day, s, recipeId, text, servings) { mealId, kind ->
                    // A recipe to start ahead (marinade, thawing…): a reminder is offered.
                    if (kind != null) {
                        snackbar.showAction(
                            resources.getString(R.string.reminder_suggestion),
                            resources.getString(R.string.reminder_add),
                            onAction = { vm.reminderDraft(mealId, openReminder) },
                        )
                    }
                }
            },
            onDismiss = { addFor = null },
        )
    }
    reminder?.let { draft ->
        ReminderSheet(
            draft,
            onSave = { at, text ->
                haptics.confirm()
                vm.setReminder(draft.mealId, at, text)
                askNotifications()
                snackbar.show(resources.getString(R.string.reminder_saved, formatReminder(context, at)))
            },
            onDelete = { vm.clearReminder(draft.mealId) },
            onDismiss = { reminder = null },
        )
    }
}

@Composable
private fun WeekNav(state: PlannerUiState, lang: String, onPrevious: () -> Unit, onNext: () -> Unit, onThisWeek: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FilledTonalIconButton(onClick = onPrevious) { MIcon(R.drawable.ic_chevron_left, stringResource(R.string.common_previous)) }
            AnimatedContent(
                targetState = state.monday,
                transitionSpec = {
                    val forward = targetState > initialState
                    (slideInHorizontally { if (forward) it / 3 else -it / 3 } + fadeIn()) togetherWith
                        (slideOutHorizontally { if (forward) -it / 3 else it / 3 } + fadeOut())
                },
                modifier = Modifier.weight(1f),
                label = "week",
            ) { monday ->
                Text(
                    when {
                        monday.isEmpty() -> ""
                        state.isCurrentWeek && monday == state.monday -> stringResource(R.string.planner_this_week)
                        else -> stringResource(R.string.planner_week_of, formatDay(monday, lang, "d MMMM"))
                    },
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            FilledTonalIconButton(onClick = onNext) { MIcon(R.drawable.ic_chevron_right, stringResource(R.string.common_next)) }
        }
        if (state.loaded && !state.isCurrentWeek) {
            AssistChip(
                onClick = onThisWeek,
                label = { Text(stringResource(R.string.planner_this_week)) },
                leadingIcon = { MIcon(R.drawable.ic_event, null, Modifier.size(AssistChipDefaults.IconSize)) },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DayCard(
    day: String,
    today: Boolean,
    meals: List<MealPlanEntry>,
    recipes: Map<String, RecipeSummary>,
    reminders: Map<String, PrepReminderEntity>,
    lang: String,
    onAdd: (slot: String) -> Unit,
    onOpen: (String) -> Unit,
    onMove: (MealPlanEntry, Boolean) -> Unit,
    onReminder: (MealPlanEntry) -> Unit,
    onDelete: (MealPlanEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = if (today) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainerLow,
        border = if (today) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(vertical = 12.dp)) {
            Row(Modifier.padding(start = 16.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        formatDay(day, lang, "EEEE").replaceFirstChar { it.titlecase(Locale.forLanguageTag(lang)) },
                        style = MaterialTheme.typography.titleMedium,
                        color = if (today) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    )
                    Text(formatDay(day, lang, "d MMM"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                FilledTonalIconButton(onClick = { onAdd(if (meals.isEmpty()) "lunch" else "dinner") }) {
                    MIcon(R.drawable.ic_add, stringResource(R.string.planner_add_meal))
                }
            }
            if (meals.isEmpty()) {
                Text(
                    stringResource(R.string.planner_nothing),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }
            meals.forEach { meal ->
                val sameSlot = meals.filter { it.slot == meal.slot }
                key(meal.id) {
                    MealRow(
                        meal,
                        recipe = meal.recipeId?.let { recipes[it] },
                        reminder = reminders[meal.id],
                        canMoveUp = sameSlot.first() != meal,
                        canMoveDown = sameSlot.last() != meal,
                        onOpen = onOpen,
                        onMove = { up -> onMove(meal, up) },
                        onReminder = { onReminder(meal) },
                        onDelete = { onDelete(meal) },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MealRow(
    meal: MealPlanEntry,
    recipe: RecipeSummary?,
    reminder: PrepReminderEntity?,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onOpen: (String) -> Unit,
    onMove: (Boolean) -> Unit,
    onReminder: () -> Unit,
    onDelete: () -> Unit,
) {
    val context = LocalContext.current
    SwipeToDelete(onDelete = onDelete, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), shape = MaterialTheme.shapes.large) {
        Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer) {
            Row(
                Modifier.fillMaxWidth()
                    .then(if (recipe != null) Modifier.clickable { onOpen(recipe.id) } else Modifier)
                    .padding(start = 8.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (recipe != null) {
                    RecipeImage(recipe.photo, recipe.category, Modifier.size(48.dp).clip(MaterialTheme.shapes.medium), iconSize = 22.dp)
                } else {
                    Box(
                        Modifier.size(48.dp).background(MaterialTheme.colorScheme.secondaryContainer, MaterialShapes.Cookie6Sided.toShape()),
                        contentAlignment = Alignment.Center,
                    ) { MIcon(R.drawable.ic_edit_note, null, tint = MaterialTheme.colorScheme.onSecondaryContainer) }
                }
                Column(Modifier.weight(1f)) {
                    Text(stringResource(slotLabel(meal.slot)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(recipe?.title ?: meal.text, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (reminder != null) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            MIcon(R.drawable.ic_notifications_active, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.tertiary)
                            Text(
                                stringResource(R.string.reminder_at, formatReminder(context, reminder.at)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                meal.servings?.let {
                    Text(stringResource(R.string.planner_servings_short, it), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                MealMenu(reminder != null, canMoveUp, canMoveDown, onMove, onReminder, onDelete)
            }
        }
    }
}

@Composable
private fun MealMenu(
    hasReminder: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMove: (Boolean) -> Unit,
    onReminder: () -> Unit,
    onDelete: () -> Unit,
) {
    var open by rememberSaveable { mutableStateOf(false) }
    Box {
        IconButton(onClick = { open = true }) { MIcon(R.drawable.ic_more_vert, stringResource(R.string.planner_meal_actions)) }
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
            if (canMoveUp) entry(R.drawable.ic_arrow_upward, R.string.editor_move_up) { onMove(true) }
            if (canMoveDown) entry(R.drawable.ic_arrow_downward, R.string.editor_move_down) { onMove(false) }
            entry(R.drawable.ic_notifications_active, if (hasReminder) R.string.reminder_edit else R.string.reminder_add, action = onReminder)
            entry(R.drawable.ic_delete, R.string.common_delete, danger = true, action = onDelete)
        }
    }
}
