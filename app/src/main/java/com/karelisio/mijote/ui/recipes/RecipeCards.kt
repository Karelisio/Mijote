package com.karelisio.mijote.ui.recipes

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.karelisio.mijote.R
import com.karelisio.mijote.domain.RecipeSummary
import com.karelisio.mijote.domain.formatDuration
import com.karelisio.mijote.domain.totalMinutes
import com.karelisio.mijote.ui.common.LocalReduceMotion
import com.karelisio.mijote.ui.common.MIcon
import com.karelisio.mijote.ui.common.rememberPop
import com.karelisio.mijote.ui.common.scaledBy
import com.karelisio.mijote.ui.common.RecipeImage
import com.karelisio.mijote.ui.common.SharedElement
import com.karelisio.mijote.ui.common.categoryLabel
import com.karelisio.mijote.ui.common.photoKey
import com.karelisio.mijote.ui.common.titleKey

/** Grid card: a big photo first, then the title and time / rating. */
@Composable
fun RecipeCard(r: RecipeSummary, onClick: () -> Unit, onFavorite: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = modifier.pressScale(interaction),
        interactionSource = interaction,
    ) {
        Box(Modifier.padding(6.dp)) {
            SharedElement(photoKey(r.id), Modifier.fillMaxWidth().aspectRatio(0.9f).clip(RoundedCornerShape(22.dp)), corner = 22.dp) {
                RecipeImage(r.photo, r.category)
            }
            FavoriteButton(r.favorite, onFavorite, Modifier.align(Alignment.TopEnd).padding(6.dp))
        }
        Column(Modifier.padding(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SharedElement(titleKey(r.id), bounds = true) {
                Text(
                    r.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Meta(r, showCategory = false)
        }
    }
}

/** List row: thumbnail, title, time / rating / category, favorite. */
@Composable
fun RecipeRow(r: RecipeSummary, onClick: () -> Unit, onFavorite: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = modifier.pressScale(interaction),
        interactionSource = interaction,
    ) {
        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            SharedElement(photoKey(r.id), Modifier.size(88.dp).clip(RoundedCornerShape(20.dp)), corner = 20.dp) {
                RecipeImage(r.photo, r.category, iconSize = 24.dp)
            }
            Column(Modifier.weight(1f).padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SharedElement(titleKey(r.id), bounds = true) {
                    Text(
                        r.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Meta(r, showCategory = true)
            }
            FavoriteButton(r.favorite, onFavorite, tonal = false)
        }
    }
}

@Composable
private fun Meta(r: RecipeSummary, showCategory: Boolean) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val style = MaterialTheme.typography.labelLarge
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        totalMinutes(r.prepMinutes, r.cookMinutes)?.let {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                MIcon(R.drawable.ic_schedule, null, Modifier.size(16.dp), tint = muted)
                Text(formatDuration(it), style = style, color = muted)
            }
        }
        if (r.rating > 0) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                MIcon(R.drawable.ic_star_filled, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.tertiary)
                Text(r.rating.toString(), style = style, color = muted)
            }
        }
        if (showCategory) {
            Text(stringResource(categoryLabel(r.category)), style = style, color = muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun FavoriteButton(favorite: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier, tonal: Boolean = true) {
    val label = stringResource(if (favorite) R.string.recipe_unfavorite else R.string.recipe_favorite)
    val tint = if (favorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    // The heart pops when it fills (or empties).
    val pop = rememberPop(favorite, from = 0.5f)
    val button = @Composable {
        IconToggleButton(checked = favorite, onCheckedChange = { onToggle() }) {
            MIcon(if (favorite) R.drawable.ic_favorite_filled else R.drawable.ic_favorite, label, Modifier.scaledBy(pop), tint = tint)
        }
    }
    if (tonal) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f), modifier = modifier) { button() }
    } else {
        Box(modifier) { button() }
    }
}

/** Cards sink a little while pressed and spring back when released. */
@Composable
private fun Modifier.pressScale(interaction: MutableInteractionSource): Modifier {
    val pressed by interaction.collectIsPressedAsState()
    val reduce = LocalReduceMotion.current
    val scale by animateFloatAsState(
        if (pressed && !reduce) 0.96f else 1f,
        spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
        label = "card-press",
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
