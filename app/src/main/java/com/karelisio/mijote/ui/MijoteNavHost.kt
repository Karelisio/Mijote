package com.karelisio.mijote.ui

import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.karelisio.mijote.R
import com.karelisio.mijote.domain.Incoming
import com.karelisio.mijote.ui.common.AppSnackbar
import com.karelisio.mijote.ui.common.LocalAppSnackbar
import com.karelisio.mijote.ui.common.LocalNavAnimatedVisibilityScope
import com.karelisio.mijote.ui.common.LocalReduceMotion
import com.karelisio.mijote.ui.common.rememberHaptics
import com.karelisio.mijote.ui.common.LocalSharedTransitionScope
import com.karelisio.mijote.ui.common.appContainer
import com.karelisio.mijote.ui.common.containerViewModel
import com.karelisio.mijote.ui.common.currentLang
import com.karelisio.mijote.ui.intro.PermissionsScreen
import com.karelisio.mijote.ui.importer.BrowserScreen
import com.karelisio.mijote.ui.importer.ImportScreen
import com.karelisio.mijote.ui.importer.ImportViewModel
import com.karelisio.mijote.ui.cooking.ActiveTimersPill
import com.karelisio.mijote.ui.cooking.CookingScreen
import com.karelisio.mijote.ui.cooking.CookingViewModel
import com.karelisio.mijote.ui.cooking.TimersSheet
import com.karelisio.mijote.ui.recipes.CookWithScreen
import com.karelisio.mijote.ui.recipes.CookWithViewModel
import com.karelisio.mijote.ui.recipes.RecipeDetailScreen
import com.karelisio.mijote.ui.recipes.RecipeDetailViewModel
import com.karelisio.mijote.ui.recipes.RecipeEditorScreen
import com.karelisio.mijote.ui.recipes.RecipeEditorViewModel
import com.karelisio.mijote.ui.recipes.RecipesScreen
import com.karelisio.mijote.ui.recipes.RecipesViewModel
import com.karelisio.mijote.ui.planner.PlannerScreen
import com.karelisio.mijote.ui.planner.PlannerViewModel
import com.karelisio.mijote.ui.settings.BackupsScreen
import com.karelisio.mijote.ui.settings.BackupsViewModel
import com.karelisio.mijote.ui.settings.SettingsScreen
import com.karelisio.mijote.ui.shopping.ShoppingBadge
import com.karelisio.mijote.ui.shopping.ShoppingScreen
import com.karelisio.mijote.ui.shopping.ShoppingViewModel
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.serialization.Serializable

@Serializable data object RecipesRoute
@Serializable data object PlanningRoute
@Serializable data object ShoppingRoute
@Serializable data object SettingsRoute

@Serializable data class RecipeDetailRoute(val id: String)

/** [id] null: a new recipe. */
@Serializable data class RecipeEditorRoute(val id: String? = null)

@Serializable data object CookWithRoute

/** Settings → Backups. */
@Serializable data object BackupsRoute

/** Settings → Permissions. */
@Serializable data object PermissionsRoute

@Serializable data object ImportRoute

/** In-app recipe browser, opened from [ImportRoute] (it shares its ViewModel). */
@Serializable data class BrowserRoute(val url: String)

/** The imported recipe ([com.karelisio.mijote.domain.PendingImport.draft]) in the editor. */
@Serializable data object ImportReviewRoute

/** Cooking mode; [servings] 0: the recipe's own. */
@Serializable data class CookingRoute(val id: String, val servings: Int = 0)

private enum class TopLevel(val route: Any, @StringRes val label: Int, @DrawableRes val icon: Int) {
    Recipes(RecipesRoute, R.string.nav_recipes, R.drawable.ic_nav_recipes),
    Planning(PlanningRoute, R.string.nav_planning, R.drawable.ic_nav_planning),
    Shopping(ShoppingRoute, R.string.nav_shopping, R.drawable.ic_nav_shopping),
    Settings(SettingsRoute, R.string.nav_settings, R.drawable.ic_nav_settings),
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun MijoteNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryFlow.collectAsStateWithLifecycle(null)
    val destination = backStackEntry?.destination
    val topLevel = destination == null || TopLevel.entries.any { item -> destination.hierarchy.any { it.hasRoute(item.route::class) } }
    val cooking = destination?.hasRoute(CookingRoute::class) == true
    val timers = appContainer().timers
    val shoppingLeft by appContainer().shopping.remaining.collectAsStateWithLifecycle(0)
    var timersOpen by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val snackbar = remember { AppSnackbar(SnackbarHostState(), scope) }
    val haptics = rememberHaptics()
    val reduceMotion = LocalReduceMotion.current
    val navigateTopLevel: (Any) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    // Shares and mijote:// links, received before the app was ready or while it runs: a link
    // opens its screen, a share the import screen, which takes it from there.
    val pending = appContainer().pending
    LaunchedEffect(navController) {
        pending.incoming.filterNotNull().collect { item ->
            when (item) {
                is Incoming.Link -> if (pending.take(item)) {
                    when (val route = routeForPath(item.path)) {
                        is TopLevel -> navigateTopLevel(route.route)
                        else -> navController.navigate(route) { launchSingleTop = true }
                    }
                }
                is Incoming.SharedText, is Incoming.SharedImage -> navController.navigate(ImportRoute) { launchSingleTop = true }
            }
        }
    }

    // Screens draw their own top bars (edge-to-edge); this scaffold only holds the navigation bar.
    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (topLevel) {
                NavigationBar {
                    TopLevel.entries.forEach { item ->
                        val selected = destination?.hierarchy?.any { it.hasRoute(item.route::class) } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                // A light tick when the tab changes (not when tapping the current one).
                                if (!selected) haptics.tick()
                                navigateTopLevel(item.route)
                            },
                            icon = {
                                BadgedBox(badge = { if (item == TopLevel.Shopping) ShoppingBadge(shoppingLeft) }) {
                                    Icon(painterResource(item.icon), contentDescription = null)
                                }
                            },
                            label = { Text(stringResource(item.label)) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        CompositionLocalProvider(LocalAppSnackbar provides snackbar) {
            Box(Modifier.fillMaxSize()) {
                SharedTransitionLayout {
                    CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                        NavHost(
                            navController = navController,
                            startDestination = RecipesRoute,
                            modifier = Modifier.padding(padding).consumeWindowInsets(padding),
                            // Also played by the predictive back gesture (pop), which drives them with the finger.
                            enterTransition = { if (reduceMotion) EnterTransition.None else enterFor(initialState, targetState, forward = true) },
                            exitTransition = { if (reduceMotion) ExitTransition.None else exitFor(initialState, targetState, forward = true) },
                            popEnterTransition = { if (reduceMotion) EnterTransition.None else enterFor(initialState, targetState, forward = false) },
                            popExitTransition = { if (reduceMotion) ExitTransition.None else exitFor(initialState, targetState, forward = false) },
                        ) {
                            screen<RecipesRoute> {
                                RecipesScreen(
                                    vm = containerViewModel { RecipesViewModel(it.recipes, it.settings) },
                                    onOpen = { id -> navController.navigate(RecipeDetailRoute(id)) },
                                    onNew = { navController.navigate(RecipeEditorRoute()) },
                                    onImport = { navController.navigate(ImportRoute) },
                                    onCookWith = { navController.navigate(CookWithRoute) },
                                )
                            }
                            screen<RecipeDetailRoute> { entry ->
                                val id = entry.toRoute<RecipeDetailRoute>().id
                                RecipeDetailScreen(
                                    vm = containerViewModel(id) { RecipeDetailViewModel(it.recipes, it.timers, id, it.plan, it.shopping) },
                                    recipeId = id,
                                    onBack = { navController.popBackStack() },
                                    onEdit = { navController.navigate(RecipeEditorRoute(id)) },
                                    onCook = { servings -> navController.navigate(CookingRoute(id, servings)) },
                                    // A duplicate replaces the original on the back stack, as v1.
                                    onOpenRecipe = { newId ->
                                        navController.navigate(RecipeDetailRoute(newId)) {
                                            popUpTo<RecipeDetailRoute> { inclusive = true }
                                        }
                                    },
                                )
                            }
                            screen<RecipeEditorRoute> { entry ->
                                val id = entry.toRoute<RecipeEditorRoute>().id
                                val lang = currentLang()
                                RecipeEditorScreen(
                                    vm = containerViewModel(id ?: "new") { RecipeEditorViewModel(it.recipes, it.images, id, lang) },
                                    onClose = { navController.popBackStack() },
                                    onSaved = { savedId, isNew ->
                                        if (isNew) {
                                            navController.navigate(RecipeDetailRoute(savedId)) {
                                                popUpTo<RecipeEditorRoute> { inclusive = true }
                                            }
                                        } else {
                                            navController.popBackStack()
                                        }
                                    },
                                )
                            }
                            screen<CookWithRoute> {
                                CookWithScreen(
                                    vm = containerViewModel { CookWithViewModel(it.recipes) },
                                    onBack = { navController.popBackStack() },
                                    onOpen = { id -> navController.navigate(RecipeDetailRoute(id)) },
                                )
                            }
                            screen<ImportRoute> { entry ->
                                ImportScreen(
                                    vm = importViewModel(entry),
                                    onBack = { navController.popBackStack() },
                                    onBrowse = { url -> navController.navigate(BrowserRoute(url)) },
                                    // The review replaces the import screen, as v1.
                                    onReview = { navController.navigate(ImportReviewRoute) { popUpTo<ImportRoute> { inclusive = true } } },
                                )
                            }
                            screen<BrowserRoute> { entry ->
                                val importEntry = remember(entry) { navController.getBackStackEntry<ImportRoute>() }
                                val vm = importViewModel(importEntry)
                                BrowserScreen(
                                    startUrl = entry.toRoute<BrowserRoute>().url,
                                    onClose = { navController.popBackStack() },
                                    onImport = { url, html ->
                                        navController.popBackStack()
                                        vm.importPage(url, html)
                                    },
                                )
                            }
                            screen<ImportReviewRoute> {
                                val draft = appContainer().pending.draft
                                if (draft == null) {
                                    // Nothing to review (the process was restarted): back where it came from.
                                    LaunchedEffect(Unit) { navController.popBackStack() }
                                } else {
                                    val lang = currentLang()
                                    RecipeEditorScreen(
                                        vm = containerViewModel("review") { c ->
                                            RecipeEditorViewModel(c.recipes, c.images, null, lang, draft) { url -> c.images.download(url, c.fetcher) }
                                        },
                                        onClose = { navController.popBackStack() },
                                        onSaved = { savedId, _ ->
                                            navController.navigate(RecipeDetailRoute(savedId)) { popUpTo<ImportReviewRoute> { inclusive = true } }
                                        },
                                    )
                                }
                            }
                            screen<CookingRoute> { entry ->
                                val route = entry.toRoute<CookingRoute>()
                                CookingScreen(
                                    vm = containerViewModel("${route.id}/${route.servings}") {
                                        CookingViewModel(it.recipes, it.settings, it.timers, route.id, route.servings)
                                    },
                                    onExit = { if (!navController.popBackStack()) navigateTopLevel(RecipesRoute) },
                                )
                            }
                            screen<PlanningRoute> {
                                PlannerScreen(
                                    vm = containerViewModel { PlannerViewModel(it.plan, it.recipes, it.shopping) },
                                    onOpenRecipe = { id -> navController.navigate(RecipeDetailRoute(id)) },
                                    onOpenShopping = { navigateTopLevel(ShoppingRoute) },
                                )
                            }
                            screen<ShoppingRoute> { ShoppingScreen(containerViewModel { ShoppingViewModel(it.shopping) }) }
                            screen<SettingsRoute> {
                                SettingsScreen(
                                    onBackups = { navController.navigate(BackupsRoute) },
                                    onPermissions = { navController.navigate(PermissionsRoute) },
                                )
                            }
                            screen<PermissionsRoute> { PermissionsScreen(onBack = { navController.popBackStack() }) }
                            screen<BackupsRoute> {
                                BackupsScreen(containerViewModel { BackupsViewModel(it.backups) }, onBack = { navController.popBackStack() })
                            }
                        }
                    }
                }
                ActiveTimersPill(
                    timers,
                    visible = !cooking,
                    onOpen = { timersOpen = true },
                    modifier = Modifier.align(Alignment.BottomStart).padding(padding).padding(16.dp)
                        .then(if (topLevel) Modifier else Modifier.navigationBarsPadding()),
                )
            }
        }
    }
    if (timersOpen) {
        TimersSheet(
            timers,
            onOpenRecipe = { id ->
                timersOpen = false
                navController.navigate(CookingRoute(id)) { launchSingleTop = true }
            },
            onDismiss = { timersOpen = false },
        )
    }
}

/** The import screen's ViewModel, also used by the browser it opens (owner: the import entry). */
@Composable
private fun importViewModel(owner: ViewModelStoreOwner): ImportViewModel {
    val c = appContainer()
    return viewModel(viewModelStoreOwner = owner) { ImportViewModel(c.fetcher, c.textRecognizer, c.pending) }
}

private val COOK_PATH = Regex("^/recipes/([^/]+)/cook$")
private val RECIPE_PATH = Regex("^/recipes/([^/]+)$")

/** In-app path of a mijote:// link (v1 routes) → destination; a [TopLevel] for the bottom bar screens. */
private fun routeForPath(path: String): Any {
    val p = path.substringBefore('?')
    // A timer notification: its recipe's cooking mode.
    COOK_PATH.matchEntire(p)?.let { return CookingRoute(Uri.decode(it.groupValues[1])) }
    // A preparation reminder: its recipe.
    RECIPE_PATH.matchEntire(p)?.takeIf { it.groupValues[1] != "new" }?.let { return RecipeDetailRoute(Uri.decode(it.groupValues[1])) }
    return fixedRoute(p)
}

private fun fixedRoute(p: String): Any = when (p) {
    "/recipes/new" -> RecipeEditorRoute()
    "/import" -> ImportRoute
    "/cook-with" -> CookWithRoute
    "/planner" -> TopLevel.Planning
    "/shopping" -> TopLevel.Shopping
    "/settings" -> TopLevel.Settings
    else -> TopLevel.Recipes
}

/** A destination that exposes its AnimatedVisibilityScope to shared elements. */
private inline fun <reified T : Any> NavGraphBuilder.screen(crossinline content: @Composable (NavBackStackEntry) -> Unit) {
    composable<T> { entry ->
        CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) { content(entry) }
    }
}

// --- navigation transitions (Material motion): between tabs a fade through, elsewhere a shared
// axis (a short slide with a fade), backwards when going back.

private val Emphasized = CubicBezierEasing(0.2f, 0f, 0f, 1f)
private const val NAV_MS = 360
/** The part of the transition where the outgoing screen fades out, before the incoming one fades in. */
private const val NAV_OUT_MS = 110

private fun NavBackStackEntry.isTopLevel() = TopLevel.entries.any { item -> destination.hierarchy.any { it.hasRoute(item.route::class) } }

private fun enterFor(from: NavBackStackEntry, to: NavBackStackEntry, forward: Boolean): EnterTransition {
    val fade = fadeIn(tween(NAV_MS - NAV_OUT_MS, delayMillis = NAV_OUT_MS, easing = LinearOutSlowInEasing))
    if (from.isTopLevel() && to.isTopLevel()) return fade + scaleIn(tween(NAV_MS - NAV_OUT_MS, delayMillis = NAV_OUT_MS, easing = Emphasized), initialScale = 0.94f)
    return fade + slideInHorizontally(tween(NAV_MS, easing = Emphasized)) { width -> (if (forward) width else -width) / 8 }
}

private fun exitFor(from: NavBackStackEntry, to: NavBackStackEntry, forward: Boolean): ExitTransition {
    val fade = fadeOut(tween(NAV_OUT_MS, easing = FastOutLinearInEasing))
    if (from.isTopLevel() && to.isTopLevel()) return fade
    return fade + slideOutHorizontally(tween(NAV_MS, easing = Emphasized)) { width -> (if (forward) -width else width) / 8 }
}
