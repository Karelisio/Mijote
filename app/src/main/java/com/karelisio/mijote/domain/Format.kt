package com.karelisio.mijote.domain

import java.math.BigDecimal
import java.math.RoundingMode

/* Quantities and recipes as text, as v1 (tag v1.2.0) `src/features/recipes/format.ts`. */

/** "1,4 Mo" / "1.4 MB" (JS `toFixed(1)`: half-up on the exact binary value). */
fun formatMegabytes(bytes: Long, lang: String): String {
    val size = BigDecimal(bytes / 1024.0 / 1024.0).setScale(1, RoundingMode.HALF_UP).toPlainString()
    return if (lang == "fr") "${size.replace('.', ',')} Mo" else "$size MB"
}

/** "250 g", "2–3", "1 ½ c. à soupe", "". */
fun formatAmount(quantity: Double?, quantityMax: Double?, unit: String, lang: String): String {
    if (quantity == null) return if (unit.isNotEmpty() && getUnit(unit) == null) unit else ""
    var q = formatQuantity(quantity, lang, unit)
    if (quantityMax != null && quantityMax != quantity) q += "–${formatQuantity(quantityMax, lang, unit)}"
    if (unit.isEmpty()) return q
    val label = if (getUnit(unit) != null) formatUnit(unit, quantityMax ?: quantity, lang) else unit
    return "$q $label"
}

fun formatAmount(i: IngredientData, lang: String) = formatAmount(i.quantity, i.quantityMax, i.unit, lang)

/** One-line human text: "250 g farine (tamisée)". */
fun formatIngredientLine(i: IngredientData, lang: String): String {
    val amount = formatAmount(i, lang)
    val note = if (i.note.isNotEmpty()) " (${i.note})" else ""
    return "${if (amount.isNotEmpty()) "$amount " else ""}${i.name}$note"
}

/** UI labels of the shared recipe text (strings.xml in the app; v1 `share.*`, `recipe.prep|cook`). */
data class ShareLabels(
    val servings: (Int) -> String,
    val prep: String,
    val cook: String,
    val ingredients: String,
    val steps: String,
    val notes: String,
    val footer: String,
)

/** Plain-text version of a recipe for sharing, scaled to `servings`. */
fun recipeToText(r: Recipe, labels: ShareLabels, lang: String, servings: Int = r.servings): String {
    val factor = if (r.servings > 0) servings.toDouble() / r.servings else 1.0
    val lines = mutableListOf("🍲 ${r.title}", "")
    val meta = mutableListOf(labels.servings(servings))
    r.prepMinutes?.takeIf { it != 0 }?.let { meta += "${labels.prep} $it min" }
    r.cookMinutes?.takeIf { it != 0 }?.let { meta += "${labels.cook} $it min" }
    lines += listOf(meta.joinToString(" · "), "", "🧺 ${labels.ingredients}")
    for (s in r.sections) {
        if (s.name.isNotEmpty()) lines += listOf("", "${s.name} :")
        for (i in s.items) lines += "• ${formatIngredientLine(scaleIngredient(i.data(), factor), lang)}"
    }
    lines += listOf("", "👩‍🍳 ${labels.steps}")
    r.steps.forEachIndexed { idx, s -> lines += "${idx + 1}. ${s.text}" }
    if (r.notes.jsTrim().isNotEmpty()) lines += listOf("", "📝 ${labels.notes}", r.notes.jsTrim())
    if (!r.sourceUrl.isNullOrEmpty()) lines += listOf("", r.sourceUrl)
    lines += listOf("", "— ${labels.footer}")
    return lines.joinToString("\n")
}
