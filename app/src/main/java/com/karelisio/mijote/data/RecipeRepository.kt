package com.karelisio.mijote.data

import androidx.room3.withWriteTransaction
import com.karelisio.mijote.data.db.MealPlanEntity
import com.karelisio.mijote.data.db.MijoteDatabase
import com.karelisio.mijote.domain.Collection
import com.karelisio.mijote.domain.Recipe
import com.karelisio.mijote.domain.RecipeSummary
import com.karelisio.mijote.domain.duplicateRecipe
import com.karelisio.mijote.domain.newId
import com.karelisio.mijote.domain.selectOrphanImages
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** What a deletion removed, to put it all back on "Undo" (v1 `deleteRecipeWithUndo`). */
data class DeletedRecipe(val recipe: Recipe, val collectionIds: List<String>, val meals: List<MealPlanEntity>)

/** Recipes and collections for the screens: Room reads as Flows re-run on every table change. */
class RecipeRepository(
    private val database: MijoteDatabase,
    private val images: ImageStore,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val dao = database.dao()

    private fun <T> observe(vararg tables: String, read: suspend () -> T): Flow<T> =
        database.invalidationTracker.createFlow(*tables).map { read() }

    val summaries: Flow<List<RecipeSummary>> =
        observe("recipes", "ingredients", "recipe_tags", "tags") { dao.listSummaries() }

    val collections: Flow<List<Collection>> = observe("collections", "collection_recipes") { dao.listCollections() }

    /** Collection id → ids of its recipes. */
    val membership: Flow<Map<String, Set<String>>> = observe("collection_recipes") {
        dao.collectionMembers().groupBy({ it.collectionId }, { it.recipeId }).mapValues { it.value.toSet() }
    }

    fun recipe(id: String): Flow<Recipe?> =
        observe("recipes", "ingredient_sections", "ingredients", "steps", "recipe_tags", "tags") { dao.getRecipe(id) }

    fun collectionIds(recipeId: String): Flow<List<String>> =
        observe("collection_recipes") { dao.collectionIdsForRecipe(recipeId) }

    suspend fun get(id: String): Recipe? = dao.getRecipe(id)

    /** Matching recipe ids, best first (accent-insensitive full-text search). */
    suspend fun search(query: String): List<String> = dao.searchRecipeIds(query)

    /** Saves [recipe]; the photo it no longer uses ([previousPhoto]) is deleted when no recipe has it. */
    suspend fun save(recipe: Recipe, previousPhoto: String? = null) {
        dao.saveRecipe(recipe)
        if (previousPhoto != null && previousPhoto != recipe.photo) deletePhotoIfUnused(previousPhoto)
    }

    suspend fun setFavorite(id: String, favorite: Boolean) = dao.setFavorite(id, if (favorite) 1 else 0)

    suspend fun setRating(id: String, rating: Int) = dao.setRating(id, rating.coerceIn(0, 5))

    suspend fun markCooked(id: String) = dao.markCooked(id, clock())

    /** Saves a copy of the recipe (same photo file) and returns its id. */
    suspend fun duplicate(id: String, copySuffix: String): String? {
        val copy = duplicateRecipe(dao.getRecipe(id) ?: return null, copySuffix, clock())
        dao.saveRecipe(copy)
        return copy.id
    }

    /** Deletes the recipe at once; its photo stays until [forget] (the Undo window is over). */
    suspend fun delete(id: String): DeletedRecipe? = database.withWriteTransaction {
        val recipe = dao.getRecipe(id) ?: return@withWriteTransaction null
        val deleted = DeletedRecipe(recipe, dao.collectionIdsForRecipe(id), dao.mealRowsForRecipe(id))
        dao.deleteRecipe(id)
        deleted
    }

    /** Undo: the recipe, its collections and its planned meals come back. */
    suspend fun restore(deleted: DeletedRecipe) = database.withWriteTransaction {
        val id = deleted.recipe.id
        dao.saveRecipe(deleted.recipe)
        dao.setRecipeCollections(id, deleted.collectionIds, clock())
        deleted.meals.forEach { dao.insertMeal(it) }
    }

    /** The deletion is final: its photo goes unless another recipe (a duplicate) uses it. */
    suspend fun forget(deleted: DeletedRecipe) {
        deleted.recipe.photo?.let { deletePhotoIfUnused(it) }
    }

    private suspend fun deletePhotoIfUnused(path: String) {
        if (dao.photoUseCount(path) == 0) images.delete(path)
    }

    /** At startup, as v1: unreferenced photos older than the grace period are deleted. */
    suspend fun collectOrphanPhotos(): Int {
        val orphans = selectOrphanImages(images.list(), dao.photoPaths(), clock())
        orphans.forEach { images.delete(it) }
        return orphans.size
    }

    // --- collections

    suspend fun createCollection(name: String): String {
        val id = newId()
        dao.createCollection(id, name.trim(), "bookmark", clock())
        return id
    }

    suspend fun renameCollection(id: String, name: String) = dao.renameCollection(id, name.trim())

    suspend fun deleteCollection(id: String) = dao.deleteCollection(id)

    suspend fun setRecipeCollections(recipeId: String, collectionIds: List<String>) =
        dao.setRecipeCollections(recipeId, collectionIds, clock())
}
