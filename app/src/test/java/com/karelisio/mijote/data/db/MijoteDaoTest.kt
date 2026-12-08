package com.karelisio.mijote.data.db

import com.karelisio.mijote.data.DataTest
import com.karelisio.mijote.domain.ShoppingItem
import com.karelisio.mijote.domain.sampleRecipes
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Ported from v1 (tag v1.2.0) tests/db/recipes.test.ts, plus the schema guarantees (cascades, unique tags). */
@RunWith(RobolectricTestRunner::class)
class MijoteDaoTest : DataTest() {
    private val dao get() = database.dao()

    @Test
    fun roundTripsAFullRecipeWithSections() = runBlocking {
        val quiche = sampleRecipes("fr", 1_000)[1]
        dao.saveRecipe(quiche)
        val loaded = dao.getRecipe(quiche.id)!!
        assertEquals("Quiche lorraine", loaded.title)
        assertEquals(listOf("Pâte brisée", "Garniture"), loaded.sections.map { it.name })
        assertEquals(200.0, loaded.sections[1].items[0].quantity)
        assertEquals("lardons fumés", loaded.sections[1].items[0].name)
        assertEquals(5, loaded.steps.size)
        assertEquals(listOf("classique", "four"), loaded.tags)
        assertEquals(quiche, loaded)
    }

    @Test
    fun updatesChildrenOnReSaveAndCleansOrphanTags() = runBlocking {
        val crepes = sampleRecipes("fr", 1_000)[0]
        dao.saveRecipe(crepes)
        dao.saveRecipe(crepes.copy(title = "  Crêpes  ", tags = listOf(" Dessert ", "dessert"), steps = crepes.steps.take(1), createdAt = 99, updatedAt = 2_000))
        val loaded = dao.getRecipe(crepes.id)!!
        assertEquals("Crêpes", loaded.title)
        assertEquals(1, loaded.steps.size)
        assertEquals(listOf("dessert"), loaded.tags)
        assertEquals(1_000, loaded.createdAt) // kept from the first save, as the v1 upsert
        assertEquals(2_000, loaded.updatedAt)
        assertEquals(listOf("dessert"), dao.tagNames().map { it.name })
    }

    @Test
    fun recipeWithoutSectionsGetsADefaultOne() = runBlocking {
        val r = sampleRecipes("fr", 1_000)[2].copy(sections = emptyList())
        dao.saveRecipe(r)
        val loaded = dao.getRecipe(r.id)!!
        assertEquals(listOf("${r.id}-default"), loaded.sections.map { it.id })
        assertTrue(loaded.sections[0].items.isEmpty())
    }

    @Test
    fun searchesTitlesIngredientsAndTagsIgnoringAccents() = runBlocking {
        sampleRecipes("fr", 1_000).forEach { dao.saveRecipe(it) }
        val title = { q: String -> runBlocking { dao.searchRecipeIds(q).map { dao.getRecipe(it)!!.title } } }
        assertEquals(listOf("Crêpes de la Chandeleur"), title("crepes"))
        assertEquals(listOf("Curry de poulet au lait de coco"), title("épicé"))
        assertEquals(listOf("Curry de poulet au lait de coco"), title("pou coc"))
        assertEquals(2, title("oeufs").size)
        assertEquals(2, title("ŒUFS").size)
        assertEquals(emptyList<String>(), title("!!"))
        dao.deleteRecipe(dao.searchRecipeIds("quiche").single())
        assertEquals(1, title("oeufs").size)
    }

    @Test
    fun deletingARecipeCascadesToEverythingThatPointsToIt() = runBlocking {
        val (crepes, quiche) = sampleRecipes("fr", 1_000)
        dao.saveRecipe(crepes)
        dao.saveRecipe(quiche)
        dao.createCollection("c1", "Favoris", "star", 1)
        dao.setRecipeCollections(crepes.id, listOf("c1"), 2)
        dao.addMeal("m1", "2026-01-01", "lunch", crepes.id, "", 4)
        dao.addMeal("m2", "2026-01-01", "dinner", null, "Restes", null)

        dao.deleteRecipe(crepes.id)

        assertNull(dao.getRecipe(crepes.id))
        assertTrue(dao.sectionRows(crepes.id).isEmpty())
        assertTrue(dao.ingredientRows(crepes.id).isEmpty())
        assertTrue(dao.stepRows(crepes.id).isEmpty())
        assertEquals(listOf("m2"), dao.allMeals().map { it.id })
        assertEquals(0, dao.listCollections().single().recipeCount)
        assertEquals(listOf("classique", "four"), dao.tagNames().map { it.name })
    }

    @Test
    fun collectionsPlanningShoppingAndMeta() = runBlocking {
        val recipes = sampleRecipes("fr", 1_000)
        recipes.forEach { dao.saveRecipe(it) }
        dao.createCollection("c1", "Du dimanche", "bookmark", 10)
        dao.createCollection("c2", "Vite fait", "bolt", 20)
        dao.setRecipeCollections(recipes[0].id, listOf("c1", "c2"), 30)
        dao.setRecipeCollections(recipes[1].id, listOf("c1"), 30)
        dao.renameCollection("c2", "Rapide")
        assertEquals(listOf("Du dimanche" to 2, "Rapide" to 1), dao.listCollections().map { it.name to it.recipeCount })
        assertEquals(listOf(1, 2), dao.collectionRows().map { it.position })
        assertEquals(setOf("c1", "c2"), dao.collectionIdsForRecipe(recipes[0].id).toSet())

        dao.addMeal("m1", "2026-03-02", "dinner", recipes[0].id, "", 2)
        dao.addMeal("m2", "2026-03-02", "dinner", null, "Resto", null)
        dao.addMeal("m3", "2026-03-09", "lunch", null, "Hors période", null)
        dao.updateMeal("m2", "2026-03-02", "dinner", null, "Restes", 3)
        assertEquals(listOf("m1", "m2"), dao.listMeals("2026-03-01", "2026-03-07").map { it.id })
        assertEquals(3, dao.listMeals("2026-03-02", "2026-03-02")[1].servings)
        dao.removeMeal("m1")
        assertEquals(listOf("m2", "m3"), dao.allMeals().map { it.id })

        val items = listOf(
            ShoppingItem("s1", "farine", 450.0, "g", "pantry", "", false, listOf("Crêpes", "Quiche"), 2, 10),
            ShoppingItem("s2", "sel", null, position = 1, createdAt = 11),
        )
        dao.replaceShopping(items)
        dao.setChecked("s1", 1)
        val list = dao.listShopping()
        assertEquals(listOf("s2", "s1"), list.map { it.id })
        assertEquals(items[0].copy(checked = true), list[1])
        assertEquals("[\"Crêpes\",\"Quiche\"]", dao.shoppingRows()[1].recipeTitles)
        dao.deleteShoppingItems(listOf("s2"))
        assertEquals(listOf("s1"), dao.listShopping().map { it.id })

        assertNull(dao.getMeta("lastBackupAt"))
        dao.setMeta("lastBackupAt", "1")
        dao.setMeta("lastBackupAt", "2")
        assertEquals("2", dao.getMeta("lastBackupAt"))
    }

    @Test
    fun unreadableRecipeTitlesGiveAnEmptyList() {
        assertEquals(emptyList<String>(), parseTitles("not json"))
        assertEquals(emptyList<String>(), parseTitles("{\"a\":1}"))
        assertEquals(listOf("a"), parseTitles("[\"a\", 2, null]"))
    }
}
