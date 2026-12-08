package com.karelisio.mijote.data.db

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.ForeignKey.Companion.CASCADE
import androidx.room3.Fts4
import androidx.room3.FtsOptions
import androidx.room3.Index
import androidx.room3.PrimaryKey
import androidx.room3.RoomWarnings

/*
 * The v1 schema (tag v1.2.0: src/db/migrations.ts, user_version 3) column for column: same tables, names, types,
 * nullability, defaults, foreign keys (ON DELETE CASCADE) and indexes. Booleans stay INTEGER 0/1.
 * v1 foreign keys without an index stay without one (hence the suppressed Room warnings).
 */

@Entity(tableName = "app_meta")
data class AppMetaEntity(
    @PrimaryKey val key: String,
    val value: String,
)

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val photo: String?,
    @ColumnInfo(defaultValue = "4") val servings: Int,
    @ColumnInfo(name = "prep_minutes") val prepMinutes: Int?,
    @ColumnInfo(name = "cook_minutes") val cookMinutes: Int?,
    val difficulty: String?,
    @ColumnInfo(defaultValue = "'main'") val category: String,
    @ColumnInfo(name = "source_url") val sourceUrl: String?,
    @ColumnInfo(defaultValue = "''") val notes: String,
    @ColumnInfo(defaultValue = "0") val rating: Int,
    @ColumnInfo(defaultValue = "0") val favorite: Int,
    @ColumnInfo(name = "cooked_count", defaultValue = "0") val cookedCount: Int,
    @ColumnInfo(name = "last_cooked_at") val lastCookedAt: Long?,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)

@Entity(
    tableName = "ingredient_sections",
    foreignKeys = [ForeignKey(RecipeEntity::class, ["id"], ["recipe_id"], onDelete = CASCADE)],
    indices = [Index("recipe_id", "position", name = "idx_sections_recipe")],
)
data class SectionEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "recipe_id") val recipeId: String,
    @ColumnInfo(defaultValue = "''") val name: String,
    val position: Int,
)

@Suppress(RoomWarnings.MISSING_INDEX_ON_FOREIGN_KEY_CHILD)
@Entity(
    tableName = "ingredients",
    foreignKeys = [
        ForeignKey(RecipeEntity::class, ["id"], ["recipe_id"], onDelete = CASCADE),
        ForeignKey(SectionEntity::class, ["id"], ["section_id"], onDelete = CASCADE),
    ],
    indices = [Index("recipe_id", "position", name = "idx_ingredients_recipe")],
)
data class IngredientEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "recipe_id") val recipeId: String,
    @ColumnInfo(name = "section_id") val sectionId: String?,
    val position: Int,
    val quantity: Double?,
    @ColumnInfo(name = "quantity_max") val quantityMax: Double?,
    @ColumnInfo(defaultValue = "''") val unit: String,
    val name: String,
    @ColumnInfo(defaultValue = "''") val note: String,
)

@Entity(
    tableName = "steps",
    foreignKeys = [ForeignKey(RecipeEntity::class, ["id"], ["recipe_id"], onDelete = CASCADE)],
    indices = [Index("recipe_id", "position", name = "idx_steps_recipe")],
)
data class StepEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "recipe_id") val recipeId: String,
    val position: Int,
    val text: String,
)

/** v1: `name TEXT NOT NULL UNIQUE COLLATE NOCASE`; here the same unique NOCASE index, named. */
@Entity(tableName = "tags", indices = [Index("name", unique = true, name = "idx_tags_name")])
data class TagEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    @ColumnInfo(collate = ColumnInfo.NOCASE) val name: String,
)

@Entity(
    tableName = "recipe_tags",
    primaryKeys = ["recipe_id", "tag_id"],
    foreignKeys = [
        ForeignKey(RecipeEntity::class, ["id"], ["recipe_id"], onDelete = CASCADE),
        ForeignKey(TagEntity::class, ["id"], ["tag_id"], onDelete = CASCADE),
    ],
    indices = [Index("tag_id", name = "idx_recipe_tags_tag")],
)
data class RecipeTagEntity(
    @ColumnInfo(name = "recipe_id") val recipeId: String,
    @ColumnInfo(name = "tag_id") val tagId: Long,
)

@Entity(tableName = "collections")
data class CollectionEntity(
    @PrimaryKey val id: String,
    val name: String,
    @ColumnInfo(defaultValue = "'bookmark'") val icon: String,
    @ColumnInfo(defaultValue = "0") val position: Int,
    @ColumnInfo(name = "created_at") val createdAt: Long,
)

@Suppress(RoomWarnings.MISSING_INDEX_ON_FOREIGN_KEY_CHILD)
@Entity(
    tableName = "collection_recipes",
    primaryKeys = ["collection_id", "recipe_id"],
    foreignKeys = [
        ForeignKey(CollectionEntity::class, ["id"], ["collection_id"], onDelete = CASCADE),
        ForeignKey(RecipeEntity::class, ["id"], ["recipe_id"], onDelete = CASCADE),
    ],
)
data class CollectionRecipeEntity(
    @ColumnInfo(name = "collection_id") val collectionId: String,
    @ColumnInfo(name = "recipe_id") val recipeId: String,
    @ColumnInfo(name = "added_at") val addedAt: Long,
)

@Suppress(RoomWarnings.MISSING_INDEX_ON_FOREIGN_KEY_CHILD)
@Entity(
    tableName = "meal_plan",
    foreignKeys = [ForeignKey(RecipeEntity::class, ["id"], ["recipe_id"], onDelete = CASCADE)],
    indices = [Index("date", name = "idx_meal_plan_date")],
)
data class MealPlanEntity(
    @PrimaryKey val id: String,
    val date: String,
    val slot: String,
    @ColumnInfo(name = "recipe_id") val recipeId: String?,
    @ColumnInfo(defaultValue = "''") val text: String,
    val servings: Int?,
    @ColumnInfo(defaultValue = "0") val position: Int,
)

@Entity(tableName = "shopping_items")
data class ShoppingItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val quantity: Double?,
    @ColumnInfo(defaultValue = "''") val unit: String,
    @ColumnInfo(defaultValue = "'other'") val aisle: String,
    @ColumnInfo(defaultValue = "''") val note: String,
    @ColumnInfo(defaultValue = "0") val checked: Int,
    /** JSON array of recipe titles, stored as text as in v1. */
    @ColumnInfo(name = "recipe_titles", defaultValue = "'[]'") val recipeTitles: String,
    @ColumnInfo(defaultValue = "0") val position: Int,
    @ColumnInfo(name = "created_at") val createdAt: Long,
)

/**
 * v2 only (not in v1, not in backups): a preparation reminder ("take the meat out of the freezer")
 * for a planned meal, removed with it. [id] is also the alarm's request code.
 */
@Entity(
    tableName = "prep_reminders",
    foreignKeys = [ForeignKey(MealPlanEntity::class, ["id"], ["meal_id"], onDelete = CASCADE)],
    indices = [Index("meal_id", unique = true, name = "idx_prep_reminders_meal")],
)
data class PrepReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "meal_id") val mealId: String,
    /** Wall-clock time of the reminder (ms). */
    val at: Long,
    val text: String,
)

/**
 * Full-text index of normalized text (`normalizeText`): unicode61 removes accents but does not
 * split ligatures, so "Œufs" is indexed as "oeufs". Rebuilt from the tables, never migrated.
 */
@Fts4(
    tokenizer = FtsOptions.TOKENIZER_UNICODE61,
    tokenizerArgs = ["remove_diacritics=2"],
    notIndexed = ["recipe_id"],
)
@Entity(tableName = "recipes_fts")
data class RecipeFtsEntity(
    @ColumnInfo(name = "recipe_id") val recipeId: String,
    val title: String,
    val ingredients: String,
    val tags: String,
)

/** A tag name with the recipe it is attached to. */
data class RecipeTagName(
    @ColumnInfo(name = "recipe_id") val recipeId: String,
    val name: String,
)

/** A recipe of a collection. */
data class CollectionMember(
    @ColumnInfo(name = "collection_id") val collectionId: String,
    @ColumnInfo(name = "recipe_id") val recipeId: String,
)
