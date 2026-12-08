package com.karelisio.mijote.ui.common

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.PathParser
import kotlin.math.PI
import kotlin.math.sin

/*
 * The app icon's pot (paths of res/drawable/ic_launcher_foreground.xml, viewport 1024), drawn in
 * the square 192..832 of that viewport, with three wisps of steam rising from it.
 */
private const val VIEW_MIN = 192f
private const val VIEW_SIZE = 640f
private const val STEAM_LOOP_MS = 2800
private const val STEAM_ALPHA = 0.55f

private val STEAM = listOf(
    "M456,464 C412,418 472,378 440,330 C416,294 452,272 450,246",
    "M512,464 C470,412 556,378 512,326 C476,284 522,256 512,230",
    "M568,464 C612,418 552,378 584,330 C608,294 572,272 574,246",
)

/** Where each wisp starts in the loop: shifted, so they never rise together. */
private val STEAM_OFFSETS = floatArrayOf(0f, 0.38f, 0.71f)

private val HANDLES = listOf("M348,612 C300,612 300,696 348,696", "M676,612 C724,612 724,696 676,696")
private const val BODY = "M382,556 C338,556 344,640 350,660 C358,740 402,794 512,794 C622,794 666,740 674,660 C680,640 686,556 642,556 Z"
private const val RIM = "M390,552 H634 A8,8 0 0 1 642,560 V560 A8,8 0 0 1 634,568 H390 A8,8 0 0 1 382,560 V560 A8,8 0 0 1 390,552 Z"
private const val LID = "M372,556 C372,528 424,512 512,512 C600,512 652,528 652,556 L652,574 C652,584 610,590 512,590 C414,590 372,584 372,574 Z"
private const val KNOB = "M536,502 A24,24 0 1,1 488,502 A24,24 0 1,1 536,502 Z"

private fun path(d: String): Path = PathParser().parsePathString(d).toPath()

private class PotPaths {
    val steam = STEAM.map(::path)
    val steamLengths = steam.map { p -> PathMeasure().apply { setPath(p, false) }.length }
    val handles = HANDLES.map(::path)
    val body = path(BODY)
    val rim = path(RIM)
    val lid = path(LID)
    val knob = path(KNOB)
    val measure = PathMeasure()
    val segment = Path()
}

/**
 * The Mijote pot with its steam: three wisps that rise, sway, fade and come back, each in its own
 * time. Static (the icon's steam) when motion is reduced. Colors follow the theme by default.
 */
@Composable
fun SteamPot(
    modifier: Modifier = Modifier,
    body: Color = MaterialTheme.colorScheme.primary,
    lid: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    steam: Color = MaterialTheme.colorScheme.onPrimaryContainer,
) {
    val paths = remember { PotPaths() }
    val rim = lerp(body, Color.White, 0.28f)
    val clock: State<Float>? = if (LocalReduceMotion.current) {
        null
    } else {
        rememberInfiniteTransition(label = "steam")
            .animateFloat(0f, 1f, infiniteRepeatable(tween(STEAM_LOOP_MS, easing = LinearEasing)), label = "steam-clock")
    }
    Canvas(modifier) {
        val k = size.minDimension / VIEW_SIZE
        withTransform({
            translate((size.width - size.minDimension) / 2, (size.height - size.minDimension) / 2)
            scale(k, k, pivot = Offset.Zero)
            translate(-VIEW_MIN, -VIEW_MIN)
        }) {
            val t = clock?.value
            if (t == null) {
                paths.steam.forEach { drawPath(it, steam.copy(alpha = steam.alpha * STEAM_ALPHA), style = Stroke(26f, cap = StrokeCap.Round)) }
            } else {
                drawSteam(paths, t, steam)
            }
            paths.handles.forEach { drawPath(it, lid, style = Stroke(34f, cap = StrokeCap.Round)) }
            drawPath(paths.body, body)
            drawPath(paths.rim, rim)
            drawPath(paths.lid, lid)
            drawPath(paths.knob, lid)
        }
    }
}

/**
 * Each wisp is a piece of its path that travels from the lid upwards (the paths start at the
 * bottom), drifting up and sideways, brightest halfway and gone at the top.
 */
private fun DrawScope.drawSteam(paths: PotPaths, t: Float, color: Color) {
    paths.steam.forEachIndexed { i, wisp ->
        val phase = (t + STEAM_OFFSETS[i]) % 1f
        val head = (phase * 1.4f).coerceAtMost(1f)
        val tail = (phase * 1.4f - 0.6f).coerceAtLeast(0f)
        if (head <= tail) return@forEachIndexed
        val length = paths.steamLengths[i]
        paths.segment.rewind()
        paths.measure.setPath(wisp, false)
        paths.measure.getSegment(tail * length, head * length, paths.segment, true)
        val alpha = sin(PI * phase).toFloat() * STEAM_ALPHA
        val sway = sin(2 * PI * (phase + i / 3f)).toFloat() * 10f
        translate(sway, -phase * 26f) {
            drawPath(paths.segment, color.copy(alpha = color.alpha * alpha), style = Stroke(26f * (1f - phase * 0.3f), cap = StrokeCap.Round))
        }
    }
}
