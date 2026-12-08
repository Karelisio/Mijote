package com.karelisio.mijote.ui.cooking

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.karelisio.mijote.ui.common.LocalReduceMotion
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private const val MAX_BUBBLES = 14
private const val LOOP_MS = 3000

/** A bubble: across the ring ([x], -1..1 of the inner radius), size, rises [speed] times a loop. */
private class Bubble(val x: Float, val radius: Float, val speed: Int, val phase: Float)

/** Always the same bubbles (fixed seed), so that a ring does not reshuffle when it recomposes. */
private val BUBBLES = Random(7).let { r ->
    List(MAX_BUBBLES) { Bubble(r.nextFloat() * 1.3f - 0.65f, 0.05f + r.nextFloat() * 0.06f, 1 + r.nextInt(3), r.nextFloat()) }
}

/**
 * Timer progress ring ([progress] 0 → 1), full and in the tertiary color once [finished]. Bubbles
 * rise inside it, more and more as the time passes; once finished it boils: livelier bubbles and
 * a slight throb of the ring. Still (bubbles in place) when motion is reduced.
 */
@Composable
fun TimerRing(
    progress: Float,
    finished: Boolean,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 6.dp,
    content: @Composable BoxScope.() -> Unit = {},
) {
    // The part of the ring left: it empties clockwise from the top, and is full again once finished.
    val left by animateFloatAsState(if (finished) 1f else 1f - progress.coerceIn(0f, 1f), label = "timer-ring")
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    val color = if (finished) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
    val bubbles = (if (finished) 1f else progress.coerceIn(0f, 1f)) * MAX_BUBBLES
    val clock: State<Float>? = if (LocalReduceMotion.current) {
        null
    } else {
        rememberInfiniteTransition(label = "timer-bubbles")
            .animateFloat(0f, 1f, infiniteRepeatable(tween(LOOP_MS, easing = LinearEasing)), label = "timer-clock")
    }
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(
            Modifier.fillMaxSize().graphicsLayer {
                // Boiling: the ring throbs (twice a second) and trembles a little.
                val t = clock?.value
                if (finished && t != null) {
                    val throb = 1f + 0.03f * sin(2 * PI * t * 6).toFloat()
                    scaleX = throb
                    scaleY = throb
                    translationX = sin(2 * PI * t * 33).toFloat() * 0.7.dp.toPx()
                }
            },
        ) {
            val stroke = Stroke(strokeWidth.toPx(), cap = StrokeCap.Round)
            val inset = stroke.width / 2
            val arcSize = size.copy(width = size.width - stroke.width, height = size.height - stroke.width)
            val topLeft = Offset(inset, inset)
            drawBubbles(clock?.value ?: 0f, bubbles, if (finished) 2 else 1, color.copy(alpha = if (finished) 0.45f else 0.3f), stroke.width)
            drawArc(track, 0f, 360f, false, topLeft, arcSize, style = stroke)
            drawArc(color, -90f + 360f * (1f - left), 360f * left, false, topLeft, arcSize, style = stroke)
        }
        content()
    }
}

/**
 * The first [count] bubbles (the last one fading in) rise from the bottom of the disc inside the
 * ring and fade out near the top; [pace] 2 makes them go twice as fast (a whole number keeps the
 * loop seamless).
 */
private fun DrawScope.drawBubbles(t: Float, count: Float, pace: Int, color: Color, ringWidth: Float) {
    val inner = size.minDimension / 2 - ringWidth * 1.4f
    if (inner <= 0f || count <= 0f) return
    BUBBLES.forEachIndexed { i, b ->
        val appear = (count - i).coerceIn(0f, 1f)
        if (appear <= 0f) return
        val p = (t * b.speed * pace + b.phase) % 1f
        val r = b.radius * inner
        val y = inner - r - p * 2 * (inner - r)
        val x = b.x * inner
        // Only inside the disc.
        if (x * x + y * y > (inner - r) * (inner - r)) return@forEachIndexed
        val fade = (1f - p) * minOf(1f, p * 6f)
        drawCircle(color.copy(alpha = color.alpha * fade * appear), r, center + Offset(x, y))
    }
}
