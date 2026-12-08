package com.karelisio.mijote.domain

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonEncoder
import kotlinx.serialization.json.JsonPrimitive

/* Domain model, field for field the v1 (tag v1.2.0) `src/db/types.ts` (and the JSON of the v1 backup). */

val CATEGORIES = listOf("starter", "main", "side", "dessert", "breakfast", "snack", "drink", "sauce", "bread", "other")
val DIFFICULTIES = listOf("easy", "medium", "hard")
val MEAL_SLOTS = listOf("breakfast", "lunch", "dinner")

/** A JavaScript number: whole values are written without decimals (`250`, not `250.0`), as v1. */
object JsNumberSerializer : KSerializer<Double> {
    override val descriptor = PrimitiveSerialDescriptor("JsNumber", PrimitiveKind.DOUBLE)

    override fun serialize(encoder: Encoder, value: Double) {
        val whole = value % 1.0 == 0.0 && kotlin.math.abs(value) < 9.007199254740992E15
        if (encoder is JsonEncoder && whole) encoder.encodeJsonElement(JsonPrimitive(value.toLong()))
        else encoder.encodeDouble(value)
    }

    override fun deserialize(decoder: Decoder): Double = decoder.decodeDouble()
}

/** A structured ingredient; `unit` is a canonical unit key when recognised, else free text. */
@Serializable
data class Ingredient(
    val id: String,
    @Serializable(with = JsNumberSerializer::class) val quantity: Double? = null,
    /** Upper bound for ranges like "2 à 3 œufs". */
    @Serializable(with = JsNumberSerializer::class) val quantityMax: Double? = null,
    val unit: String = "",
    val name: String = "",
    val note: String = "",
)

@Serializable
data class IngredientSection(
    val id: String,
    /** Empty = default (unnamed) section. */
    val name: String = "",
    val items: List<Ingredient> = emptyList(),
)

@Serializable
data class Step(val id: String, val text: String = "")

@Serializable
data class Recipe(
    val id: String,
    val title: String,
    /** Relative path of the photo in the app files directory (`images/xxx.jpg`). */
    val photo: String? = null,
    val servings: Int = 4,
    val prepMinutes: Int? = null,
    val cookMinutes: Int? = null,
    val difficulty: String? = null,
    val category: String = "main",
    val sourceUrl: String? = null,
    val notes: String = "",
    /** 0 = not rated, 1..5 */
    val rating: Int = 0,
    val favorite: Boolean = false,
    val cookedCount: Int = 0,
    val lastCookedAt: Long? = null,
    val createdAt: Long = 0,
    val updatedAt: Long = 0,
    val tags: List<String> = emptyList(),
    val sections: List<IngredientSection> = emptyList(),
    val steps: List<Step> = emptyList(),
)

@Serializable
data class MealPlanEntry(
    val id: String,
    /** ISO date YYYY-MM-DD */
    val date: String,
    /** breakfast | lunch | dinner */
    val slot: String,
    val recipeId: String? = null,
    /** Free text when not linked to a recipe ("Restes", "Resto"…). */
    val text: String = "",
    val servings: Int? = null,
)

@Serializable
data class ShoppingItem(
    val id: String,
    val name: String,
    @Serializable(with = JsNumberSerializer::class) val quantity: Double? = null,
    val unit: String = "",
    val aisle: String = "other",
    val note: String = "",
    val checked: Boolean = false,
    /** Titles of the recipes this item comes from. */
    val recipeTitles: List<String> = emptyList(),
    val position: Int = 0,
    val createdAt: Long = 0,
)

data class Collection(
    val id: String,
    val name: String,
    val icon: String,
    val recipeCount: Int,
    val createdAt: Long,
)

/** A recipe without sections, steps and notes, for lists, filters and "what can I cook" (v1 `RecipeSummary`). */
data class RecipeSummary(
    val id: String,
    val title: String,
    val photo: String? = null,
    val servings: Int = 4,
    val prepMinutes: Int? = null,
    val cookMinutes: Int? = null,
    val difficulty: String? = null,
    val category: String = "main",
    val sourceUrl: String? = null,
    val rating: Int = 0,
    val favorite: Boolean = false,
    val cookedCount: Int = 0,
    val lastCookedAt: Long? = null,
    val createdAt: Long = 0,
    val updatedAt: Long = 0,
    val tags: List<String> = emptyList(),
    /** Lower-cased, accent-free ingredient names. */
    val ingredientNames: List<String> = emptyList(),
)
