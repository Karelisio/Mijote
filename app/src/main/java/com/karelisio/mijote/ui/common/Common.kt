package com.karelisio.mijote.ui.common

import androidx.annotation.DrawableRes
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateDp
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.karelisio.mijote.AppContainer
import com.karelisio.mijote.MijoteApp
import com.karelisio.mijote.R
import com.karelisio.mijote.data.DeletedRecipe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Content padding of a list under a top app bar: its Scaffold's [padding], sides included (system
 * bars and cutout in landscape, edge-to-edge), plus [horizontal] on each side and [bottom].
 */
@Composable
fun listPadding(padding: PaddingValues, horizontal: Dp = 0.dp, bottom: Dp = 0.dp): PaddingValues {
    val direction = LocalLayoutDirection.current
    return PaddingValues(
        start = padding.calculateStartPadding(direction) + horizontal,
        end = padding.calculateEndPadding(direction) + horizontal,
        top = padding.calculateTopPadding(),
        bottom = padding.calculateBottomPadding() + bottom,
    )
}

/** The app's dependency container, from any composable. */
@Composable
fun appContainer(): AppContainer = (LocalContext.current.applicationContext as MijoteApp).container

/** A ViewModel built from the [AppContainer] (manual DI); [key] tells apart instances of one class. */
@Composable
inline fun <reified VM : ViewModel> containerViewModel(key: String? = null, crossinline create: (AppContainer) -> VM): VM {
    val container = appContainer()
    return viewModel(key = key) { create(container) }
}

/** "fr" or "en": the language of the strings in use (domain formatting follows it). */
@Composable
fun currentLang(): String = stringResource(R.string.lang_code)

/** A count with its own "zero" text ("Aucune recette"), which French plurals cannot express. */
@Composable
fun countText(@PluralsRes plural: Int, @StringRes zero: Int, count: Int): String =
    if (count == 0) stringResource(zero) else pluralStringResource(plural, count, count)

/** App-wide snackbar: shown from the navigation host scope, so it outlives the screen asking for it. */
class AppSnackbar(val host: SnackbarHostState, private val scope: CoroutineScope) {
    fun show(message: String) {
        scope.launch { host.showSnackbar(message) }
    }

    /** "[message] · [action]": [onAction] when tapped, else [onDismiss] once the snackbar is gone. */
    fun showAction(message: String, action: String, onAction: suspend () -> Unit, onDismiss: suspend () -> Unit = {}) {
        scope.launch {
            val result = host.showSnackbar(message, action, duration = SnackbarDuration.Long)
            if (result == SnackbarResult.ActionPerformed) onAction() else onDismiss()
        }
    }
}

val LocalAppSnackbar = staticCompositionLocalOf<AppSnackbar> { error("no AppSnackbar") }

/** After a deletion: "Recipe deleted · Undo"; Undo restores everything, else the photo goes (v1). */
@Composable
fun undoDelete(): (DeletedRecipe) -> Unit {
    val snackbar = LocalAppSnackbar.current
    val repo = appContainer().recipes
    val message = stringResource(R.string.recipes_deleted)
    val undo = stringResource(R.string.common_undo)
    return remember(snackbar, repo, message, undo) {
        { deleted -> snackbar.showAction(message, undo, onAction = { repo.restore(deleted) }, onDismiss = { repo.forget(deleted) }) }
    }
}

@StringRes
fun categoryLabel(category: String): Int = when (category) {
    "starter" -> R.string.category_starter
    "main" -> R.string.category_main
    "side" -> R.string.category_side
    "dessert" -> R.string.category_dessert
    "breakfast" -> R.string.category_breakfast
    "snack" -> R.string.category_snack
    "drink" -> R.string.category_drink
    "sauce" -> R.string.category_sauce
    "bread" -> R.string.category_bread
    else -> R.string.category_other
}

@DrawableRes
fun categoryIcon(category: String): Int = when (category) {
    "starter" -> R.drawable.ic_soup_kitchen
    "main" -> R.drawable.ic_restaurant
    "side" -> R.drawable.ic_rice_bowl
    "dessert" -> R.drawable.ic_cake
    "breakfast" -> R.drawable.ic_egg_alt
    "snack" -> R.drawable.ic_tapas
    "drink" -> R.drawable.ic_local_cafe
    "sauce" -> R.drawable.ic_water_drop
    "bread" -> R.drawable.ic_bakery_dining
    else -> R.drawable.ic_restaurant_menu
}

@StringRes
fun difficultyLabel(difficulty: String): Int = when (difficulty) {
    "easy" -> R.string.difficulty_easy
    "hard" -> R.string.difficulty_hard
    else -> R.string.difficulty_medium
}

// --- shared element transitions (card → detail → cooking mode)

@OptIn(ExperimentalSharedTransitionApi::class)
val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }

/** The AnimatedVisibilityScope of the current navigation destination. */
val LocalNavAnimatedVisibilityScope = compositionLocalOf<AnimatedVisibilityScope?> { null }

fun photoKey(recipeId: String) = "photo-$recipeId"

fun titleKey(recipeId: String) = "title-$recipeId"

/**
 * [content] shared between destinations under [key]: an element (same look, e.g. a photo) or,
 * with [bounds], only its bounds (text whose style changes). While it flies, its corners go from
 * [otherCorner] (the shape it has on the other screen) to [corner] (its shape here), so that a
 * rounded card photo opens into the full-width one. Plain [content] outside a transition, and when
 * motion is reduced.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedElement(
    key: String,
    modifier: Modifier = Modifier,
    bounds: Boolean = false,
    corner: Dp = 0.dp,
    otherCorner: Dp = 0.dp,
    content: @Composable () -> Unit,
) {
    val shared = LocalSharedTransitionScope.current
    val visibility = LocalNavAnimatedVisibilityScope.current
    if (shared == null || visibility == null || LocalReduceMotion.current) {
        Box(modifier, propagateMinConstraints = true) { content() }
        return
    }
    with(shared) {
        val state = rememberSharedContentState(key)
        val radius = visibility.transition.animateDp(label = "shared-corner") { if (it == EnterExitState.Visible) corner else otherCorner }
        val clip = remember(radius) { OverlayClip(RoundedCornerShape(lazyCorner { radius.value })) }
        val sharing = if (bounds) {
            Modifier.sharedBounds(state, visibility, clipInOverlayDuringTransition = clip)
        } else {
            Modifier.sharedElement(state, visibility, clipInOverlayDuringTransition = clip)
        }
        Box(modifier.then(sharing), propagateMinConstraints = true) { content() }
    }
}

/** A corner size read when the shape is laid out: [radius] may change on every frame. */
private fun lazyCorner(radius: () -> Dp) = object : CornerSize {
    override fun toPx(shapeSize: Size, density: Density): Float = with(density) { radius().toPx() }
}
