package com.karelisio.mijote.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
import com.karelisio.mijote.ui.common.AppSnackbar
import com.karelisio.mijote.ui.common.LocalAppSnackbar
import com.karelisio.mijote.ui.common.LocalNavAnimatedVisibilityScope
import com.karelisio.mijote.ui.common.LocalSharedTransitionScope
import com.karelisio.mijote.ui.common.MIcon
import com.karelisio.mijote.ui.common.containerViewModel
import com.karelisio.mijote.ui.common.currentLang
import com.karelisio.mijote.ui.recipes.CookWithScreen
import com.karelisio.mijote.ui.recipes.CookWithViewModel
import com.karelisio.mijote.ui.recipes.RecipeDetailScreen
import com.karelisio.mijote.ui.recipes.RecipeDetailViewModel
import com.karelisio.mijote.ui.recipes.RecipeEditorScreen
import com.karelisio.mijote.ui.recipes.RecipeEditorViewModel
import com.karelisio.mijote.ui.recipes.RecipesScreen
import com.karelisio.mijote.ui.recipes.RecipesViewModel
import kotlinx.serialization.Serializable

@Serializable data object RecipesRoute
@Serializable data object PlanningRoute
@Serializable data object ShoppingRoute
@Serializable data object SettingsRoute

@Serializable data class RecipeDetailRoute(val id: String)

/** [id] null: a new recipe. */
@Serializable data class RecipeEditorRoute(val id: String? = null)

@Serializable data object CookWithRoute

/** Import (milestone 5). */
@Serializable data object ImportRoute

/** Cooking mode (milestone 6). */
@Serializable data class CookingRoute(val id: String, val servings: Int)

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
    val scope = rememberCoroutineScope()
    val snackbar = remember { AppSnackbar(SnackbarHostState(), scope) }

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
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(painterResource(item.icon), contentDescription = null) },
                            label = { Text(stringResource(item.label)) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        CompositionLocalProvider(LocalAppSnackbar provides snackbar) {
            SharedTransitionLayout {
                CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                    NavHost(
                        navController = navController,
                        startDestination = RecipesRoute,
                        modifier = Modifier.padding(padding).consumeWindowInsets(padding),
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
                                vm = containerViewModel(id) { RecipeDetailViewModel(it.recipes, id) },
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
                        screen<ImportRoute> { ComingSoonScreen(R.string.import_title) { navController.popBackStack() } }
                        screen<CookingRoute> { ComingSoonScreen(R.string.cooking_title) { navController.popBackStack() } }
                        screen<PlanningRoute> { PlaceholderScreen(TopLevel.Planning) }
                        screen<ShoppingRoute> { PlaceholderScreen(TopLevel.Shopping) }
                        screen<SettingsRoute> { PlaceholderScreen(TopLevel.Settings) }
                    }
                }
            }
        }
    }
}

/** A destination that exposes its AnimatedVisibilityScope to shared elements. */
private inline fun <reified T : Any> NavGraphBuilder.screen(crossinline content: @Composable (NavBackStackEntry) -> Unit) {
    composable<T> { entry ->
        CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) { content(entry) }
    }
}

@Composable
private fun PlaceholderScreen(item: TopLevel) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painterResource(item.icon),
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(stringResource(item.label), style = MaterialTheme.typography.headlineMedium)
        Text(
            stringResource(R.string.placeholder_coming_soon),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Routes whose screens come in later milestones (import, cooking mode). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ComingSoonScreen(@StringRes title: Int, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(title)) },
                navigationIcon = { IconButton(onClick = onBack) { MIcon(R.drawable.ic_arrow_back, stringResource(R.string.common_back)) } },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(stringResource(R.string.placeholder_coming_soon), style = MaterialTheme.typography.bodyLarge)
        }
    }
}
