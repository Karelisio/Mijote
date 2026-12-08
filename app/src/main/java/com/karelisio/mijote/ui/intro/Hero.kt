package com.karelisio.mijote.ui.intro

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.toPath
import com.karelisio.mijote.ui.common.MIcon
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Onboarding illustration: an expressive shape that morphs from page to page as the pager moves
 * ([position]: current page + offset, read only while drawing), its color and icon following.
 */
@Composable
fun MorphingHero(
    position: () -> Float,
    shapes: List<RoundedPolygon>,
    @DrawableRes icons: List<Int>,
    containers: List<Color>,
    contents: List<Color>,
    modifier: Modifier = Modifier,
    size: Dp = 200.dp,
) {
    val morphs = remember(shapes) { shapes.zipWithNext { a, b -> Morph(a, b) } }
    val last = shapes.lastIndex
    // Page pair and progress between them.
    fun step(): Pair<Int, Float> {
        val p = position().coerceIn(0f, last.toFloat())
        val from = p.toInt().coerceAtMost(last - 1)
        return from to p - from
    }
    val path = remember { Path() }
    val matrix = remember { Matrix() }
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(size).drawBehind {
                val (from, fraction) = step()
                path.rewind()
                path.addPath(morphs[from].toPath(fraction).asComposePath())
                matrix.reset()
                matrix.scale(this.size.width, this.size.height)
                path.transform(matrix)
                rotate((from + fraction) * 72f) { drawPath(path, lerp(containers[from], containers[from + 1], fraction)) }
            },
        )
        val iconSize = size * 0.4f
        icons.forEachIndexed { i, icon ->
            MIcon(
                icon,
                null,
                Modifier.size(iconSize).graphicsLayer {
                    val (from, fraction) = step()
                    val visible = when (i) {
                        from -> 1f - fraction
                        from + 1 -> fraction
                        else -> 0f
                    }
                    alpha = visible
                    scaleX = 0.6f + visible * 0.4f
                    scaleY = scaleX
                },
                tint = contents[i],
            )
        }
    }
}

/**
 * A shape that springs in (scale, quarter turn) with its icon popping a moment later, then gives
 * [wiggles] small shakes (a bell asking for attention). Finite: nothing keeps animating.
 */
@Composable
fun PopHero(
    @DrawableRes icon: Int,
    shape: Shape,
    container: Color,
    content: Color,
    modifier: Modifier = Modifier,
    size: Dp = 168.dp,
    wiggles: Int = 0,
    key: Any? = Unit,
) {
    val scale = remember(key) { Animatable(0.4f) }
    val turn = remember(key) { Animatable(-90f) }
    val iconScale = remember(key) { Animatable(0f) }
    val shake = remember(key) { Animatable(0f) }
    LaunchedEffect(key) {
        launch { scale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow)) }
        launch { turn.animateTo(0f, spring(Spring.DampingRatioLowBouncy, Spring.StiffnessVeryLow)) }
        delay(180)
        iconScale.animateTo(1f, spring(Spring.DampingRatioHighBouncy, Spring.StiffnessMediumLow))
        repeat(wiggles) {
            for (angle in listOf(14f, -12f, 8f, -4f, 0f)) shake.animateTo(angle, spring(stiffness = Spring.StiffnessHigh))
            delay(500)
        }
    }
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(size)
                .graphicsLayer { scaleX = scale.value; scaleY = scale.value; rotationZ = turn.value }
                .background(container, shape),
        )
        MIcon(
            icon,
            null,
            Modifier.size(size * 0.42f).graphicsLayer { scaleX = iconScale.value; scaleY = iconScale.value; rotationZ = shake.value },
            tint = content,
        )
    }
}
