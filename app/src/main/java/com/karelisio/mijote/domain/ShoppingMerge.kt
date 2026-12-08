package com.karelisio.mijote.domain

/* Shopping list merging with unit conversion, as v1 (tag v1.2.0) `src/features/shopping/merge.ts` (and the pure part of `store.ts`). */

data class ShoppingDraft(
    val name: String,
    val quantity: Double?,
    val unit: String,
    val aisle: String? = null,
    val note: String? = null,
    val recipeTitle: String? = null,
)

data class Amount(val quantity: Double?, val unit: String)

// Whole words only ("lait", "ail", "dessert" are not "la it", "a il", "de ssert"), longest
// alternatives first. No English "the": it would eat the French "thé" ("thé vert" → "vert").
private val LEADING = jsRegex("""^(?:(?:des|de|du|les|la|le|une|un|some|of|a)\s+|[dl]['’]\s*)+""")
private val PARENS = jsRegex("""\(.*?\)""")
private val NOT_KEY_CHARS = jsRegex("""[^a-z0-9\s-]""")
private val SPACES = jsRegex("""\s+""")
private val CHES = jsRegex("""[cs]hes$""")
private val S_OR_X = jsRegex("""(?:s|x)$""")

/** Canonical key for duplicate detection: accent-free, singular, no article. */
fun itemKey(name: String): String =
    normalizeText(name)
        .replace(PARENS, "")
        .replaceFirst(LEADING, "")
        .replace(NOT_KEY_CHARS, " ")
        .split(SPACES)
        .filter { it.isNotEmpty() }
        .joinToString(" ") { singular(it) }

private fun singular(w: String): String = when {
    w.length <= 3 -> w
    CHES.containsMatchIn(w) -> w.dropLast(2)
    S_OR_X.containsMatchIn(w) -> w.dropLast(1)
    else -> w
}

private enum class Family { MASS, METRIC_VOLUME, SPOON }

private class FamilyOf(val family: Family, val base: Double)

private fun familyOf(unit: String): FamilyOf? {
    val u = getUnit(unit) ?: return null
    return when (u.kind) {
        UnitKind.MASS -> FamilyOf(Family.MASS, u.base)
        UnitKind.VOLUME -> FamilyOf(if (u.rounding == Rounding.METRIC) Family.METRIC_VOLUME else Family.SPOON, u.base)
        UnitKind.COUNT -> null
    }
}

/** Can two quantities of these units be added together? */
fun compatible(a: String, b: String): Boolean {
    if (a == b) return true
    val fa = familyOf(a) ?: return false
    val fb = familyOf(b) ?: return false
    if (fa.family == fb.family) return true
    // Spoons can fold into a metric volume (1 c. à soupe d'huile + 20 cl d'huile).
    return setOf(fa.family, fb.family) == setOf(Family.METRIC_VOLUME, Family.SPOON)
}

private fun round2(n: Double): Double = Math.round(n * 100) / 100.0

/** Expresses large metric amounts in the bigger unit (1500 g → 1.5 kg, 100 cl → 1 l). */
private fun tidy(q: Amount): Amount {
    val quantity = q.quantity ?: return q
    val u = getUnit(q.unit)
    if (u == null || u.rounding != Rounding.METRIC) return q
    val base = quantity * u.base
    if (u.kind == UnitKind.MASS && q.unit != "kg" && base >= 1000) return Amount(round2(base / 1000), "kg")
    if (u.kind == UnitKind.VOLUME && q.unit != "l" && base >= 1000) return Amount(round2(base / 1000), "l")
    return q
}

/** Adds `b` to `a` (compatible units), converting units; picks a readable unit for the total. */
fun addQuantities(a: Amount, b: Amount): Amount {
    if (a.quantity == null) return Amount(b.quantity, if (b.quantity == null) a.unit.ifEmpty { b.unit } else b.unit)
    if (b.quantity == null) return a
    if (a.unit == b.unit) return tidy(Amount(round2(a.quantity + b.quantity), a.unit))
    val fa = familyOf(a.unit)!!
    val fb = familyOf(b.unit)!!
    val total = a.quantity * fa.base + b.quantity * fb.base
    if (fa.family == Family.MASS && fb.family == Family.MASS) {
        return if (total >= 1000) Amount(round2(total / 1000), "kg") else Amount(round2(total), "g")
    }
    if (fa.family == Family.SPOON && fb.family == Family.SPOON) {
        val target = if (fa.base >= fb.base) a.unit else b.unit
        return Amount(round2(total / getUnit(target)!!.base), target)
    }
    // metric volume (possibly with spoons)
    if (total >= 1000) return Amount(round2(total / 1000), "l")
    if ((a.unit == "cl" || b.unit == "cl") && total >= 10) return Amount(round2(total / 10), "cl")
    return Amount(round2(total), "ml")
}

/**
 * Merges drafts into an existing list: the same item (by key) with compatible units is summed;
 * checked items are not reused so re-shopping stays visible. `existing` is left untouched.
 */
fun mergeShopping(existing: List<ShoppingItem>, drafts: List<ShoppingDraft>, now: Long = System.currentTimeMillis()): List<ShoppingItem> {
    val out = existing.toMutableList()
    var position = out.fold(0) { m, i -> maxOf(m, i.position) }
    for (d in drafts) {
        val name = d.name.jsTrim()
        if (name.isEmpty()) continue
        val key = itemKey(name)
        val idx = out.indexOfFirst { !it.checked && itemKey(it.name) == key && compatible(it.unit, d.unit) }
        if (idx != -1) {
            val match = out[idx]
            val sum = addQuantities(Amount(match.quantity, match.unit), Amount(d.quantity, d.unit))
            val title = d.recipeTitle
            val note = d.note
            out[idx] = match.copy(
                quantity = sum.quantity,
                unit = sum.unit,
                recipeTitles = if (!title.isNullOrEmpty() && title !in match.recipeTitles) match.recipeTitles + title else match.recipeTitles,
                note = if (!note.isNullOrEmpty() && note !in match.note) (if (match.note.isNotEmpty()) "${match.note}, $note" else note) else match.note,
            )
            continue
        }
        out += ShoppingItem(
            id = newId(),
            name = name,
            quantity = d.quantity,
            unit = d.unit,
            aisle = d.aisle ?: guessAisle(name),
            note = d.note ?: "",
            checked = false,
            recipeTitles = listOfNotNull(d.recipeTitle?.takeIf { it.isNotEmpty() }),
            position = ++position,
            createdAt = now,
        )
    }
    return out
}

/** Deduplicates a standalone list of drafts (e.g. before sending to Mago). */
fun mergeDrafts(drafts: List<ShoppingDraft>): List<ShoppingItem> = mergeShopping(emptyList(), drafts, 0)

/** Result of adding drafts to the list: lines added or with a new quantity, and every line to save. */
data class DraftsAdded(val items: List<ShoppingItem>, val added: Int, val changed: List<ShoppingItem>)

/** v1 store `addDrafts`: a merge that only adds a recipe title or a note is saved but not counted. */
fun addDrafts(items: List<ShoppingItem>, drafts: List<ShoppingDraft>, now: Long = System.currentTimeMillis()): DraftsAdded {
    val before = items.associateBy { it.id }
    val after = mergeShopping(items, drafts, now)
    val added = after.count { a -> before[a.id].let { b -> b == null || b.quantity != a.quantity || b.unit != a.unit } }
    return DraftsAdded(after, added, after.filter { before[it.id] != it })
}

/** v1 store `restore`: puts removed items back, in position order. */
fun restoreItems(items: List<ShoppingItem>, restored: List<ShoppingItem>): List<ShoppingItem> {
    val ids = restored.map { it.id }.toSet()
    return (items.filter { it.id !in ids } + restored).sortedBy { it.position }
}

/** A recipe's ingredients as shopping drafts, scaled to [servings] (v1 `recipeToDrafts`). */
fun recipeToDrafts(recipe: Recipe, servings: Int = recipe.servings): List<ShoppingDraft> {
    val factor = if (recipe.servings > 0) servings.toDouble() / recipe.servings else 1.0
    return recipe.sections.flatMap { s ->
        s.items.map { i ->
            val scaled = scaleIngredient(i.data(), factor)
            ShoppingDraft(i.name, scaled.quantityMax ?: scaled.quantity, scaled.unit, note = "", recipeTitle = recipe.title)
        }
    }
}

/** A list line back to a draft, to share it or send it to Mago (v1 ShoppingPage `toDraft`). */
fun ShoppingItem.toDraft(): ShoppingDraft =
    ShoppingDraft(name, quantity, unit, aisle, note, recipeTitles.joinToString(", ").ifEmpty { null })

/** An item typed in the list ("2 citrons"), parsed like an ingredient line (v1 `addFromInput`); null when blank. */
fun manualDraft(input: String): ShoppingDraft? {
    val text = input.jsTrim()
    if (text.isEmpty()) return null
    val p = parseIngredientLine(text)
    val name = p.name.ifEmpty { text }
    return ShoppingDraft(name, p.quantity, p.unit, guessAisle(name), p.note)
}

private val AMOUNT_NUMBERS = jsRegex("""[\d\s.,/]+""")

/** The "quantity / unit" field of the item editor ("1,5 kg") → amount; blank → none (v1 `EditItemSheet`). */
fun parseItemAmount(input: String): Amount {
    val amount = input.jsTrim()
    if (amount.isEmpty()) return Amount(null, "")
    val parsed = parseIngredientLine("$amount x")
    return Amount(parsed.quantity, parsed.unit.ifEmpty { resolveUnit(input.replace(AMOUNT_NUMBERS, "")) ?: "" })
}
