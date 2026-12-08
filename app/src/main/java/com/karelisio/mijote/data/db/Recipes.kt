package com.karelisio.mijote.data.db

import com.karelisio.mijote.domain.Ingredient
import com.karelisio.mijote.domain.IngredientSection
import com.karelisio.mijote.domain.Recipe
import com.karelisio.mijote.domain.RecipeSummary
import com.karelisio.mijote.domain.ShoppingItem
import com.karelisio.mijote.domain.Step
import com.karelisio.mijote.domain.normalizeText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.ln

/** Rows ↔ domain objects, as the v1 repositories (`assembleRecipe`, `saveRecipeTx`, shopping `map`). */

/** Builds a recipe from its rows (children in position order); ingredients of no known section go to the first. */
fun assembleRecipe(
    row: RecipeEntity,
    sections: List<SectionEntity>,
    ingredients: List<IngredientEntity>,
    steps: List<StepEntity>,
    tags: List<RecipeTagName>,
): Recipe {
    val ids = sections.map { it.id }.ifEmpty { listOf("${row.id}-default") }
    val items = ids.associateWith { mutableListOf<Ingredient>() }
    for (i in ingredients) {
        val target = i.sectionId?.takeIf { it.isNotEmpty() }?.let { items[it] } ?: items.getValue(ids[0])
        target += Ingredient(i.id, i.quantity, i.quantityMax, i.unit, i.name, i.note)
    }
    val secs = if (sections.isEmpty()) {
        listOf(IngredientSection(ids[0], "", items.getValue(ids[0])))
    } else {
        sections.map { IngredientSection(it.id, it.name, items.getValue(it.id)) }
    }
    return Recipe(
        id = row.id,
        title = row.title,
        photo = row.photo,
        servings = row.servings,
        prepMinutes = row.prepMinutes,
        cookMinutes = row.cookMinutes,
        difficulty = row.difficulty,
        category = row.category,
        sourceUrl = row.sourceUrl,
        notes = row.notes,
        rating = row.rating,
        favorite = row.favorite == 1,
        cookedCount = row.cookedCount,
        lastCookedAt = row.lastCookedAt,
        createdAt = row.createdAt,
        updatedAt = row.updatedAt,
        tags = tags.map { it.name },
        sections = secs,
        steps = steps.map { Step(it.id, it.text) },
    )
}

internal fun RecipeEntity.toSummary(tags: List<String>, ingredientNames: List<String>) = RecipeSummary(
    id = id,
    title = title,
    photo = photo,
    servings = servings,
    prepMinutes = prepMinutes,
    cookMinutes = cookMinutes,
    difficulty = difficulty,
    category = category,
    sourceUrl = sourceUrl,
    rating = rating,
    favorite = favorite == 1,
    cookedCount = cookedCount,
    lastCookedAt = lastCookedAt,
    createdAt = createdAt,
    updatedAt = updatedAt,
    tags = tags,
    ingredientNames = ingredientNames,
)

internal fun Recipe.toEntity(createdAt: Long) = RecipeEntity(
    id = id,
    title = title.trim(),
    photo = photo,
    servings = servings,
    prepMinutes = prepMinutes,
    cookMinutes = cookMinutes,
    difficulty = difficulty,
    category = category,
    sourceUrl = sourceUrl,
    notes = notes,
    rating = rating,
    favorite = if (favorite) 1 else 0,
    cookedCount = cookedCount,
    lastCookedAt = lastCookedAt,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

/** Section and ingredient rows of a recipe: names trimmed, unnamed ingredients dropped, one position sequence. */
internal fun childRows(r: Recipe): Pair<List<SectionEntity>, List<IngredientEntity>> {
    var pos = 0
    val ingredients = mutableListOf<IngredientEntity>()
    val sections = r.sections.mapIndexed { si, s ->
        for (i in s.items) {
            if (i.name.isBlank()) continue
            ingredients += IngredientEntity(i.id, r.id, s.id, pos++, i.quantity, i.quantityMax, i.unit, i.name.trim(), i.note.trim())
        }
        SectionEntity(s.id, r.id, s.name.trim(), si)
    }
    return sections to ingredients
}

/** The index stores `normalizeText` output, like the queries of `buildFtsQuery`. */
internal fun ftsRow(id: String, title: String, ingredients: List<String>, tags: List<String>) = RecipeFtsEntity(
    recipeId = id,
    title = normalizeText(title),
    ingredients = ingredients.joinToString(" \n ") { normalizeText(it) },
    tags = normalizeText(tags.joinToString(" ")),
)

/** Okapi BM25 from `matchinfo(…, 'pcnalx')`, computed like FTS5 `bm25()` (higher = better here). */
internal fun bm25(info: ByteArray, weights: DoubleArray, k1: Double = 1.2, b: Double = 0.75): Double {
    val m = ByteBuffer.wrap(info).order(ByteOrder.nativeOrder()).asIntBuffer()
    val phrases = m[0]
    val columns = m[1]
    val rows = m[2].toDouble()
    var score = 0.0
    for (c in 0 until columns) {
        val weight = weights.getOrElse(c) { 0.0 }
        if (weight == 0.0) continue
        val avgLength = m[3 + c].toDouble().coerceAtLeast(1.0)
        val length = m[3 + columns + c].toDouble()
        for (p in 0 until phrases) {
            val x = 3 + 2 * columns + 3 * (p * columns + c)
            val hits = m[x].toDouble()
            if (hits == 0.0) continue
            val docs = m[x + 2].toDouble()
            val idf = ln((rows - docs + 0.5) / (docs + 0.5)).coerceAtLeast(1e-6)
            score += weight * idf * hits * (k1 + 1) / (hits + k1 * (1 - b + b * length / avgLength))
        }
    }
    return score
}

/** recipe_titles JSON → titles; anything unreadable gives an empty list, as v1 `parseTitles`. */
internal fun parseTitles(s: String): List<String> = try {
    (Json.parseToJsonElement(s) as? JsonArray).orEmpty()
        .mapNotNull { (it as? JsonPrimitive)?.takeIf { p -> p.isString }?.content }
} catch (_: Exception) {
    emptyList()
}

internal fun titlesJson(titles: List<String>): String = JsonArray(titles.map { JsonPrimitive(it) }).toString()

internal fun ShoppingItemEntity.toDomain() = ShoppingItem(
    id = id,
    name = name,
    quantity = quantity,
    unit = unit,
    aisle = aisle,
    note = note,
    checked = checked == 1,
    recipeTitles = parseTitles(recipeTitles),
    position = position,
    createdAt = createdAt,
)

internal fun ShoppingItem.toEntity() = ShoppingItemEntity(
    id = id,
    name = name,
    quantity = quantity,
    unit = unit,
    aisle = aisle,
    note = note,
    checked = if (checked) 1 else 0,
    recipeTitles = titlesJson(recipeTitles),
    position = position,
    createdAt = createdAt,
)
