package com.karelisio.mijote.ui.recipes

import android.content.Context
import android.content.Intent
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karelisio.mijote.R
import com.karelisio.mijote.domain.DetectedTimer
import com.karelisio.mijote.domain.Recipe
import com.karelisio.mijote.domain.ShareLabels
import com.karelisio.mijote.domain.data
import com.karelisio.mijote.domain.detectTimers
import com.karelisio.mijote.domain.formatAmount
import com.karelisio.mijote.domain.formatDay
import com.karelisio.mijote.domain.formatDuration
import com.karelisio.mijote.domain.recipeToDrafts
import com.karelisio.mijote.domain.recipeToText
import com.karelisio.mijote.domain.safeHttpUrl
import com.karelisio.mijote.domain.scaleIngredient
import com.karelisio.mijote.ui.common.ConfirmDialog
import com.karelisio.mijote.ui.common.EmptyState
import com.karelisio.mijote.ui.common.LocalAppSnackbar
import com.karelisio.mijote.ui.common.MIcon
import com.karelisio.mijote.ui.common.RatingStars
import com.karelisio.mijote.ui.common.RecipeImage
import com.karelisio.mijote.ui.common.SharedElement
import com.karelisio.mijote.ui.common.Stepper
import com.karelisio.mijote.ui.common.categoryLabel
import com.karelisio.mijote.ui.common.AnimatedCount
import com.karelisio.mijote.ui.common.countText
import com.karelisio.mijote.ui.common.rememberPop
import com.karelisio.mijote.ui.common.scaledBy
import com.karelisio.mijote.ui.common.currentLang
import com.karelisio.mijote.ui.common.difficultyLabel
import com.karelisio.mijote.ui.common.photoKey
import com.karelisio.mijote.ui.common.titleKey
import com.karelisio.mijote.ui.common.undoDelete
import com.karelisio.mijote.ui.common.rememberHaptics
import com.karelisio.mijote.ui.common.rememberSendToMago
import com.karelisio.mijote.ui.cooking.rememberNotificationPermissionRequest
import com.karelisio.mijote.ui.planner.AddToPlanSheet
import com.karelisio.mijote.ui.planner.formatReminder
import com.karelisio.mijote.ui.planner.prepText
import com.karelisio.mijote.ui.planner.slotLabel
import com.karelisio.mijote.platform.CardColors
import com.karelisio.mijote.platform.renderRecipeCard
import com.karelisio.mijote.platform.shareFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URI

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(
    vm: RecipeDetailViewModel,
    recipeId: String,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onCook: (servings: Int) -> Unit,
    onOpenRecipe: (String) -> Unit,
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = LocalAppSnackbar.current
    val undo = undoDelete()
    val context = LocalContext.current
    val lang = currentLang()
    val listState = rememberLazyListState()
    val heroPx = with(LocalDensity.current) { 240.dp.toPx() }
    // 0 over the photo, 1 once it has scrolled away: the bar fills in and shows the title.
    val collapse by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 1f else (listState.firstVisibleItemScrollOffset / heroPx).coerceIn(0f, 1f)
        }
    }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var collectionsOpen by rememberSaveable { mutableStateOf(false) }
    val recipe = state.recipe
    val markedCooked = stringResource(R.string.recipe_marked_cooked)
    val resources = LocalResources.current
    val askNotifications = rememberNotificationPermissionRequest()
    val haptics = rememberHaptics()
    val onTimer: (Int, String) -> Unit = { seconds, label ->
        vm.startTimer(seconds, label)
        haptics.confirm()
        snackbar.show(resources.getString(R.string.recipe_start_timer, label))
        askNotifications()
    }
    val copySuffix = stringResource(R.string.recipe_copy_suffix)
    val sendToMago = rememberSendToMago()
    val scope = rememberCoroutineScope()
    var planOpen by rememberSaveable { mutableStateOf(false) }
    val colorScheme = MaterialTheme.colorScheme
    val actions = DetailActions(
        onPlan = { planOpen = true },
        onShopping = {
            vm.addToShopping { n ->
                if (n > 0) haptics.confirm() else haptics.reject()
                snackbar.show(
                    if (n == 0) resources.getString(R.string.recipe_added_to_shopping_zero)
                    else resources.getQuantityString(R.plurals.recipe_added_to_shopping, n, n),
                )
            }
        },
        onMago = {
            recipe?.let { r -> sendToMago(recipeToDrafts(r, state.servings), resources.getString(R.string.mago_list_for, r.title)) }
        },
    )
    val shareImage: (Recipe) -> Unit = { r ->
        snackbar.show(resources.getString(R.string.share_generating))
        val colors = CardColors(
            colorScheme.surface.toArgb(),
            colorScheme.onSurface.toArgb(),
            colorScheme.onSurfaceVariant.toArgb(),
            colorScheme.primary.toArgb(),
            colorScheme.primaryContainer.toArgb(),
            colorScheme.onPrimaryContainer.toArgb(),
        )
        val servings = state.servings
        scope.launch {
            val file = withContext(Dispatchers.Default) { renderRecipeCard(context, r, servings, lang, colors) }
            shareFile(context, file, "image/png", r.title)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar.host) },
        contentWindowInsets = WindowInsets(0),
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                !state.loaded -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                recipe == null -> EmptyState(
                    icon = R.drawable.ic_search_off,
                    title = stringResource(R.string.recipe_not_found),
                    modifier = Modifier.align(Alignment.Center),
                )
                else -> LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                    item(key = "hero") { Hero(recipe, recipeId) { listState.firstVisibleItemScrollOffset } }
                    detailContent(recipe, state.servings, vm, lang, onCook, onTimer, actions)
                }
            }
            TopAppBar(
                title = {
                    Text(
                        recipe?.title.orEmpty(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.graphicsLayer { alpha = collapse },
                    )
                },
                navigationIcon = {
                    BarButton(R.drawable.ic_arrow_back, stringResource(R.string.common_back), collapse, onClick = onBack)
                },
                actions = {
                    if (recipe != null) {
                        BarButton(
                            if (recipe.favorite) R.drawable.ic_favorite_filled else R.drawable.ic_favorite,
                            stringResource(if (recipe.favorite) R.string.recipe_unfavorite else R.string.recipe_favorite),
                            collapse,
                            popKey = recipe.favorite,
                        ) {
                            haptics.toggle(!recipe.favorite)
                            vm.toggleFavorite()
                        }
                        BarButton(R.drawable.ic_edit, stringResource(R.string.common_edit), collapse, onClick = onEdit)
                        MoreMenu(
                            collapse = collapse,
                            onShare = { shareText(context, recipe, state.servings, lang) },
                            onShareImage = { shareImage(recipe) },
                            onCollections = { collectionsOpen = true },
                            onMarkCooked = { vm.markCooked { snackbar.show(markedCooked) } },
                            onDuplicate = { vm.duplicate(copySuffix, onOpenRecipe) },
                            onDelete = { confirmDelete = true },
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = if (recipe == null) 1f else collapse),
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
            )
        }
    }

    if (recipe != null && confirmDelete) {
        ConfirmDialog(
            title = stringResource(R.string.recipe_delete_confirm_title),
            body = stringResource(R.string.recipe_delete_confirm_body, recipe.title),
            confirmLabel = stringResource(R.string.common_delete),
            icon = R.drawable.ic_delete,
            danger = true,
            onConfirm = {
                vm.delete { deleted ->
                    onBack()
                    undo(deleted)
                }
            },
            onDismiss = { confirmDelete = false },
        )
    }
    if (recipe != null && planOpen) {
        AddToPlanSheet(
            servings = state.servings,
            onAdd = { date, slot, n ->
                vm.addToPlan(date, slot, n) { mealId, kind ->
                    haptics.confirm()
                    val message = resources.getString(
                        R.string.planner_added,
                        recipe.title,
                        formatDay(date, lang, "EEEE d"),
                        resources.getString(slotLabel(slot)).lowercase(),
                    )
                    if (kind == null) {
                        snackbar.show(message)
                    } else {
                        // A recipe to start ahead: one tap sets the reminder for the evening before.
                        snackbar.showAction(message, resources.getString(R.string.reminder_add), onAction = {
                            vm.remindBefore(mealId, date, resources.getString(prepText(kind))) { at ->
                                askNotifications()
                                snackbar.show(resources.getString(R.string.reminder_saved, formatReminder(context, at)))
                            }
                        })
                    }
                }
            },
            onDismiss = { planOpen = false },
        )
    }
    if (collectionsOpen) {
        RecipeCollectionsSheet(
            collections = state.collections,
            selected = state.collectionIds,
            onToggle = vm::toggleCollection,
            onCreate = vm::createCollection,
            onDismiss = { collectionsOpen = false },
        )
    }
}

/** Full-width photo with a slight parallax, its bottom rounded into the sheet of content. */
@Composable
private fun Hero(recipe: Recipe, recipeId: String, scrollOffset: () -> Int) {
    Box(Modifier.fillMaxWidth().aspectRatio(4f / 3.2f)) {
        SharedElement(
            photoKey(recipeId),
            Modifier.fillMaxSize().graphicsLayer { translationY = scrollOffset() * 0.45f },
            otherCorner = 22.dp,
        ) {
            RecipeImage(recipe.photo, recipe.category, iconSize = 72.dp)
        }
        // Keeps the status bar and the bar's buttons readable over any photo.
        Box(
            Modifier.fillMaxWidth().height(120.dp)
                .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.35f), Color.Transparent))),
        )
        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(28.dp)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
        )
    }
}

/** Bar button: a tonal disc over the photo, a plain icon once the bar is filled; its icon pops when [popKey] changes. */
@Composable
private fun BarButton(@DrawableRes icon: Int, label: String, collapse: Float, popKey: Any? = null, onClick: () -> Unit) {
    val pop = rememberPop(popKey, from = 0.5f)
    FilledTonalIconButton(
        onClick = onClick,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f * (1f - collapse)),
        ),
    ) { MIcon(icon, label, Modifier.scaledBy(pop)) }
}

@Composable
private fun MoreMenu(
    collapse: Float,
    onShare: () -> Unit,
    onShareImage: () -> Unit,
    onCollections: () -> Unit,
    onMarkCooked: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    Box {
        BarButton(R.drawable.ic_more_vert, stringResource(R.string.common_more), collapse) { open = true }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            @Composable
            fun entry(@DrawableRes icon: Int, label: Int, danger: Boolean = false, action: () -> Unit) {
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
            entry(R.drawable.ic_share, R.string.recipe_share_text, action = onShare)
            entry(R.drawable.ic_image, R.string.recipe_share_image, action = onShareImage)
            entry(R.drawable.ic_collections_bookmark, R.string.recipe_collections, action = onCollections)
            entry(R.drawable.ic_done_all, R.string.recipe_mark_cooked, action = onMarkCooked)
            entry(R.drawable.ic_content_copy, R.string.recipe_duplicate, action = onDuplicate)
            entry(R.drawable.ic_delete, R.string.common_delete, danger = true, action = onDelete)
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private fun LazyListScope.detailContent(
    recipe: Recipe,
    servings: Int,
    vm: RecipeDetailViewModel,
    lang: String,
    onCook: (Int) -> Unit,
    onTimer: (Int, String) -> Unit,
    actions: DetailActions,
) {
    val pad = Modifier.padding(horizontal = 20.dp)
    item(key = "title") {
        Column(pad, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill(stringResource(categoryLabel(recipe.category)), MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                recipe.difficulty?.let {
                    Pill(stringResource(difficultyLabel(it)), MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                }
                Pill(
                    countText(R.plurals.recipe_cooked_times, R.string.recipe_cooked_times_zero, recipe.cookedCount),
                    MaterialTheme.colorScheme.surfaceContainerHigh,
                    MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            SharedElement(titleKey(recipe.id), bounds = true) {
                Text(recipe.title, style = MaterialTheme.typography.headlineMedium)
            }
        }
    }
    item(key = "times") { Times(recipe, pad.padding(top = 16.dp)) }
    item(key = "rating") {
        RatingStars(recipe.rating, vm::setRating, Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
    }
    if (recipe.tags.isNotEmpty()) {
        item(key = "tags") {
            FlowRow(pad, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                recipe.tags.forEach { tag ->
                    Text(
                        stringResource(R.string.common_tag, tag),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                }
            }
        }
    }
    item(key = "cook") {
        Button(
            onClick = { onCook(servings) },
            shapes = ButtonDefaults.shapes(),
            contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MediumContainerHeight),
            modifier = pad.fillMaxWidth().padding(top = 16.dp).height(ButtonDefaults.MediumContainerHeight),
        ) {
            MIcon(R.drawable.ic_skillet, null, Modifier.size(ButtonDefaults.MediumIconSize))
            Spacer(Modifier.width(ButtonDefaults.MediumIconSpacing))
            Text(stringResource(R.string.recipe_start_cooking), style = MaterialTheme.typography.titleMedium)
        }
    }
    item(key = "actions") {
        Row(pad.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SecondaryAction(R.drawable.ic_event, R.string.recipe_add_to_planner, actions.onPlan, Modifier.weight(1f))
            SecondaryAction(R.drawable.ic_playlist_add, R.string.nav_shopping, actions.onShopping, Modifier.weight(1f))
            SecondaryAction(R.drawable.ic_send, R.string.recipe_send_to_mago, actions.onMago, Modifier.weight(1f))
        }
    }
    item(key = "ingredients-title") {
        Row(pad.padding(top = 28.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.recipe_ingredients), style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            Stepper(servings, vm::setServings) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    MIcon(R.drawable.ic_group, stringResource(R.string.editor_servings), Modifier.size(18.dp))
                    AnimatedCount(servings) { Text(it.toString(), style = MaterialTheme.typography.titleMedium) }
                }
            }
        }
    }
    val factor = if (recipe.servings > 0) servings.toDouble() / recipe.servings else 1.0
    recipe.sections.forEach { section ->
        if (section.name.isNotEmpty()) {
            item(key = "section-${section.id}") {
                Text(
                    section.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = pad.padding(top = 12.dp, bottom = 4.dp),
                )
            }
        }
        itemsIndexed(section.items, key = { _, i -> "ing-${i.id}" }) { _, i ->
            val amount = formatAmount(scaleIngredient(i.data(), factor), lang)
            Row(pad.padding(vertical = 6.dp), verticalAlignment = Alignment.Top) {
                Text(
                    amount,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.width(96.dp),
                )
                Text(
                    buildAnnotatedString {
                        append(i.name)
                        if (i.note.isNotEmpty()) {
                            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) { append(" · ${i.note}") }
                        }
                    },
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
    item(key = "steps-title") {
        Text(stringResource(R.string.recipe_steps), style = MaterialTheme.typography.titleLarge, modifier = pad.padding(top = 28.dp, bottom = 8.dp))
    }
    itemsIndexed(recipe.steps, key = { _, s -> "step-${s.id}" }) { index, step ->
        StepItem(index, step.text, onTimer, pad.padding(vertical = 8.dp))
    }
    if (recipe.notes.isNotBlank()) {
        item(key = "notes") {
            Column(pad.padding(top = 20.dp)) {
                Text(stringResource(R.string.recipe_notes), style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(bottom = 8.dp))
                Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                    SelectionContainer {
                        Text(recipe.notes, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(16.dp).fillMaxWidth())
                    }
                }
            }
        }
    }
    recipe.sourceUrl?.takeIf { it.isNotBlank() }?.let { source ->
        item(key = "source") { Source(source, pad.padding(top = 20.dp)) }
    }
    item(key = "end") { Spacer(Modifier.navigationBarsPadding().height(32.dp)) }
}

/** "Plan", "Shopping" and "Mago" under the cooking button (v1 `detail-actions-secondary`). */
private class DetailActions(val onPlan: () -> Unit, val onShopping: () -> Unit, val onMago: () -> Unit)

@Composable
private fun SecondaryAction(@DrawableRes icon: Int, label: Int, onClick: () -> Unit, modifier: Modifier) {
    FilledTonalButton(onClick = onClick, modifier = modifier, contentPadding = ButtonDefaults.SmallContentPadding) {
        MIcon(icon, null, Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(stringResource(label), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun Pill(text: String, container: Color, content: Color) {
    Surface(shape = MaterialTheme.shapes.small, color = container, contentColor = content) {
        Text(text, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
    }
}

/** Prep / cook / total tiles, each icon in its own expressive shape. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Times(recipe: Recipe, modifier: Modifier) {
    val total = (recipe.prepMinutes ?: 0) + (recipe.cookMinutes ?: 0)
    val tiles = buildList {
        recipe.prepMinutes?.let { add(Triple(R.drawable.ic_restaurant, R.string.recipe_prep, it)) }
        recipe.cookMinutes?.let { add(Triple(R.drawable.ic_local_fire_department, R.string.recipe_cook, it)) }
        if (total > 0) add(Triple(R.drawable.ic_schedule, R.string.recipe_total, total))
    }
    if (tiles.isEmpty()) return
    val shapes = listOf(MaterialShapes.Cookie4Sided, MaterialShapes.Clover4Leaf, MaterialShapes.Sunny)
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        tiles.forEachIndexed { i, (icon, label, minutes) ->
            Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.weight(1f)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        Modifier.size(40.dp).background(MaterialTheme.colorScheme.secondaryContainer, shapes[i].toShape()),
                        contentAlignment = Alignment.Center,
                    ) { MIcon(icon, null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.onSecondaryContainer) }
                    Text(stringResource(label), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatDuration(minutes), style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

/** Numbered step; detected durations are highlighted and offered as timer chips. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StepItem(index: Int, text: String, onTimer: (Int, String) -> Unit, modifier: Modifier) {
    val timers = remember(text) { detectTimers(text) }
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(
            Modifier.size(36.dp).background(MaterialTheme.colorScheme.primaryContainer, MaterialShapes.Cookie6Sided.toShape()),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                (index + 1).toString(),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SelectionContainer {
                Text(highlighted(text, timers, MaterialTheme.colorScheme.primary), style = MaterialTheme.typography.bodyLarge)
            }
            if (timers.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    timers.forEach { t ->
                        val label = stringResource(R.string.cooking_step_timer, index + 1, t.label)
                        AssistChip(
                            onClick = { onTimer(t.seconds, label) },
                            label = { Text(t.label) },
                            leadingIcon = { MIcon(R.drawable.ic_timer, null, Modifier.size(AssistChipDefaults.IconSize)) },
                            modifier = Modifier,
                        )
                    }
                }
            }
        }
    }
}

/** [text] with its detected durations emphasized. */
internal fun highlighted(text: String, timers: List<DetectedTimer>, color: Color): AnnotatedString = buildAnnotatedString {
    var pos = 0
    for (t in timers) {
        append(text.substring(pos, t.start))
        withStyle(SpanStyle(color = color, fontWeight = FontWeight.SemiBold)) { append(text.substring(t.start, t.end)) }
        pos = t.end
    }
    append(text.substring(pos))
}

/** An http(s) source opens in the browser; anything else (older data) is shown as text, never as a link. */
@Composable
private fun Source(source: String, modifier: Modifier) {
    val link = safeHttpUrl(source)
    val uri = LocalUriHandler.current
    val host = link?.let { runCatching { URI(it).host?.removePrefix("www.") }.getOrNull() } ?: source
    Row(
        modifier.then(if (link != null) Modifier.clickable {
            try {
                uri.openUri(link)
            } catch (_: IllegalArgumentException) {
                // No app can open the link.
            }
        } else Modifier).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        MIcon(R.drawable.ic_public, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            stringResource(R.string.recipe_source, host),
            style = MaterialTheme.typography.labelLarge,
            color = if (link != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        if (link != null) MIcon(R.drawable.ic_open_in_new, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
    }
}

/** Shares the recipe as plain text, at the servings shown (v1 "Share as text"). */
private fun shareText(context: Context, recipe: Recipe, servings: Int, lang: String) {
    val res = context.resources
    val labels = ShareLabels(
        servings = { n -> res.getQuantityString(R.plurals.share_servings, n, n) },
        prep = res.getString(R.string.recipe_prep),
        cook = res.getString(R.string.recipe_cook),
        ingredients = res.getString(R.string.share_ingredients),
        steps = res.getString(R.string.share_steps),
        notes = res.getString(R.string.share_notes),
        footer = res.getString(R.string.share_footer),
    )
    val send = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_SUBJECT, recipe.title)
        .putExtra(Intent.EXTRA_TEXT, recipeToText(recipe, labels, lang, servings))
    context.startActivity(Intent.createChooser(send, recipe.title))
}
