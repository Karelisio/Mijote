package com.karelisio.mijote.domain

import java.text.Collator

/* "What can I cook?", as v1 (tag v1.2.0) `src/features/recipes/cookWith.ts`. */

/** Always-available basics that should not count as "missing". */
private val STAPLES = listOf("sel", "poivre", "eau", "huile", "huile d olive", "sucre", "salt", "pepper", "water", "oil", "olive oil", "sugar")
    .map(::itemKey)

data class CookMatch(
    val recipe: RecipeSummary,
    val have: Int,
    val total: Int,
    val missing: List<String>,
    val score: Double,
)

private fun matches(ingredient: String, available: List<String>): Boolean {
    val key = itemKey(ingredient)
    val words = key.split(' ')
    return available.any { a -> key == a || a in words || (' ' in a && a in key) }
}

/** Ranks recipes by the share of (non-staple) ingredients already available. */
fun matchRecipes(recipes: List<RecipeSummary>, availableRaw: List<String>): List<CookMatch> {
    val available = availableRaw.map(::itemKey).filter { it.isNotEmpty() }
    if (available.isEmpty()) return emptyList()
    val out = mutableListOf<CookMatch>()
    for (recipe in recipes) {
        val needed = recipe.ingredientNames.distinct().filter { itemKey(it) !in STAPLES }
        if (needed.isEmpty()) continue
        val missing = needed.filter { !matches(it, available) }
        val have = needed.size - missing.size
        if (have == 0) continue
        // Coverage first, then fewer missing items, then favourites.
        val score = have.toDouble() / needed.size - missing.size * 0.01 + (if (recipe.favorite) 0.005 else 0.0)
        out += CookMatch(recipe, have, needed.size, missing, score)
    }
    return out.sortedByDescending { it.score }
}

/** Most frequent ingredient names across recipes, as suggestions. */
fun frequentIngredients(recipes: List<RecipeSummary>, limit: Int = 12): List<String> {
    val counts = LinkedHashMap<String, Pair<String, Int>>()
    for (r in recipes) {
        for (name in r.ingredientNames.distinct()) {
            val k = itemKey(name)
            if (k in STAPLES || k.length < 3) continue
            val e = counts[k]
            counts[k] = (e?.first ?: name) to ((e?.second ?: 0) + 1)
        }
    }
    val collator = Collator.getInstance()
    return counts.values
        .sortedWith { a, b -> if (a.second != b.second) b.second - a.second else collator.compare(a.first, b.first) }
        .take(limit)
        .map { normalizeText(it.first) }
}
