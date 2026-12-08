package com.karelisio.mijote.ui.common

import android.animation.ValueAnimator
import android.content.Context
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.toPath
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlinx.coroutines.delay

/*
 * Motion helpers. Every decorative animation of the app goes through [LocalReduceMotion]: when the
 * system asks for no animations, loops stop and things show in their final state.
 */

/**
 * True when the system asks for no animations: animator duration scale 0 (Accessibility "Remove
 * animations", developer options) or animators disabled (also by the battery saver, Android 8+).
 */
fun reduceMotion(context: Context): Boolean =
    Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f ||
        (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !ValueAnimator.areAnimatorsEnabled())

/** [reduceMotion], read again each time the screen comes back (the setting may have changed meanwhile). */
@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    var reduce by remember { mutableStateOf(reduceMotion(context)) }
    LifecycleResumeEffect(context) {
        reduce = reduceMotion(context)
        onPauseOrDispose { }
    }
    return reduce
}

/** Provided by the theme ([com.karelisio.mijote.ui.theme.MijoteTheme]) from [rememberReduceMotion]. */
val LocalReduceMotion = staticCompositionLocalOf { false }

/**
 * A scale that pops each time [key] changes (not at the first composition): it drops to [from] and
 * springs back to 1 with a small overshoot, after [delayMs]. Always 1 when motion is reduced.
 */
@Composable
fun rememberPop(key: Any?, from: Float = 0.7f, delayMs: Long = 0): Animatable<Float, AnimationVector1D> {
    val reduce = LocalReduceMotion.current
    val scale = remember { Animatable(1f) }
    val last = remember { arrayOf(key) }
    LaunchedEffect(key) {
        if (last[0] == key) return@LaunchedEffect
        last[0] = key
        if (reduce) return@LaunchedEffect
        delay(delayMs)
        scale.snapTo(from)
        scale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium))
    }
    return scale
}

/** Scales the element by [scale] (from [rememberPop]), read while drawing only. */
fun Modifier.scaledBy(scale: Animatable<Float, AnimationVector1D>): Modifier = graphicsLayer {
    scaleX = scale.value
    scaleY = scale.value
}

/**
 * Appearance of the [index]th item of a list shown for the first time ([play]): it fades in and
 * rises, a little after the one before it. Fully visible at once otherwise.
 */
@Composable
fun rememberAppear(index: Int, play: Boolean): Animatable<Float, AnimationVector1D> {
    val reduce = LocalReduceMotion.current
    val animate = play && !reduce
    val progress = remember { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (progress.value < 1f) {
            delay(index * 45L)
            progress.animateTo(1f, spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMediumLow))
        }
    }
    return progress
}

/** Fade and rise of [rememberAppear]. */
fun Modifier.appear(progress: Animatable<Float, AnimationVector1D>): Modifier = graphicsLayer {
    alpha = progress.value
    translationY = (1f - progress.value) * 28.dp.toPx()
}

/**
 * [count] shown by [content], the new value rolling in from below when it grows (from above when it
 * shrinks), like a mechanical counter. A plain swap when motion is reduced.
 */
@Composable
fun AnimatedCount(count: Int, modifier: Modifier = Modifier, content: @Composable (Int) -> Unit) {
    if (LocalReduceMotion.current) {
        Box(modifier) { content(count) }
        return
    }
    AnimatedContent(
        targetState = count,
        modifier = modifier,
        transitionSpec = {
            val up = targetState > initialState
            (slideInVertically(spring(stiffness = Spring.StiffnessMediumLow)) { if (up) it else -it } + fadeIn()) togetherWith
                (slideOutVertically(spring(stiffness = Spring.StiffnessMediumLow)) { if (up) -it else it } + fadeOut())
        },
        label = "count",
    ) { content(it) }
}

/**
 * Text struck through by a line drawn from left to right, line after line, when [struck] becomes
 * true, and taken back the same way when it becomes false; its color dims along.
 */
@Composable
fun StrikeText(
    text: AnnotatedString,
    struck: Boolean,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = LocalContentColor.current,
    struckColor: Color = color,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    val reduce = LocalReduceMotion.current
    val progress by animateFloatAsState(
        if (struck) 1f else 0f,
        if (reduce) snap() else tween(360, easing = FastOutSlowInEasing),
        label = "strike",
    )
    val textColor by animateColorAsState(if (struck) struckColor else color, if (reduce) snap() else tween(360), label = "strike-color")
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    Text(
        text,
        modifier.drawWithContent {
            drawContent()
            val l = layout ?: return@drawWithContent
            if (progress <= 0f) return@drawWithContent
            val widths = FloatArray(l.lineCount) { l.getLineRight(it) - l.getLineLeft(it) }
            var left = widths.sum() * progress
            for (line in 0 until l.lineCount) {
                if (left <= 0f) break
                val w = minOf(widths[line], left)
                val y = l.getLineTop(line) + (l.getLineBottom(line) - l.getLineTop(line)) * 0.54f
                val x = l.getLineLeft(line)
                drawLine(textColor, Offset(x, y), Offset(x + w, y), strokeWidth = 1.6.dp.toPx(), cap = StrokeCap.Round)
                left -= w
            }
        },
        color = textColor,
        style = style,
        maxLines = maxLines,
        overflow = overflow,
        onTextLayout = { layout = it },
    )
}

/**
 * A [color] background in the shape of [morph] at [progress] (0: its start shape, 1: its end
 * shape; read while drawing only), for the expressive shapes that change with a state.
 */
fun Modifier.morphBackground(morph: Morph, progress: () -> Float, color: Color): Modifier = drawWithCache {
    val path = Path()
    val matrix = Matrix()
    onDrawBehind {
        path.rewind()
        path.addPath(morph.toPath(progress()).asComposePath())
        matrix.reset()
        matrix.scale(size.width, size.height)
        path.transform(matrix)
        drawPath(path, color)
    }
}

/**
 * [text] whose changed characters roll vertically, each on its own (a countdown's seconds), aligned
 * from the end so that "10:00" → "9:59" rolls the right digits. Digits are tabular, so that the
 * width does not jump. Plain text when motion is reduced.
 */
@Composable
fun RollingText(text: String, modifier: Modifier = Modifier, style: TextStyle = LocalTextStyle.current, countingDown: Boolean = true) {
    val tabular = style.copy(fontFeatureSettings = "tnum")
    if (LocalReduceMotion.current) {
        Text(text, modifier, style = tabular)
        return
    }
    Row(modifier) {
        text.forEachIndexed { i, char ->
            key(text.length - i) {
                AnimatedContent(
                    targetState = char,
                    transitionSpec = {
                        val from = if (countingDown) -1 else 1
                        (slideInVertically { it * from } + fadeIn()) togetherWith (slideOutVertically { -it * from } + fadeOut())
                    },
                    label = "rolling-char",
                ) { Text(it.toString(), style = tabular) }
            }
        }
    }
}
