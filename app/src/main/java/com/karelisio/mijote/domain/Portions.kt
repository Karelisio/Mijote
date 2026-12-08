package com.karelisio.mijote.domain

import kotlin.math.abs
import kotlin.math.floor

/* Scaling quantities to a number of servings, as v1 (tag v1.2.0) `src/features/recipes/portions.ts`. */

private val FRACTIONS = listOf(0.125 to "⅛", 0.25 to "¼", 1.0 / 3 to "⅓", 0.5 to "½", 2.0 / 3 to "⅔", 0.75 to "¾")

private fun clean(n: Double): Double = Math.round(n * 1e6) / 1e6

/** Rounding step for a metric amount in g or ml: 1,5 g, 12 g, 125 g, 330 g, 1,65 kg. */
private fun metricStep(base: Double): Double = when {
    base < 1 -> 0.1
    base < 10 -> 0.5
    base < 25 -> 1.0
    base < 250 -> 5.0
    base < 1000 -> 10.0
    else -> 50.0
}

/**
 * Rounds a scaled quantity to something a cook would actually measure:
 * - metric mass/volume: rounded in g / ml whatever the unit (0,25 kg stays 250 g, not 0,3 kg)
 * - spoons/cups & free units: nearest ¼ (or ⅓ when closer)
 * - countable items (eggs, cloves…): nearest ½ below 3, whole numbers above
 */
fun roundSmart(value: Double, unit: String): Double {
    if (value <= 0) return 0.0
    val def = getUnit(unit)
    val family = def?.rounding ?: if (unit.isNotEmpty()) Rounding.SPOON else Rounding.WHOLE
    if (family == Rounding.METRIC && def != null) {
        val base = value * def.base
        val step = metricStep(base)
        return clean(maxOf(step, jsRound(base / step) * step) / def.base)
    }
    if (family == Rounding.WHOLE && value >= 3) return jsRound(value)
    // eggs, onions, cloves…: halves are fine under 3, never zero
    if (family == Rounding.WHOLE) return maxOf(0.5, jsRound(value * 2) / 2)
    // spoons, cups, pinches: quarter or third, whichever is closer
    val whole = floor(value)
    val frac = value - whole
    var best = 0.0
    var bestDiff = frac
    for (f in listOf(0.25, 1.0 / 3, 0.5, 2.0 / 3, 0.75, 1.0)) {
        val d = abs(frac - f)
        if (d < bestDiff - 1e-9) {
            best = f
            bestDiff = d
        }
    }
    val r = whole + best
    return if (r == 0.0) 0.25 else r
}

fun scaleQuantity(q: Double?, factor: Double, unit: String): Double? = when {
    q == null -> null
    factor == 1.0 -> q
    else -> roundSmart(q * factor, unit)
}

/**
 * Readable metric unit for an amount of `base` g or ml: kg / l from 1000; once scaled, smaller
 * units below that (0,25 kg → 250 g, 0,125 l → 12,5 cl, 0,5 cl → 5 ml). As typed otherwise.
 */
private fun metricDisplayUnit(base: Double, unit: String, kind: UnitKind, scaled: Boolean): String = when {
    base >= 1000 -> if (kind == UnitKind.MASS) "kg" else "l"
    !scaled -> unit
    kind == UnitKind.MASS -> if (base >= 1 || unit != "mg") "g" else "mg"
    // French recipes count liquids in cl; ml for the smallest amounts or when written in ml.
    else -> if (unit == "ml" || base < 10) "ml" else "cl"
}

/** 1.5 → "1 ½", 0.333 → "⅓", 250 → "250", 1.25 kg → "1,25" (fr). */
fun formatQuantity(q: Double, lang: String, unit: String = ""): String {
    val def = getUnit(unit)
    if (def == null || def.rounding != Rounding.METRIC) {
        val whole = floor(q + 1e-9)
        val frac = q - whole
        if (frac < 0.02) return whole.toJsString()
        val match = FRACTIONS.firstOrNull { (v, _) -> abs(v - frac) < 0.02 }
        if (match != null) return if (whole > 0) "${whole.toJsString()} ${match.second}" else match.second
    }
    val s = (Math.round(q * 100) / 100.0).toJsString()
    return if (lang == "fr") s.replaceFirst('.', ',') else s
}

fun scaleIngredient(i: IngredientData, factor: Double): IngredientData {
    val quantity = scaleQuantity(i.quantity, factor, i.unit)
    val quantityMax = scaleQuantity(i.quantityMax, factor, i.unit)
    val def = getUnit(i.unit)
    val scaled = factor != 1.0
    if (quantity == null || def == null || def.rounding != Rounding.METRIC || def.kind == UnitKind.COUNT) {
        return i.copy(quantity = quantity, quantityMax = quantityMax)
    }
    if (!scaled && quantityMax != null) return i.copy(quantity = quantity, quantityMax = quantityMax)
    val unit = metricDisplayUnit((quantityMax ?: quantity) * def.base, i.unit, def.kind, scaled)
    if (unit == i.unit) return i.copy(quantity = quantity, quantityMax = quantityMax)
    val ratio = def.base / getUnit(unit)!!.base
    return i.copy(quantity = clean(quantity * ratio), quantityMax = quantityMax?.let { clean(it * ratio) }, unit = unit)
}
