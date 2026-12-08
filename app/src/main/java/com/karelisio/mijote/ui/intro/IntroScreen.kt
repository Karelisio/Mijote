package com.karelisio.mijote.ui.intro

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.karelisio.mijote.R
import com.karelisio.mijote.data.legacy.MigrationResult
import com.karelisio.mijote.data.settings.IntroState
import com.karelisio.mijote.ui.common.MIcon
import com.karelisio.mijote.ui.common.rememberHaptics
import kotlinx.coroutines.launch

/**
 * First launch: after a v1 migration the "Mijote goes native" summary, on a new installation the
 * onboarding; then the permission pages. [onFinished] once all were seen (never shown again).
 */
@Composable
fun IntroHost(intro: IntroState, onFinished: () -> Unit) {
    var permissions by rememberSaveable { mutableStateOf(false) }
    // The summary is read once: it is removed from the settings when the intro ends.
    val migration = remember { intro.pendingMigration }
    Surface(Modifier.fillMaxSize()) {
        AnimatedContent(
            permissions,
            transitionSpec = {
                (slideInHorizontally(tween(450)) { it / 3 } + fadeIn(tween(450))) togetherWith
                    (slideOutHorizontally(tween(450)) { -it / 3 } + fadeOut(tween(300)))
            },
            label = "intro",
        ) { showPermissions ->
            when {
                showPermissions -> PermissionsIntro(onDone = onFinished)
                migration != null -> NativeWelcome(migration, onContinue = { permissions = true })
                else -> Onboarding(onDone = { permissions = true })
            }
        }
    }
}

private data class Counter(@DrawableRes val icon: Int, @StringRes val label: Int, val value: Int)

/** "Mijote goes native": what was brought over from v1, counted up line after line. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NativeWelcome(result: MigrationResult, onContinue: () -> Unit) {
    val haptics = rememberHaptics()
    val colors = MaterialTheme.colorScheme
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }
    val counters = listOf(
        Counter(R.drawable.ic_restaurant_menu, R.string.native_recipes, result.recipes),
        Counter(R.drawable.ic_image, R.string.native_photos, result.photos),
        Counter(R.drawable.ic_calendar_month, R.string.native_meals, result.mealPlanEntries),
        Counter(R.drawable.ic_collections_bookmark, R.string.native_collections, result.collections),
        Counter(R.drawable.ic_shopping_cart, R.string.native_shopping, result.shoppingItems),
    )
    Column(
        Modifier.fillMaxSize().systemBarsPadding().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        PopHero(R.drawable.ic_rocket_launch, MaterialShapes.Cookie9Sided.toShape(), colors.primaryContainer, colors.onPrimaryContainer, size = 152.dp)
        Text(
            stringResource(R.string.native_title),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(stringResource(R.string.native_body), style = MaterialTheme.typography.bodyLarge, color = colors.onSurfaceVariant, textAlign = TextAlign.Center)
        Card(
            colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
            shape = MaterialTheme.shapes.extraLarge,
            modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
        ) {
            Column(Modifier.padding(vertical = 8.dp)) {
                counters.forEachIndexed { i, c -> CounterRow(c, started, delay = 350 + i * 140) }
            }
        }
        Text(stringResource(R.string.native_safe), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, textAlign = TextAlign.Center)
        Button(
            onClick = {
                haptics.confirm()
                onContinue()
            },
            modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth().heightIn(min = 56.dp),
        ) { Text(stringResource(R.string.common_continue), style = MaterialTheme.typography.titleMedium) }
    }
}

@Composable
private fun CounterRow(counter: Counter, started: Boolean, delay: Int) {
    val colors = MaterialTheme.colorScheme
    val value by animateIntAsState(
        if (started) counter.value else 0,
        tween(durationMillis = 900 + minOf(counter.value, 60) * 10, delayMillis = delay + 150, easing = FastOutSlowInEasing),
        label = "count",
    )
    AnimatedVisibility(
        visible = started,
        enter = fadeIn(tween(350, delay)) + slideInVertically(tween(350, delay)) { it / 2 },
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).background(colors.secondaryContainer, CircleShape), contentAlignment = Alignment.Center) {
                MIcon(counter.icon, null, Modifier.size(22.dp), tint = colors.onSecondaryContainer)
            }
            Text(stringResource(counter.label), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(start = 16.dp).weight(1f))
            Text(value.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = colors.primary)
        }
    }
}

private data class OnboardingPage(@DrawableRes val icon: Int, @StringRes val title: Int, @StringRes val body: Int)

private val ONBOARDING = listOf(
    OnboardingPage(R.drawable.ic_restaurant_menu, R.string.onboarding_recipes_title, R.string.onboarding_recipes_body),
    OnboardingPage(R.drawable.ic_download, R.string.onboarding_import_title, R.string.onboarding_import_body),
    OnboardingPage(R.drawable.ic_timer, R.string.onboarding_cooking_title, R.string.onboarding_cooking_body),
    OnboardingPage(R.drawable.ic_calendar_month, R.string.onboarding_planning_title, R.string.onboarding_planning_body),
)

/** New installation: 4 pages (recipes, import, cooking mode, planner and shopping), "Skip" at any time. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun Onboarding(onDone: () -> Unit) {
    val pager = rememberPagerState { ONBOARDING.size }
    val scope = rememberCoroutineScope()
    val haptics = rememberHaptics()
    val colors = MaterialTheme.colorScheme
    val last = pager.currentPage == ONBOARDING.lastIndex
    LaunchedEffect(pager.settledPage) { if (pager.settledPage > 0) haptics.tick() }
    val shapes = remember { listOf(MaterialShapes.Cookie9Sided, MaterialShapes.SoftBurst, MaterialShapes.Clover4Leaf, MaterialShapes.Sunny) }
    Column(Modifier.fillMaxSize().systemBarsPadding().padding(vertical = 16.dp)) {
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.weight(0.5f))
            MorphingHero(
                position = { pager.currentPage + pager.currentPageOffsetFraction },
                shapes = shapes,
                icons = ONBOARDING.map { it.icon },
                containers = listOf(colors.primaryContainer, colors.secondaryContainer, colors.tertiaryContainer, colors.primaryContainer),
                contents = listOf(colors.onPrimaryContainer, colors.onSecondaryContainer, colors.onTertiaryContainer, colors.onPrimaryContainer),
            )
            Spacer(Modifier.height(32.dp))
            HorizontalPager(pager, modifier = Modifier.fillMaxWidth().weight(1f)) { i ->
                val page = ONBOARDING[i]
                Column(
                    Modifier.fillMaxSize().padding(horizontal = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        stringResource(page.title),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        stringResource(page.body),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.widthIn(max = 420.dp),
                    )
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) {
                TextButton(onClick = onDone) { Text(stringResource(R.string.onboarding_skip)) }
            }
            PageIndicator(pager)
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                Button(onClick = {
                    if (last) {
                        haptics.confirm()
                        onDone()
                    } else {
                        scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
                    }
                }) {
                    AnimatedContent(last, label = "next") { isLast ->
                        Text(stringResource(if (isLast) R.string.onboarding_start else R.string.common_next))
                    }
                }
            }
        }
    }
}

@Composable
private fun PageIndicator(pager: PagerState) {
    val description = stringResource(R.string.onboarding_page, pager.currentPage + 1, pager.pageCount)
    Row(Modifier.semantics { contentDescription = description }, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(pager.pageCount) { i ->
            val selected = i == pager.currentPage
            val width by animateDpAsState(if (selected) 24.dp else 8.dp, label = "dot")
            val color by animateColorAsState(
                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                label = "dotColor",
            )
            Box(Modifier.width(width).height(8.dp).background(color, CircleShape))
        }
    }
}
