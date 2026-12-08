package com.karelisio.mijote.ui.cooking

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Timer progress ring ([progress] 0 → 1), full and in the tertiary color once [finished].
 * Kept simple on purpose: the bubbling ring and its animations come in milestone 9.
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
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = Stroke(strokeWidth.toPx(), cap = StrokeCap.Round)
            val inset = stroke.width / 2
            val arcSize = size.copy(width = size.width - stroke.width, height = size.height - stroke.width)
            val topLeft = Offset(inset, inset)
            drawArc(track, 0f, 360f, false, topLeft, arcSize, style = stroke)
            drawArc(color, -90f + 360f * (1f - left), 360f * left, false, topLeft, arcSize, style = stroke)
        }
        content()
    }
}
