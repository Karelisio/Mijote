package com.karelisio.mijote.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Port of v1 (tag v1.2.0) `tests/features/recipesFilter.test.ts`. */
class RecipesFilterTest {
    private fun r(
        id: String,
        ingredientNames: List<String> = emptyList(),
        tags: List<String> = emptyList(),
        prepMinutes: Int? = 10,
        cookMinutes: Int? = 20,
        rating: Int = 0,
        favorite: Boolean = false,
        category: String = "main",
    ) = RecipeSummary(
        id = id, title = id, servings = 4, prepMinutes = prepMinutes, cookMinutes = cookMinutes, difficulty = "easy",
        category = category, tags = tags, rating = rating, favorite = favorite, ingredientNames = ingredientNames,
    )

    private val all = listOf(
        r("omelette", ingredientNames = listOf("oeufs", "sel", "beurre"), tags = listOf("rapide"), prepMinutes = 5, cookMinutes = 5),
        r("quiche", ingredientNames = listOf("oeufs", "farine", "beurre", "lardons", "creme"), rating = 4, favorite = true),
        r("tarte", ingredientNames = listOf("farine", "beurre", "pommes", "sucre"), category = "dessert", cookMinutes = 60),
    )

    private fun filter(
        filters: RecipeFilters = EMPTY_FILTERS,
        scope: String = "all",
        membership: Map<String, Set<String>> = emptyMap(),
        searchIds: List<String>? = null,
    ) = filterRecipes(all, filters, scope, membership, searchIds).map { it.id }

    // filterRecipes

    @Test
    fun `applies category, time, tags, rating and favourites`() {
        assertEquals(listOf("tarte"), filter(RecipeFilters(categories = listOf("dessert"))))
        assertEquals(listOf("omelette", "quiche"), filter(RecipeFilters(maxMinutes = 30)))
        assertEquals(listOf("omelette"), filter(RecipeFilters(tags = listOf("rapide"))))
        assertEquals(listOf("quiche"), filter(RecipeFilters(minRating = 3)))
        assertEquals(listOf("quiche"), filter(RecipeFilters(favoritesOnly = true)))
        assertEquals(3, activeFilterCount(RecipeFilters(tags = listOf("a", "b"), minRating = 2)))
    }

    @Test
    fun `keeps full-text ranking order and collection scope`() {
        assertEquals(listOf("tarte", "omelette"), filter(searchIds = listOf("tarte", "omelette")))
        assertEquals(listOf("quiche"), filter(scope = "c1", membership = mapOf("c1" to setOf("quiche"))))
    }

    @Test
    fun `picks a random recipe`() {
        assertEquals("tarte", pickRandom(all) { 0.99 }?.id)
        assertNull(pickRandom(emptyList<RecipeSummary>()))
    }

    // matchRecipes

    @Test
    fun `ranks by coverage, ignoring staples like salt`() {
        val res = matchRecipes(all, listOf("Œufs", "beurre"))
        assertEquals(Triple(2, 2, emptyList<String>()), Triple(res[0].have, res[0].total, res[0].missing))
        assertEquals("omelette", res[0].recipe.id)
        assertEquals("quiche", res[1].recipe.id)
        assertEquals(listOf("farine", "lardons", "creme"), res[1].missing)
        assertTrue(res.map { it.recipe.id }.contains("tarte"))
    }

    @Test
    fun `returns nothing without ingredients`() = assertEquals(emptyList<CookMatch>(), matchRecipes(all, emptyList()))

    @Test
    fun `suggests frequent ingredients`() = assertEquals(listOf("beurre", "farine"), frequentIngredients(all, 2))

    @Test
    fun `keeps short names such as "ail" and "lait" in the suggestions`() {
        val recipes = listOf(
            r("aioli", ingredientNames = listOf("ail", "huile", "lait")),
            r("gratin", ingredientNames = listOf("ail", "lait", "pommes de terre")),
        )
        assertEquals(listOf("ail", "lait"), frequentIngredients(recipes, 2))
        assertEquals(2, matchRecipes(recipes, listOf("lait")).size)
    }
}
