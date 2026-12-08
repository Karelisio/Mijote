package com.karelisio.mijote.platform

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withClip
import androidx.core.graphics.withTranslation
import com.karelisio.mijote.R
import com.karelisio.mijote.domain.Recipe
import com.karelisio.mijote.domain.data
import com.karelisio.mijote.domain.formatDuration
import com.karelisio.mijote.domain.formatIngredientLine
import com.karelisio.mijote.domain.scaleIngredient
import java.io.File
import kotlin.math.ceil
import kotlin.math.max

/** Theme colors (ARGB) of the card, taken from the app's color scheme. */
data class CardColors(
    val surface: Int,
    val onSurface: Int,
    val variant: Int,
    val primary: Int,
    val primaryContainer: Int,
    val onPrimaryContainer: Int,
)

private const val W = 1080
private const val H = 1350
private const val PAD = 56f
private const val PHOTO_H = 560f

/**
 * A 1080×1350 PNG recipe card (port of v1 `shareCard.ts`): photo (or a pot on the primary
 * container), title, servings · time · stars, ingredients in two columns, "Mijote" footer.
 * Written to `cache/share/` for [shareFile].
 */
fun renderRecipeCard(context: Context, r: Recipe, servings: Int, lang: String, colors: CardColors): File {
    val bitmap = createBitmap(W, H)
    val canvas = Canvas(bitmap)
    canvas.drawColor(colors.surface)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    // Photo (or illustrated placeholder)
    val photoRect = RectF(PAD, PAD, W - PAD, PAD + PHOTO_H)
    canvas.withClip(Path().apply { addRoundRect(photoRect, 48f, 48f, Path.Direction.CW) }) {
        val photo = r.photo?.let { decodePhoto(File(context.filesDir, it)) }
        if (photo != null) {
            val scale = max(photoRect.width() / photo.width, PHOTO_H / photo.height)
            val w = photo.width * scale
            val h = photo.height * scale
            val left = PAD + (photoRect.width() - w) / 2
            val top = PAD + (PHOTO_H - h) / 2
            drawBitmap(photo, null, RectF(left, top, left + w, top + h), paint)
            photo.recycle()
        } else {
            drawColor(colors.primaryContainer)
            drawPot(this, W / 2f, PAD + PHOTO_H / 2 + 30, 2.6f, colors.onPrimaryContainer)
        }
    }

    // Title
    var y = PAD + PHOTO_H + 88
    paint.color = colors.onSurface
    paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    paint.textSize = 64f
    for (line in wrap(paint, r.title, W - PAD * 2, 2)) {
        canvas.drawText(line, PAD, y, paint)
        y += 76
    }

    // Meta line
    val meta = mutableListOf(context.resources.getQuantityString(R.plurals.share_servings, servings, servings))
    val total = (r.prepMinutes ?: 0) + (r.cookMinutes ?: 0)
    if (total > 0) meta += "⏱ ${formatDuration(total)}"
    if (r.rating > 0) meta += "★".repeat(r.rating)
    paint.color = colors.primary
    paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    paint.isFakeBoldText = true
    paint.textSize = 34f
    canvas.drawText(meta.joinToString("  ·  "), PAD, y, paint)
    paint.isFakeBoldText = false
    y += 64

    // Ingredients in two columns
    val factor = if (r.servings > 0) servings.toDouble() / r.servings else 1.0
    val items = r.sections.flatMap { it.items }.map { formatIngredientLine(scaleIngredient(it.data(), factor), lang) }
    paint.color = colors.variant
    paint.textSize = 30f
    val colW = (W - PAD * 2 - 40) / 2
    val rowsAvail = ((H - y - 120) / 44).toInt()
    val maxItems = rowsAvail * 2
    val shown = if (items.size > maxItems) items.take(maxItems - 1) else items
    val perCol = ceil(shown.size / 2.0).toInt()
    shown.forEachIndexed { i, text ->
        val col = if (i < perCol) 0 else 1
        val row = if (col == 0) i else i - perCol
        canvas.drawText(wrap(paint, "• $text", colW, 1).firstOrNull().orEmpty(), PAD + col * (colW + 40), y + row * 44, paint)
    }
    if (items.size > shown.size) {
        canvas.drawText(context.getString(R.string.card_more_items, items.size - shown.size), PAD + colW + 40, y + (perCol - 1) * 44 + 44, paint)
    }

    // Footer
    drawPot(canvas, PAD + 26, H - 64f, 0.34f, colors.primary)
    paint.color = colors.primary
    paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    paint.textSize = 32f
    canvas.drawText(context.getString(R.string.app_name), PAD + 62, H - 52f, paint)

    val safe = r.title.replace(Regex("[^\\p{L}\\p{N}]+"), "-").take(40).ifEmpty { "recette" }
    val file = shareCacheFile(context, "$safe.png")
    file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    bitmap.recycle()
    return file
}

/** The photo scaled down to about the card's width; null when missing or unreadable. */
private fun decodePhoto(file: File): Bitmap? {
    if (!file.isFile) return null
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.path, bounds)
    var sample = 1
    while (bounds.outWidth / (sample * 2) >= W) sample *= 2
    return BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply { inSampleSize = sample })
}

/** Word-wraps [text] into at most [maxLines] lines, the last one ellipsized when cut. */
private fun wrap(paint: Paint, text: String, maxWidth: Float, maxLines: Int): List<String> {
    val words = text.split(Regex("\\s+")).filter { it.isNotEmpty() }
    val lines = mutableListOf<String>()
    var line = ""
    for (w in words) {
        val test = if (line.isEmpty()) w else "$line $w"
        if (paint.measureText(test) <= maxWidth) {
            line = test
            continue
        }
        if (line.isNotEmpty()) lines += line
        line = w
        if (lines.size == maxLines) break
    }
    if (line.isNotEmpty() && lines.size < maxLines) lines += line
    if (lines.size == maxLines && words.joinToString(" ") != lines.joinToString(" ")) {
        var last = lines[maxLines - 1]
        while (paint.measureText("$last…") > maxWidth && last.length > 1) last = last.dropLast(1)
        lines[maxLines - 1] = "$last…"
    }
    return lines
}

/** The Mijote pot: three steam curls, lid, knob, body and handles (v1 `drawPot`). */
private fun drawPot(canvas: Canvas, cx: Float, cy: Float, s: Float, color: Int) {
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
    canvas.withTranslation(cx, cy) {
        scale(s, s)
        drawPotShape(this, paint)
    }
}

private fun drawPotShape(canvas: Canvas, paint: Paint) {
    val stroke = Paint(paint).apply {
        style = Paint.Style.STROKE
        strokeWidth = 7f
        strokeCap = Paint.Cap.ROUND
    }
    for (x in listOf(-22f, 0f, 22f)) {
        canvas.drawPath(Path().apply { moveTo(x, -70f); cubicTo(x - 10, -60f, x + 10, -50f, x, -40f) }, stroke)
    }
    canvas.drawRoundRect(RectF(-60f, -26f, 60f, -12f), 7f, 7f, paint)
    canvas.drawCircle(0f, -32f, 8f, paint)
    canvas.drawRoundRect(RectF(-52f, -12f, 52f, 58f), 26f, 26f, paint)
    canvas.drawRoundRect(RectF(-72f, 0f, -48f, 16f), 8f, 8f, paint)
    canvas.drawRoundRect(RectF(48f, 0f, 72f, 16f), 8f, 8f, paint)
}
