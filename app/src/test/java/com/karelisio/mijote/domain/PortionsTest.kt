package com.karelisio.mijote.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Port of v1 (tag v1.2.0) `tests/features/portions.test.ts`. */
class PortionsTest {
    private fun ing(quantity: Double, unit: String, quantityMax: Double? = null, name: String = "x") =
        IngredientData(quantity, quantityMax, unit, name, "")

    // roundSmart

    @Test
    fun `rounds metric amounts to practical steps`() {
        assertEquals(330.0, roundSmart(333.33, "g"), 0.0)
        assertEquals(85.0, roundSmart(83.3, "g"), 0.0)
        assertEquals(6.5, roundSmart(6.7, "g"), 0.0)
        assertEquals(12.0, roundSmart(12.4, "g"), 0.0)
        assertEquals(1650.0, roundSmart(1666.0, "ml"), 0.0)
        // Metric amounts are rounded in g / ml whatever the unit: 12,4 cl is not 10 cl (−19 %).
        assertEquals(12.5, roundSmart(12.4, "cl"), 0.0)
        assertEquals(0.25, roundSmart(0.25, "kg"), 0.0)
        assertEquals(0.15, roundSmart(0.15, "kg"), 0.0)
        assertEquals(1.5, roundSmart(1.5, "kg"), 0.0)
        assertEquals(0.125, roundSmart(0.125, "l"), 0.0)
    }

    @Test
    fun `rounds spoons to quarters or thirds`() {
        assertEquals(1.5, roundSmart(1.5, "tbsp"), 0.0)
        assertEquals(2.0 / 3, roundSmart(0.66, "tsp"), 0.005)
        assertEquals(4.0 / 3, roundSmart(1.3, "tbsp"), 0.005)
        assertEquals(0.25, roundSmart(0.1, "tsp"), 0.0)
    }

    @Test
    fun `rounds countable items to halves then whole numbers`() {
        assertEquals(2.5, roundSmart(2.67, ""), 0.0)
        assertEquals(0.5, roundSmart(0.2, ""), 0.0)
        assertEquals(5.0, roundSmart(5.33, ""), 0.0)
        assertEquals(1.5, roundSmart(1.4, "clove"), 0.0)
        assertEquals(5.0, roundSmart(4.6, "clove"), 0.0)
    }

    // scaling

    @Test
    fun `keeps quantities untouched at factor 1 and null stays null`() {
        assertEquals(3.0, scaleQuantity(3.0, 1.0, ""))
        assertNull(scaleQuantity(null, 2.0, "g"))
    }

    @Test
    fun `scales 4 → 6 servings`() {
        assertEquals(380.0, scaleQuantity(250.0, 6.0 / 4, "g"))
        assertEquals(6.0, scaleQuantity(4.0, 6.0 / 4, ""))
        assertEquals(1.5, scaleQuantity(1.0, 6.0 / 4, "pinch"))
    }

    @Test
    fun `switches to kg - l above 1000`() {
        val r = scaleIngredient(ing(600.0, "g", name = "poulet"), 2.0)
        assertEquals(1.2 to "kg", r.quantity to r.unit)
        val l = scaleIngredient(ing(50.0, "cl", name = "lait"), 3.0)
        assertEquals(1.5 to "l", l.quantity to l.unit)
    }

    @Test
    fun `switches to g - cl - ml below 1 kg - 1 l once scaled`() {
        fun amount(quantity: Double, unit: String, factor: Double, quantityMax: Double? = null) =
            formatAmount(scaleIngredient(ing(quantity, unit, quantityMax), factor), "fr")
        assertEquals("250 g", amount(1.0, "kg", 1.0 / 4))
        assertEquals("150 g", amount(0.3, "kg", 1.0 / 2))
        assertEquals("12,5 cl", amount(0.5, "l", 1.0 / 4))
        assertEquals("12,5 cl", amount(0.25, "l", 1.0 / 2))
        assertEquals("12,5 cl", amount(50.0, "cl", 1.0 / 4))
        assertEquals("5 ml", amount(1.0, "cl", 1.0 / 2))
        assertEquals("50 ml", amount(200.0, "ml", 1.0 / 4))
        assertEquals("1,5 kg", amount(1.0, "kg", 3.0 / 2))
        assertEquals("1,5 l", amount(2.0, "l", 3.0 / 4))
        assertEquals("100–150 g", amount(0.2, "kg", 1.0 / 2, 0.3))
        assertEquals("0,8–1,2 kg", amount(200.0, "g", 4.0, 300.0))
    }

    @Test
    fun `keeps what was typed at the original number of servings`() {
        fun at1(quantity: Double, unit: String) = scaleIngredient(ing(quantity, unit), 1.0).let { it.quantity to it.unit }
        assertEquals(0.5 to "kg", at1(0.5, "kg"))
        assertEquals(25.0 to "cl", at1(25.0, "cl"))
        assertEquals(1.5 to "kg", at1(1500.0, "g"))
    }

    @Test
    fun `scales ranges`() {
        val r = scaleIngredient(ing(2.0, "", 3.0, "œufs"), 2.0)
        assertEquals(4.0 to 6.0, r.quantity to r.quantityMax)
    }

    // formatQuantity

    @Test
    fun `uses unicode fractions for non-metric units`() {
        assertEquals("1 ½", formatQuantity(1.5, "fr", "tbsp"))
        assertEquals("¼", formatQuantity(0.25, "fr", "tsp"))
        assertEquals("⅔", formatQuantity(2.0 / 3, "en", ""))
        assertEquals("3", formatQuantity(3.0, "fr", ""))
    }

    @Test
    fun `uses a decimal comma in French for metric units`() {
        assertEquals("1,25", formatQuantity(1.25, "fr", "kg"))
        assertEquals("1.25", formatQuantity(1.25, "en", "kg"))
        assertEquals("250", formatQuantity(250.0, "fr", "g"))
    }
}
