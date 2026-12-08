package com.karelisio.mijote.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.karelisio.mijote.R
import kotlinx.serialization.Serializable

@Serializable data object RecipesRoute
@Serializable data object PlanningRoute
@Serializable data object ShoppingRoute
@Serializable data object SettingsRoute

private enum class TopLevel(val route: Any, @StringRes val label: Int, @DrawableRes val icon: Int) {
    Recipes(RecipesRoute, R.string.nav_recipes, R.drawable.ic_nav_recipes),
    Planning(PlanningRoute, R.string.nav_planning, R.drawable.ic_nav_planning),
    Shopping(ShoppingRoute, R.string.nav_shopping, R.drawable.ic_nav_shopping),
    Settings(SettingsRoute, R.string.nav_settings, R.drawable.ic_nav_settings),
}

@Composable
fun MijoteNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryFlow.collectAsStateWithLifecycle(null)
    val destination = backStackEntry?.destination

    Scaffold(
        bottomBar = {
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
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = RecipesRoute,
            modifier = Modifier.padding(padding),
        ) {
            composable<RecipesRoute> { PlaceholderScreen(TopLevel.Recipes) }
            composable<PlanningRoute> { PlaceholderScreen(TopLevel.Planning) }
            composable<ShoppingRoute> { PlaceholderScreen(TopLevel.Shopping) }
            composable<SettingsRoute> { PlaceholderScreen(TopLevel.Settings) }
        }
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
