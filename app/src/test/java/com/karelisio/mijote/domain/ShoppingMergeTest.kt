package com.karelisio.mijote.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Port of v1 (tag v1.2.0) `tests/features/shoppingMerge.test.ts`. */
class ShoppingMergeTest {
    private fun d(name: String, quantity: Double?, unit: String, recipeTitle: String? = null) =
        ShoppingDraft(name, quantity, unit, recipeTitle = recipeTitle)

    // itemKey

    @Test
    fun `ignores case, accents, plurals and articles`() {
        assertEquals(itemKey("oeuf"), itemKey("Œufs"))
        assertEquals(itemKey("tomate"), itemKey("Tomates"))
        assertEquals(itemKey("Oignon"), itemKey("d'oignons"))
        assertEquals(itemKey("poireau"), itemKey("Poireaux"))
        assertEquals(itemKey("Farine"), itemKey("farine (T55)"))
        assertEquals("farine", itemKey("de la farine"))
        assertEquals("huile d olive", itemKey("l’huile d'olive"))
    }

    @Test
    fun `only strips whole articles`() {
        assertEquals("lait", itemKey("lait"))
        assertEquals("ail", itemKey("ail"))
        assertEquals("dessert", itemKey("dessert"))
        assertEquals("lardon", itemKey("lardons"))
        assertEquals("levure", itemKey("levure"))
        assertEquals("the", itemKey("thé"))
        assertEquals("the vert", itemKey("thé vert"))
        assertEquals(itemKey("œufs"), itemKey("des œufs"))
        assertEquals(itemKey("pâtes"), itemKey("les pâtes"))
        assertEquals("gousse", itemKey("une gousse"))
    }

    @Test
    fun `merges "des œufs" with "œufs"`() {
        val list = mergeDrafts(listOf(d("des œufs", 2.0, ""), d("Œufs", 3.0, ""), d("lait", 1.0, "l"), d("ail", 1.0, "clove")))
        assertEquals(3, list.size)
        assertEquals("des œufs" to 5.0, list[0].name to list[0].quantity)
    }

    // quantities

    @Test
    fun `knows which units can be added`() {
        assertTrue(compatible("g", "kg"))
        assertTrue(compatible("cl", "ml"))
        assertTrue(compatible("tbsp", "cl"))
        assertFalse(compatible("g", "ml"))
        assertFalse(compatible("", "g"))
        assertTrue(compatible("clove", "clove"))
    }

    @Test
    fun `adds with conversion and readable units`() {
        assertEquals(Amount(1.3, "kg"), addQuantities(Amount(800.0, "g"), Amount(0.5, "kg")))
        assertEquals(Amount(40.0, "cl"), addQuantities(Amount(20.0, "cl"), Amount(20.0, "cl")))
        assertEquals(Amount(1.1, "l"), addQuantities(Amount(50.0, "cl"), Amount(600.0, "ml")))
        assertEquals(Amount(2.0, "tbsp"), addQuantities(Amount(1.0, "tbsp"), Amount(3.0, "tsp")))
        assertEquals(Amount(2.0, ""), addQuantities(Amount(null, ""), Amount(2.0, "")))
    }

    // mergeShopping

    @Test
    fun `merges duplicates from several recipes and keeps provenance`() {
        val list = mergeDrafts(
            listOf(
                d("farine", 250.0, "g", "Crêpes"),
                d("Œufs", 4.0, "", "Crêpes"),
                d("Farine", 200.0, "g", "Quiche"),
                d("oeufs", 3.0, "", "Quiche"),
                d("lait", 50.0, "cl", "Crêpes"),
                d("lait", 20.0, "cl", "Quiche"),
                d("sel", 1.0, "pinch", "Crêpes"),
                d("sel", null, "", "Quiche"),
            ),
        )
        fun by(n: String) = list.first { itemKey(it.name) == itemKey(n) }
        by("farine").let {
            assertEquals(450.0, it.quantity)
            assertEquals("g", it.unit)
            assertEquals(listOf("Crêpes", "Quiche"), it.recipeTitles)
            assertEquals("pantry", it.aisle)
        }
        by("oeuf").let { assertEquals(Triple(7.0, "", "dairy"), Triple(it.quantity, it.unit, it.aisle)) }
        by("lait").let { assertEquals(70.0 to "cl", it.quantity to it.unit) }
        // incompatible units stay separate lines
        assertEquals(2, list.count { itemKey(it.name) == "sel" })
        assertEquals(5, list.size)
    }

    @Test
    fun `adds to unchecked existing items but not to checked ones`() {
        val first = mergeDrafts(listOf(d("citron", 1.0, "")))[0]
        val checked = first.copy(checked = true)
        val r1 = mergeShopping(listOf(first), listOf(d("Citrons", 2.0, "")))
        assertEquals(1, r1.size)
        assertEquals(3.0, r1[0].quantity)
        val r2 = mergeShopping(listOf(checked), listOf(d("Citrons", 2.0, "")))
        assertEquals(2, r2.size)
        assertEquals(false to 2.0, r2[1].checked to r2[1].quantity)
    }

    @Test
    fun `does not mutate the existing list`() {
        val existing = mergeDrafts(listOf(d("riz", 200.0, "g")))
        mergeShopping(existing, listOf(d("riz", 100.0, "g")))
        assertEquals(200.0, existing[0].quantity)
    }

    // guessAisle

    @Test
    fun `classifies common ingredients`() {
        assertEquals("produce", guessAisle("Carottes"))
        assertEquals("pantry", guessAisle("lait de coco"))
        assertEquals("dairy", guessAisle("lait"))
        assertEquals("meat", guessAisle("blancs de poulet"))
        assertEquals("spices", guessAisle("noix de muscade"))
        assertEquals("fish", guessAisle("saumon fumé"))
        assertEquals("dairy", guessAisle("pâte feuilletée"))
        assertEquals("produce", guessAisle("Poivron rouge"))
        assertEquals("spices", guessAisle("poivre"))
        assertEquals("other", guessAisle("truc inconnu"))
    }

    // unit tidying

    @Test
    fun `promotes large same-unit sums`() {
        assertEquals(Amount(1.0, "l"), addQuantities(Amount(50.0, "cl"), Amount(50.0, "cl")))
        assertEquals(Amount(1.2, "kg"), addQuantities(Amount(600.0, "g"), Amount(600.0, "g")))
    }
}
