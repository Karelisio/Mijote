package com.karelisio.mijote.ui.cooking

import android.Manifest
import android.content.pm.PackageManager
import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.graphics.shapes.Morph
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karelisio.mijote.R
import com.karelisio.mijote.domain.DetectedTimer
import com.karelisio.mijote.domain.Recipe
import com.karelisio.mijote.domain.VoiceCommand
import com.karelisio.mijote.domain.data
import com.karelisio.mijote.domain.detectTimers
import com.karelisio.mijote.domain.formatAmount
import com.karelisio.mijote.domain.parseVoiceCommand
import com.karelisio.mijote.domain.scaleIngredient
import com.karelisio.mijote.platform.StepSpeaker
import com.karelisio.mijote.platform.VoiceListener
import com.karelisio.mijote.platform.speechRecognitionAvailable
import com.karelisio.mijote.ui.common.AnimatedCount
import com.karelisio.mijote.ui.common.LocalAppSnackbar
import com.karelisio.mijote.ui.common.LocalReduceMotion
import com.karelisio.mijote.ui.common.SharedElement
import com.karelisio.mijote.ui.common.SteamPot
import com.karelisio.mijote.ui.common.StrikeText
import com.karelisio.mijote.ui.common.morphBackground
import com.karelisio.mijote.ui.common.rememberHaptics
import com.karelisio.mijote.ui.common.rememberPop
import com.karelisio.mijote.ui.common.scaledBy
import com.karelisio.mijote.ui.common.titleKey
import com.karelisio.mijote.ui.common.MIcon
import com.karelisio.mijote.ui.common.currentLang
import com.karelisio.mijote.ui.recipes.highlighted
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import java.util.Locale

/** Cooking mode (v1 `CookingPage.tsx`): full screen, one step per page, ingredients, timers, voice. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CookingScreen(vm: CookingViewModel, onExit: () -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val recipe = state.recipe
    when {
        !state.loaded -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { LoadingIndicator() }
        // Unknown recipe (deleted, stale link): leave.
        recipe == null -> LaunchedEffect(Unit) { onExit() }
        else -> {
            Immersive(state.settings.keepScreenOn)
            CookingContent(vm, state, recipe, onExit)
        }
    }
}

/** System bars hidden (a swipe from the edge shows them for a moment); screen kept on if the setting says so. */
@Composable
private fun Immersive(keepScreenOn: Boolean) {
    val activity = LocalActivity.current ?: return
    DisposableEffect(activity) {
        val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
        onDispose { controller.show(WindowInsetsCompat.Type.systemBars()) }
    }
    DisposableEffect(activity, keepScreenOn) {
        if (keepScreenOn) activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { activity.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CookingContent(vm: CookingViewModel, state: CookingUiState, recipe: Recipe, onExit: () -> Unit) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val snackbar = LocalAppSnackbar.current
    val haptics = rememberHaptics()
    val scope = rememberCoroutineScope()
    val timers by vm.recipeTimers.collectAsStateWithLifecycle()
    val ringing by vm.ringing.collectAsStateWithLifecycle()
    val askNotifications = rememberNotificationPermissionRequest()
    val steps = recipe.steps
    val total = steps.size
    // The steps, then the "Enjoy your meal" page.
    val pager = rememberPagerState { if (total == 0) 1 else total + 1 }
    val page = pager.currentPage
    val finished = total > 0 && page == total
    var ingredientsOpen by rememberSaveable { mutableStateOf(false) }
    var voiceOn by rememberSaveable { mutableStateOf(false) }

    // A light tick at each step reached (swipe, buttons, voice).
    LaunchedEffect(pager) {
        snapshotFlow { pager.currentPage }.drop(1).collect { haptics.tick() }
    }
    val go: (Int) -> Unit = { target -> scope.launch { pager.animateScrollToPage(target.coerceIn(0, pager.pageCount - 1)) } }
    val startTimer: (Int, String) -> Unit = { seconds, label ->
        vm.startTimer(seconds, label)
        haptics.confirm()
        askNotifications()
    }
    val stepLabel: (Int, String) -> String = { n, duration -> resources.getString(R.string.cooking_step_timer, n, duration) }

    val voiceDenied = stringResource(R.string.cooking_voice_denied)
    val micPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) voiceOn = true else snackbar.show(voiceDenied)
    }
    val toggleVoice = {
        when {
            voiceOn -> voiceOn = false
            !speechRecognitionAvailable(context) -> snackbar.show(resources.getString(R.string.cooking_voice_unavailable))
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED -> voiceOn = true
            else -> micPermission.launch(Manifest.permission.RECORD_AUDIO)
        }
    }
    if (voiceOn) {
        VoiceCommands(
            lang = currentLang(),
            onCommand = { command, speak ->
                when (command) {
                    VoiceCommand.Next -> go(pager.currentPage + 1)
                    VoiceCommand.Previous -> go(pager.currentPage - 1)
                    VoiceCommand.Repeat -> speak(
                        steps.getOrNull(pager.currentPage)?.text
                            ?: resources.getString(if (total == 0) R.string.cooking_no_steps else R.string.cooking_finished_title),
                    )
                    VoiceCommand.Timer -> if (vm.startStepTimer(pager.currentPage, stepLabel) != null) {
                        haptics.confirm()
                        askNotifications()
                    } else {
                        haptics.reject()
                        snackbar.show(resources.getString(R.string.cooking_voice_no_timer))
                    }
                }
            },
            onDenied = {
                voiceOn = false
                snackbar.show(voiceDenied)
            },
        )
    }

    // Insets come from safeDrawingPadding (cutout, bars shown by a swipe).
    Scaffold(snackbarHost = { SnackbarHost(snackbar.host) }, contentWindowInsets = WindowInsets(0)) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).safeDrawingPadding()) {
            TopRow(
                recipeId = recipe.id,
                title = recipe.title,
                checked = state.checked.size,
                ingredientCount = state.ingredientCount,
                voiceOn = voiceOn,
                onExit = onExit,
                onIngredients = { ingredientsOpen = true },
                onVoice = toggleVoice,
                onCustomTimer = { startTimer(300, resources.getString(R.string.cooking_custom_timer)) },
            )
            if (total > 0) StepProgress(total, page, go)
            if (voiceOn) {
                Text(
                    stringResource(R.string.cooking_voice_listening),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
                )
            }
            HorizontalPager(pager, Modifier.weight(1f).fillMaxWidth()) { p ->
                when {
                    total == 0 -> Message(stringResource(R.string.cooking_no_steps))
                    p == total -> FinishedPage(state.counted) {
                        haptics.confirm()
                        vm.markCooked()
                    }
                    else -> StepPage(p, total, steps[p].text, onTimer = { t -> startTimer(t.seconds, stepLabel(p + 1, t.label)) })
                }
            }
            if (timers.isNotEmpty()) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    timers.forEach { t ->
                        TimerCard(
                            t,
                            t.id in ringing,
                            onPause = { vm.pause(t.id) },
                            onResume = { vm.resume(t.id) },
                            onAddMinute = { vm.addMinute(t.id) },
                            onClose = { vm.cancel(t.id) },
                        )
                    }
                }
            }
            BottomNav(pager, total, finished, go, onExit)
        }
    }

    if (ingredientsOpen) {
        ModalBottomSheet(onDismissRequest = { ingredientsOpen = false }) {
            IngredientsChecklist(recipe, state) { id ->
                haptics.toggle(id !in state.checked)
                vm.toggleIngredient(id)
            }
        }
    }
}

@Composable
private fun TopRow(
    recipeId: String,
    title: String,
    checked: Int,
    ingredientCount: Int,
    voiceOn: Boolean,
    onExit: () -> Unit,
    onIngredients: () -> Unit,
    onVoice: () -> Unit,
    onCustomTimer: () -> Unit,
) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onExit) { MIcon(R.drawable.ic_close, stringResource(R.string.cooking_exit)) }
        // The recipe title flies here from the detail screen.
        SharedElement(titleKey(recipeId), Modifier.weight(1f).padding(horizontal = 4.dp), bounds = true) {
            Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        val countLabel = stringResource(R.string.cooking_ingredients_count, checked, ingredientCount)
        FilledTonalButton(onClick = onIngredients, contentPadding = ButtonDefaults.SmallContentPadding) {
            MIcon(R.drawable.ic_checklist, countLabel, Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            AnimatedCount(checked) { Text(stringResource(R.string.cooking_ingredients_fraction, it, ingredientCount)) }
        }
        IconToggleButton(checked = voiceOn, onCheckedChange = { onVoice() }) {
            MIcon(
                if (voiceOn) R.drawable.ic_mic else R.drawable.ic_mic_off,
                stringResource(if (voiceOn) R.string.cooking_voice_off else R.string.cooking_voice_on),
            )
        }
        IconButton(onClick = onCustomTimer) { MIcon(R.drawable.ic_timer, stringResource(R.string.cooking_add_timer)) }
    }
}

/** One segment per step, tappable (v1 `cook-progress`). */
@Composable
private fun StepProgress(total: Int, page: Int, go: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        for (i in 0 until total) {
            val color = when {
                i < page -> colors.primary.copy(alpha = 0.55f)
                i == page -> colors.primary
                else -> colors.surfaceContainerHighest
            }
            val label = stringResource(R.string.cooking_step_of, i + 1, total)
            Box(
                Modifier.weight(1f).height(24.dp).clickable(onClickLabel = label) { go(i) },
                contentAlignment = Alignment.Center,
            ) {
                Box(Modifier.fillMaxWidth().height(if (i == page) 8.dp else 6.dp).background(color, CircleShape))
            }
        }
    }
}

@Composable
private fun StepPage(index: Int, total: Int, text: String, onTimer: (DetectedTimer) -> Unit) {
    val found = remember(text) { detectTimers(text) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text(
            stringResource(R.string.cooking_step_of, index + 1, total),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        // Large enough to be read from the stove.
        Text(
            highlighted(text, found, MaterialTheme.colorScheme.primary),
            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 30.sp, lineHeight = 42.sp, fontWeight = FontWeight.Normal),
        )
        if (found.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                found.forEach { t ->
                    FilledTonalButton(onClick = { onTimer(t) }, contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MediumContainerHeight)) {
                        MIcon(R.drawable.ic_timer, null, Modifier.size(ButtonDefaults.MediumIconSize))
                        Spacer(Modifier.width(ButtonDefaults.MediumIconSpacing))
                        Text(t.label, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
        if (index == 0 && total > 1) {
            Text(
                stringResource(R.string.cooking_swipe_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FinishedPage(counted: Boolean, onMarkCooked: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        // The cookie becomes a sun once the recipe is counted as cooked.
        val morph = remember { Morph(MaterialShapes.Cookie9Sided, MaterialShapes.Sunny) }
        val reduce = LocalReduceMotion.current
        val done by animateFloatAsState(
            if (counted) 1f else 0f,
            if (reduce) snap() else spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow),
            label = "finished-shape",
        )
        Box(
            Modifier.size(160.dp).morphBackground(morph, { done }, MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            SteamPot(Modifier.size(120.dp))
        }
        Text(stringResource(R.string.cooking_finished_title), style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
        Text(
            stringResource(R.string.cooking_finished_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Button(
            onClick = onMarkCooked,
            enabled = !counted,
            shapes = ButtonDefaults.shapes(),
            modifier = Modifier.height(ButtonDefaults.MediumContainerHeight),
            contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MediumContainerHeight),
        ) {
            MIcon(if (counted) R.drawable.ic_check else R.drawable.ic_done_all, null, Modifier.size(ButtonDefaults.MediumIconSize))
            Spacer(Modifier.width(ButtonDefaults.MediumIconSpacing))
            Text(stringResource(R.string.cooking_mark_cooked), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun Message(text: String) {
    Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Text(text, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
    }
}

@Composable
private fun BottomNav(pager: PagerState, total: Int, finished: Boolean, go: (Int) -> Unit, onExit: () -> Unit) {
    val page = pager.currentPage
    val height = ButtonDefaults.MediumContainerHeight
    Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        FilledTonalButton(
            onClick = { go(page - 1) },
            enabled = page > 0,
            modifier = Modifier.weight(1f).height(height),
            contentPadding = ButtonDefaults.contentPaddingFor(height),
        ) {
            MIcon(R.drawable.ic_chevron_left, null, Modifier.size(ButtonDefaults.MediumIconSize))
            Text(stringResource(R.string.common_previous), style = MaterialTheme.typography.titleMedium)
        }
        if (finished || total == 0) {
            Button(onClick = onExit, modifier = Modifier.weight(1f).height(height), contentPadding = ButtonDefaults.contentPaddingFor(height)) {
                MIcon(R.drawable.ic_check, null, Modifier.size(ButtonDefaults.MediumIconSize))
                Spacer(Modifier.width(ButtonDefaults.MediumIconSpacing))
                Text(stringResource(R.string.common_done), style = MaterialTheme.typography.titleMedium)
            }
        } else {
            // The last step's "Done" leads to the page that offers to count the recipe as cooked.
            Button(onClick = { go(page + 1) }, modifier = Modifier.weight(1f).height(height), contentPadding = ButtonDefaults.contentPaddingFor(height)) {
                Text(stringResource(if (page == total - 1) R.string.common_done else R.string.common_next), style = MaterialTheme.typography.titleMedium)
                MIcon(R.drawable.ic_chevron_right, null, Modifier.size(ButtonDefaults.MediumIconSize))
            }
        }
    }
}

@Composable
private fun IngredientsChecklist(recipe: Recipe, state: CookingUiState, onToggle: (String) -> Unit) {
    val lang = currentLang()
    Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
        Text(
            stringResource(R.string.cooking_ingredients),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
        )
        recipe.sections.forEach { section ->
            if (section.name.isNotEmpty()) {
                Text(
                    section.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 4.dp),
                )
            }
            section.items.forEach { i ->
                val on = i.id in state.checked
                val amount = formatAmount(scaleIngredient(i.data(), state.factor), lang)
                Surface(onClick = { onToggle(i.id) }, color = Color.Transparent) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = on, onCheckedChange = { onToggle(i.id) }, modifier = Modifier.scaledBy(rememberPop(on)))
                        val dim = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        StrikeText(
                            AnnotatedString(amount),
                            struck = on,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            struckColor = dim,
                            modifier = Modifier.width(96.dp),
                        )
                        StrikeText(
                            buildAnnotatedString {
                                append(i.name)
                                if (i.note.isNotEmpty()) withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) { append(" · ${i.note}") }
                            },
                            struck = on,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            struckColor = dim,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Listens while the screen is in the foreground (resumed) and the microphone is on; stops when
 * leaving. A spoken step pauses listening, so that the recognizer does not hear it.
 */
@Composable
private fun VoiceCommands(lang: String, onCommand: (VoiceCommand, speak: (String) -> Unit) -> Unit, onDenied: () -> Unit) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val command by rememberUpdatedState(onCommand)
    val denied by rememberUpdatedState(onDenied)
    DisposableEffect(lang, lifecycle) {
        val locale = Locale.forLanguageTag(lang)
        val speaker = StepSpeaker(context, locale)
        lateinit var listener: VoiceListener
        val speak: (String) -> Unit = { text ->
            listener.stop()
            speaker.speak(text) { if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) listener.start() }
        }
        listener = VoiceListener(context, locale, onHeard = { heard -> parseVoiceCommand(heard)?.let { command(it, speak) } }, onDenied = { denied() })
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> listener.start()
                Lifecycle.Event.ON_PAUSE -> listener.stop()
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            listener.destroy()
            speaker.shutdown()
        }
    }
}
