package com.karelisio.mijote.domain

import java.text.Collator

/* Recipe list filters, as v1 (tag v1.2.0) `src/features/recipes/filter.ts`. */

data class RecipeFilters(
    val categories: List<String> = emptyList(),
    val maxMinutes: Int? = null,
    val tags: List<String> = emptyList(),
    val minRating: Int = 0,
    val favoritesOnly: Boolean = false,
)

val EMPTY_FILTERS = RecipeFilters()

fun totalMinutes(prepMinutes: Int?, cookMinutes: Int?): Int? =
    if (prepMinutes == null && cookMinutes == null) null else (prepMinutes ?: 0) + (cookMinutes ?: 0)

fun activeFilterCount(f: RecipeFilters): Int =
    f.categories.size + f.tags.size + (if (f.maxMinutes != null) 1 else 0) + (if (f.minRating > 0) 1 else 0) + (if (f.favoritesOnly) 1 else 0)

/**
 * Applies scope ("all" | "favorites" | collection id), filters and (optional) full-text ranking.
 * `searchIds` null = no text query; otherwise results follow its order.
 */
fun filterRecipes(
    all: List<RecipeSummary>,
    filters: RecipeFilters,
    scope: String,
    membership: Map<String, Set<String>>,
    searchIds: List<String>?,
): List<RecipeSummary> {
    val f = filters
    val inScope = if (scope == "all" || scope == "favorites") null else membership[scope] ?: emptySet()
    val favorites = f.favoritesOnly || scope == "favorites"
    val rank = searchIds?.withIndex()?.associate { (i, id) -> id to i }
    val out = all.filter { r ->
        when {
            rank != null && r.id !in rank -> false
            inScope != null && r.id !in inScope -> false
            favorites && !r.favorite -> false
            f.categories.isNotEmpty() && r.category !in f.categories -> false
            f.tags.isNotEmpty() && !f.tags.all { it in r.tags } -> false
            f.minRating > 0 && r.rating < f.minRating -> false
            f.maxMinutes != null -> totalMinutes(r.prepMinutes, r.cookMinutes)?.let { it <= f.maxMinutes } == true
            else -> true
        }
    }
    return if (rank != null) out.sortedBy { rank.getValue(it.id) } else out
}

fun <T> pickRandom(items: List<T>, rnd: () -> Double = Math::random): T? =
    if (items.isEmpty()) null else items.getOrNull((rnd() * items.size).toInt())

/** Order of the recipe list (v2: v1 only had the most recently updated first). */
enum class RecipeSort { RECENT, TITLE, RATING, TIME }

/**
 * [RecipeSort.RECENT] keeps the given order (most recent first, or best match while searching);
 * the others sort by title, rating (best first) or total time (quickest first, unknown last).
 */
fun sortRecipes(recipes: List<RecipeSummary>, sort: RecipeSort, collator: Collator = Collator.getInstance()): List<RecipeSummary> =
    when (sort) {
        RecipeSort.RECENT -> recipes
        RecipeSort.TITLE -> recipes.sortedWith { a, b -> collator.compare(a.title, b.title) }
        RecipeSort.RATING -> recipes.sortedByDescending { it.rating }
        RecipeSort.TIME -> recipes.sortedBy { totalMinutes(it.prepMinutes, it.cookMinutes) ?: Int.MAX_VALUE }
    }
