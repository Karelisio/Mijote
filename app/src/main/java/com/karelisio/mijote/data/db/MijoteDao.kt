package com.karelisio.mijote.data.db

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import com.karelisio.mijote.domain.Collection
import com.karelisio.mijote.domain.MealPlanEntry
import com.karelisio.mijote.domain.Recipe
import com.karelisio.mijote.domain.RecipeSummary
import com.karelisio.mijote.domain.ShoppingItem
import com.karelisio.mijote.domain.buildFtsQuery
import com.karelisio.mijote.domain.normalizeText

/** Raw FTS hit: `matchinfo(recipes_fts, 'pcnalx')` is ranked in Kotlin (FTS4 has no bm25). */
class FtsMatch(val recipeId: String, val info: ByteArray)

/** Queries of the v1 repositories (tag v1.2.0: src/db/repos, src/db/meta.ts). */
@Dao
abstract class MijoteDao {
    // --- app_meta

    @Query("SELECT value FROM app_meta WHERE key = :key")
    abstract suspend fun getMeta(key: String): String?

    @Query("INSERT OR REPLACE INTO app_meta (key, value) VALUES (:key, :value)")
    abstract suspend fun setMeta(key: String, value: String)

    // --- recipes: rows

    @Query("SELECT * FROM recipes ORDER BY created_at")
    abstract suspend fun recipeRows(): List<RecipeEntity>

    @Query("SELECT * FROM recipes WHERE id = :id")
    abstract suspend fun recipeRow(id: String): RecipeEntity?

    @Query("SELECT * FROM ingredient_sections ORDER BY recipe_id, position")
    abstract suspend fun sectionRows(): List<SectionEntity>

    @Query("SELECT * FROM ingredient_sections WHERE recipe_id = :id ORDER BY position")
    abstract suspend fun sectionRows(id: String): List<SectionEntity>

    @Query("SELECT * FROM ingredients ORDER BY recipe_id, position")
    abstract suspend fun ingredientRows(): List<IngredientEntity>

    @Query("SELECT * FROM ingredients WHERE recipe_id = :id ORDER BY position")
    abstract suspend fun ingredientRows(id: String): List<IngredientEntity>

    @Query("SELECT * FROM steps ORDER BY recipe_id, position")
    abstract suspend fun stepRows(): List<StepEntity>

    @Query("SELECT * FROM steps WHERE recipe_id = :id ORDER BY position")
    abstract suspend fun stepRows(id: String): List<StepEntity>

    @Query("SELECT rt.recipe_id, t.name FROM recipe_tags rt JOIN tags t ON t.id = rt.tag_id ORDER BY rt.recipe_id, t.name")
    abstract suspend fun tagNames(): List<RecipeTagName>

    @Query("SELECT rt.recipe_id, t.name FROM recipe_tags rt JOIN tags t ON t.id = rt.tag_id WHERE rt.recipe_id = :id ORDER BY t.name")
    abstract suspend fun tagNames(id: String): List<RecipeTagName>

    @Query("SELECT COUNT(*) FROM recipes")
    abstract suspend fun recipeCount(): Int

    @Query("SELECT photo FROM recipes WHERE photo IS NOT NULL")
    abstract suspend fun photoPaths(): List<String>

    @Query("SELECT COUNT(*) FROM recipes WHERE photo = :photo")
    abstract suspend fun photoUseCount(photo: String): Int

    @Query("SELECT * FROM recipes ORDER BY updated_at DESC")
    protected abstract suspend fun recipeRowsByUpdate(): List<RecipeEntity>

    /** Every recipe without its steps and notes, most recently updated first (v1 `listRecipeSummaries`). */
    @Transaction
    open suspend fun listSummaries(): List<RecipeSummary> {
        val tags = tagNames().groupBy({ it.recipeId }, { it.name })
        val ingredients = ingredientRows().groupBy({ it.recipeId }, { normalizeText(it.name) })
        return recipeRowsByUpdate().map { it.toSummary(tags[it.id].orEmpty(), ingredients[it.id].orEmpty()) }
    }

    // --- recipes: full objects

    @Transaction
    open suspend fun getRecipe(id: String): Recipe? {
        val row = recipeRow(id) ?: return null
        return assembleRecipe(row, sectionRows(id), ingredientRows(id), stepRows(id), tagNames(id))
    }

    /** Every recipe with its children, oldest first (backups). */
    @Transaction
    open suspend fun listFullRecipes(): List<Recipe> {
        val sections = sectionRows().groupBy { it.recipeId }
        val ingredients = ingredientRows().groupBy { it.recipeId }
        val steps = stepRows().groupBy { it.recipeId }
        val tags = tagNames().groupBy { it.recipeId }
        return recipeRows().map {
            assembleRecipe(it, sections[it.id].orEmpty(), ingredients[it.id].orEmpty(), steps[it.id].orEmpty(), tags[it.id].orEmpty())
        }
    }

    @Upsert
    protected abstract suspend fun upsertRecipeRow(row: RecipeEntity)

    @Insert
    protected abstract suspend fun insertSections(rows: List<SectionEntity>)

    @Insert
    protected abstract suspend fun insertIngredients(rows: List<IngredientEntity>)

    @Insert
    protected abstract suspend fun insertSteps(rows: List<StepEntity>)

    @Query("DELETE FROM ingredients WHERE recipe_id = :id")
    protected abstract suspend fun deleteIngredients(id: String)

    @Query("DELETE FROM ingredient_sections WHERE recipe_id = :id")
    protected abstract suspend fun deleteSections(id: String)

    @Query("DELETE FROM steps WHERE recipe_id = :id")
    protected abstract suspend fun deleteSteps(id: String)

    @Query("DELETE FROM recipe_tags WHERE recipe_id = :id")
    protected abstract suspend fun deleteRecipeTags(id: String)

    @Query("INSERT OR IGNORE INTO tags (name) VALUES (:name)")
    protected abstract suspend fun insertTag(name: String)

    @Query("INSERT OR IGNORE INTO recipe_tags (recipe_id, tag_id) SELECT :recipeId, id FROM tags WHERE name = :name")
    protected abstract suspend fun linkTag(recipeId: String, name: String)

    @Query("DELETE FROM tags WHERE id NOT IN (SELECT tag_id FROM recipe_tags)")
    protected abstract suspend fun deleteUnusedTags()

    @Query("DELETE FROM recipes WHERE id = :id")
    protected abstract suspend fun deleteRecipeRow(id: String)

    /** Inserts or fully replaces a recipe and its children, as v1 `saveRecipeTx`. */
    @Transaction
    open suspend fun saveRecipe(r: Recipe) {
        // v1 upsert keeps the creation date of an existing recipe.
        val createdAt = recipeRow(r.id)?.createdAt ?: r.createdAt
        upsertRecipeRow(r.toEntity(createdAt))
        deleteIngredients(r.id)
        deleteSections(r.id)
        deleteSteps(r.id)
        deleteRecipeTags(r.id)
        val (sections, ingredients) = childRows(r)
        insertSections(sections)
        insertIngredients(ingredients)
        insertSteps(
            r.steps.filter { it.text.isNotBlank() }
                .mapIndexed { i, s -> StepEntity(s.id, r.id, i, s.text.trim()) },
        )
        val tags = r.tags.map { it.trim().lowercase() }.filter { it.isNotEmpty() }.distinct()
        for (t in tags) {
            insertTag(t)
            linkTag(r.id, t)
        }
        deleteUnusedTags()
        deleteFtsRow(r.id)
        insertFts(ftsRow(r.id, r.title, ingredients.map { it.name }, tags))
    }

    @Transaction
    open suspend fun deleteRecipe(id: String) {
        deleteRecipeRow(id)
        deleteUnusedTags()
        deleteFtsRow(id)
    }

    @Query("UPDATE recipes SET favorite = :favorite WHERE id = :id")
    abstract suspend fun setFavorite(id: String, favorite: Int)

    @Query("UPDATE recipes SET rating = :rating WHERE id = :id")
    abstract suspend fun setRating(id: String, rating: Int)

    @Query("UPDATE recipes SET photo = :photo WHERE id = :id")
    abstract suspend fun setPhoto(id: String, photo: String?)

    @Query("UPDATE recipes SET cooked_count = cooked_count + 1, last_cooked_at = :at WHERE id = :id")
    abstract suspend fun markCooked(id: String, at: Long)

    // --- full-text search

    @Insert
    protected abstract suspend fun insertFts(row: RecipeFtsEntity)

    @Query("DELETE FROM recipes_fts WHERE recipe_id = :id")
    protected abstract suspend fun deleteFtsRow(id: String)

    @Query("DELETE FROM recipes_fts")
    protected abstract suspend fun clearFts()

    @Query("SELECT recipe_id AS recipeId, matchinfo(recipes_fts, 'pcnalx') AS info FROM recipes_fts WHERE recipes_fts MATCH :query")
    protected abstract suspend fun ftsMatches(query: String): List<FtsMatch>

    /** Re-indexes every recipe from the tables (after a migration or a restore). */
    @Transaction
    open suspend fun rebuildFtsIndex() {
        val ingredients = ingredientRows().groupBy({ it.recipeId }, { it.name })
        val tags = tagNames().groupBy({ it.recipeId }, { it.name })
        clearFts()
        for (r in recipeRows()) insertFts(ftsRow(r.id, r.title, ingredients[r.id].orEmpty(), tags[r.id].orEmpty()))
    }

    /** Matching recipe ids, best match first (title 10, tags 5, ingredients 3, as v1). */
    open suspend fun searchRecipeIds(input: String): List<String> {
        val query = buildFtsQuery(input) ?: return emptyList()
        return ftsMatches(query).sortedByDescending { bm25(it.info, FTS_WEIGHTS) }.map { it.recipeId }
    }

    // --- collections

    @Query(
        """SELECT c.id, c.name, c.icon, c.created_at AS createdAt, COUNT(cr.recipe_id) AS recipeCount
           FROM collections c LEFT JOIN collection_recipes cr ON cr.collection_id = c.id
           GROUP BY c.id ORDER BY c.position, c.created_at""",
    )
    abstract suspend fun listCollections(): List<Collection>

    @Query("SELECT * FROM collections ORDER BY position")
    abstract suspend fun collectionRows(): List<CollectionEntity>

    @Query("SELECT collection_id, recipe_id FROM collection_recipes")
    abstract suspend fun collectionMembers(): List<CollectionMember>

    @Query(
        """INSERT INTO collections (id, name, icon, position, created_at)
           VALUES (:id, :name, :icon, (SELECT COALESCE(MAX(position), 0) + 1 FROM collections), :createdAt)""",
    )
    abstract suspend fun createCollection(id: String, name: String, icon: String, createdAt: Long)

    @Query("UPDATE collections SET name = :name WHERE id = :id")
    abstract suspend fun renameCollection(id: String, name: String)

    @Query("DELETE FROM collections WHERE id = :id")
    abstract suspend fun deleteCollection(id: String)

    @Query("SELECT collection_id FROM collection_recipes WHERE recipe_id = :recipeId")
    abstract suspend fun collectionIdsForRecipe(recipeId: String): List<String>

    @Query("DELETE FROM collection_recipes WHERE recipe_id = :recipeId")
    protected abstract suspend fun clearRecipeCollections(recipeId: String)

    @Query("INSERT OR IGNORE INTO collection_recipes (collection_id, recipe_id, added_at) VALUES (:collectionId, :recipeId, :addedAt)")
    protected abstract suspend fun addToCollection(collectionId: String, recipeId: String, addedAt: Long)

    @Transaction
    open suspend fun setRecipeCollections(recipeId: String, collectionIds: List<String>, now: Long) {
        clearRecipeCollections(recipeId)
        for (cid in collectionIds) addToCollection(cid, recipeId, now)
    }

    @Insert
    abstract suspend fun insertCollection(row: CollectionEntity)

    @Insert
    abstract suspend fun insertCollectionRecipe(row: CollectionRecipeEntity)

    // --- meal plan

    /** Entries between two ISO dates, inclusive. */
    @Query(
        """SELECT id, date, slot, recipe_id AS recipeId, text, servings FROM meal_plan
           WHERE date >= :from AND date <= :to ORDER BY date, slot, position""",
    )
    abstract suspend fun listMeals(from: String, to: String): List<MealPlanEntry>

    @Query("SELECT id, date, slot, recipe_id AS recipeId, text, servings FROM meal_plan ORDER BY date")
    abstract suspend fun allMeals(): List<MealPlanEntry>

    @Query(
        """INSERT INTO meal_plan (id, date, slot, recipe_id, text, servings, position)
           VALUES (:id, :date, :slot, :recipeId, :text, :servings,
             (SELECT COALESCE(MAX(position), 0) + 1 FROM meal_plan WHERE date = :date AND slot = :slot))""",
    )
    abstract suspend fun addMeal(id: String, date: String, slot: String, recipeId: String?, text: String, servings: Int?)

    @Query("UPDATE meal_plan SET date = :date, slot = :slot, recipe_id = :recipeId, text = :text, servings = :servings WHERE id = :id")
    abstract suspend fun updateMeal(id: String, date: String, slot: String, recipeId: String?, text: String, servings: Int?)

    @Query("DELETE FROM meal_plan WHERE id = :id")
    abstract suspend fun removeMeal(id: String)

    @Insert
    abstract suspend fun insertMeal(row: MealPlanEntity)

    @Query("SELECT * FROM meal_plan WHERE recipe_id = :recipeId")
    abstract suspend fun mealRowsForRecipe(recipeId: String): List<MealPlanEntity>

    @Query("SELECT * FROM meal_plan WHERE id = :id")
    abstract suspend fun mealRow(id: String): MealPlanEntity?

    @Query("UPDATE meal_plan SET position = :position WHERE id = :id")
    protected abstract suspend fun setMealPosition(id: String, position: Int)

    /** Gives the meals of one day and slot the positions 1, 2, 3… in the order of [ids]. */
    @Transaction
    open suspend fun reorderMeals(ids: List<String>) {
        ids.forEachIndexed { i, id -> setMealPosition(id, i + 1) }
    }

    // --- preparation reminders (v2 only)

    @Query("SELECT * FROM prep_reminders ORDER BY at")
    abstract suspend fun reminders(): List<PrepReminderEntity>

    @Query("SELECT * FROM prep_reminders WHERE id = :id")
    abstract suspend fun reminder(id: Long): PrepReminderEntity?

    @Query("SELECT * FROM prep_reminders WHERE meal_id = :mealId")
    abstract suspend fun reminderForMeal(mealId: String): PrepReminderEntity?

    @Insert
    abstract suspend fun insertReminder(row: PrepReminderEntity): Long

    @Query("DELETE FROM prep_reminders WHERE id = :id")
    abstract suspend fun deleteReminder(id: Long)

    // --- shopping list

    @Query("SELECT * FROM shopping_items ORDER BY position, created_at")
    abstract suspend fun shoppingRows(): List<ShoppingItemEntity>

    suspend fun listShopping(): List<ShoppingItem> = shoppingRows().map { it.toDomain() }

    @Upsert
    protected abstract suspend fun upsertShoppingRows(rows: List<ShoppingItemEntity>)

    @Query("DELETE FROM shopping_items")
    protected abstract suspend fun clearShopping()

    suspend fun upsertShoppingItems(items: List<ShoppingItem>) = upsertShoppingRows(items.map { it.toEntity() })

    /** Replaces the whole list (after merges). */
    @Transaction
    open suspend fun replaceShopping(items: List<ShoppingItem>) {
        clearShopping()
        upsertShoppingRows(items.map { it.toEntity() })
    }

    @Query("UPDATE shopping_items SET checked = :checked WHERE id = :id")
    abstract suspend fun setChecked(id: String, checked: Int)

    @Query("DELETE FROM shopping_items WHERE id IN (:ids)")
    abstract suspend fun deleteShoppingItems(ids: List<String>)

    // --- restore

    @Query("DELETE FROM collection_recipes")
    protected abstract suspend fun clearCollectionRecipes()

    @Query("DELETE FROM collections")
    protected abstract suspend fun clearCollections()

    @Query("DELETE FROM meal_plan")
    protected abstract suspend fun clearMeals()

    @Query("DELETE FROM recipes")
    protected abstract suspend fun clearRecipes()

    @Query("DELETE FROM tags")
    protected abstract suspend fun clearTags()

    /** Empties every user table (children go with their recipe); app_meta is kept, as in v1. */
    @Transaction
    open suspend fun clearUserData() {
        clearCollectionRecipes()
        clearCollections()
        clearMeals()
        clearShopping()
        clearRecipes()
        clearTags()
        clearFts()
    }

    companion object {
        /** Column weights for recipe_id, title, ingredients, tags. */
        private val FTS_WEIGHTS = doubleArrayOf(0.0, 10.0, 3.0, 5.0)
    }
}
