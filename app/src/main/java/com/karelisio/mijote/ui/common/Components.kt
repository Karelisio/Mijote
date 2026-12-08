package com.karelisio.mijote.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.karelisio.mijote.R
import com.karelisio.mijote.domain.CATEGORIES

/** A Material Symbols icon from the drawables. */
@Composable
fun MIcon(@DrawableRes icon: Int, contentDescription: String?, modifier: Modifier = Modifier, tint: Color? = null) {
    if (tint == null) {
        Icon(painterResource(icon), contentDescription, modifier)
    } else {
        Icon(painterResource(icon), contentDescription, modifier, tint = tint)
    }
}

/** Expressive shapes given to category placeholders, so the grid is not a wall of identical tiles. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun categoryShape(category: String): Shape = when (CATEGORIES.indexOf(category) % 5) {
    0 -> MaterialShapes.Cookie9Sided.toShape()
    1 -> MaterialShapes.Clover4Leaf.toShape()
    2 -> MaterialShapes.SoftBurst.toShape()
    3 -> MaterialShapes.Sunny.toShape()
    else -> MaterialShapes.Cookie6Sided.toShape()
}

@Composable
private fun categoryColors(category: String): Pair<Color, Color> {
    val c = MaterialTheme.colorScheme
    return when (CATEGORIES.indexOf(category) % 3) {
        0 -> c.primaryContainer to c.onPrimaryContainer
        1 -> c.secondaryContainer to c.onSecondaryContainer
        else -> c.tertiaryContainer to c.onTertiaryContainer
    }
}

/** The recipe photo (from filesDir), or a warm tonal placeholder with the category icon in an expressive shape. */
@Composable
fun RecipeImage(photo: String?, category: String, modifier: Modifier = Modifier, iconSize: Dp = 44.dp) {
    val placeholder = @Composable { CategoryPlaceholder(category, iconSize) }
    if (photo == null) {
        Box(modifier) { placeholder() }
        return
    }
    val file = appContainer().images.file(photo)
    val context = LocalContext.current
    val request = remember(file) { ImageRequest.Builder(context).data(file).crossfade(true).build() }
    SubcomposeAsyncImage(
        model = request,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier,
        loading = { Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainerHigh)) },
        // A file missing on disk: the placeholder, not an empty box.
        error = { placeholder() },
    )
}

@Composable
private fun CategoryPlaceholder(category: String, iconSize: Dp) {
    val (container, content) = categoryColors(category)
    Box(Modifier.fillMaxSize().background(container.copy(alpha = 0.55f)), contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(iconSize * 2).background(container, categoryShape(category)),
            contentAlignment = Alignment.Center,
        ) {
            MIcon(categoryIcon(category), null, Modifier.size(iconSize), tint = content)
        }
    }
}

/**
 * Empty screen: an expressive shape holding the steaming pot ([icon] null) or an icon (for states
 * that are not about cooking, e.g. a search without results), a title, a text and an action.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun EmptyState(
    @DrawableRes icon: Int?,
    title: String,
    modifier: Modifier = Modifier,
    body: String? = null,
    action: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(148.dp), contentAlignment = Alignment.Center) {
            // The shape turns slowly behind the pot (a full turn a minute), still when motion is reduced.
            val turn = if (LocalReduceMotion.current) null else {
                rememberInfiniteTransition(label = "empty-shape")
                    .animateFloat(0f, 360f, infiniteRepeatable(tween(60_000, easing = LinearEasing)), label = "empty-turn")
            }
            Box(
                Modifier.matchParentSize()
                    .graphicsLayer { rotationZ = turn?.value ?: 0f }
                    .background(MaterialTheme.colorScheme.primaryContainer, MaterialShapes.Cookie12Sided.toShape()),
            )
            if (icon == null) {
                SteamPot(Modifier.size(112.dp))
            } else {
                MIcon(icon, null, Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
        Text(
            title,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 12.dp),
        )
        if (body != null) {
            Text(
                body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 360.dp),
            )
        }
        if (action != null) Box(Modifier.padding(top = 8.dp)) { action() }
    }
}

/** 0..5 stars; tapping the current rating clears it (v1 `RatingStars`). */
@Composable
fun RatingStars(value: Int, onChange: (Int) -> Unit, modifier: Modifier = Modifier, size: Dp = 32.dp) {
    Row(modifier.selectableGroup()) {
        for (n in 1..5) {
            val on = n <= value
            // Stars lit or put out bounce one after the other.
            val pop = rememberPop(on, delayMs = (n - 1) * 35L)
            IconToggleButton(checked = on, onCheckedChange = { onChange(if (value == n) 0 else n) }) {
                MIcon(
                    if (on) R.drawable.ic_star_filled else R.drawable.ic_star,
                    pluralStringResource(R.plurals.recipe_rating_star, n, n),
                    Modifier.size(size).scaledBy(pop),
                    tint = if (on) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline,
                )
            }
        }
    }
}

/** − value + (v1 `Stepper`), bounded to [range]. */
@Composable
fun Stepper(value: Int, onChange: (Int) -> Unit, modifier: Modifier = Modifier, range: IntRange = 1..99, label: @Composable () -> Unit) {
    Surface(modifier, shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FilledTonalIconButton(onClick = { onChange(value - 1) }, enabled = value > range.first) {
                MIcon(R.drawable.ic_remove, stringResource(R.string.common_decrease))
            }
            Box(Modifier.widthIn(min = 48.dp), contentAlignment = Alignment.Center) { label() }
            FilledTonalIconButton(onClick = { onChange(value + 1) }, enabled = value < range.last) {
                MIcon(R.drawable.ic_add, stringResource(R.string.common_increase))
            }
        }
    }
}

/** A yes/no question; [danger] paints the confirm button in the error color. */
@Composable
fun ConfirmDialog(
    title: String,
    body: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    @DrawableRes icon: Int? = null,
    danger: Boolean = false,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = icon?.let { { MIcon(it, null) } },
        title = { Text(title, textAlign = TextAlign.Center) },
        text = { Text(body) },
        confirmButton = {
            TextButton(
                onClick = {
                    onDismiss()
                    onConfirm()
                },
                colors = if (danger) ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error) else ButtonDefaults.textButtonColors(),
            ) {
                Text(confirmLabel, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) } },
    )
}

/** Asks for a name (v1 `PromptDialog`); blank names cannot be confirmed. */
@Composable
fun TextPromptDialog(title: String, label: String, confirmLabel: String, onSubmit: (String) -> Unit, onDismiss: () -> Unit, initial: String = "") {
    var text by remember { mutableStateOf(initial) }
    val submit = {
        if (text.isNotBlank()) {
            onDismiss()
            onSubmit(text.trim())
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text(label) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = { TextButton(onClick = submit, enabled = text.isNotBlank()) { Text(confirmLabel) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) } },
    )
}

/** A row of a bottom sheet: icon, text, optional supporting text and trailing control. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SheetItem(
    @DrawableRes icon: Int,
    headline: String,
    onClick: () -> Unit,
    supporting: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    ListItem(
        onClick = onClick,
        leadingContent = { MIcon(icon, null) },
        supportingContent = supporting?.let { { Text(it) } },
        trailingContent = trailing,
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    ) { Text(headline) }
}
