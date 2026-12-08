package com.karelisio.mijote.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

/** Port of v1 (tag v1.2.0) `tests/import/ingredientParser.test.ts`. */
class IngredientParserTest {
    /** "⁄", looks like "/" but is a distinct character. */
    private val fractionSlash = "⁄"

    private fun p(line: String) = parseIngredientLine(line)

    private fun data(quantity: Double?, quantityMax: Double?, unit: String, name: String, note: String) =
        IngredientData(quantity, quantityMax, unit, name, note)

    @Test
    fun `parses a plain integer with a simple unit`() {
        assertEquals(data(200.0, null, "g", "farine", ""), p("200 g de farine"))
    }

    @Test
    fun `parses a quantity glued to the unit`() {
        assertEquals(data(200.0, null, "g", "farine", ""), p("200g de farine"))
    }

    @Test
    fun `parses cl glued to the quantity`() {
        assertEquals(data(25.0, null, "cl", "lait", ""), p("25cl de lait"))
    }

    @Test
    fun `parses a decimal quantity with a comma`() {
        assertEquals(data(1.5, null, "kg", "pommes de terre", ""), p("1,5 kg de pommes de terre"))
    }

    @Test
    fun `parses a decimal quantity with a dot`() {
        val r = p("0.5 l de lait")
        assertEquals(0.5, r.quantity)
        assertEquals("l", r.unit)
        assertEquals("lait", r.name)
    }

    @Test
    fun `parses a simple fraction`() {
        assertEquals(data(0.5, null, "", "citron", ""), p("1/2 citron"))
    }

    @Test
    fun `parses a mixed number with a fraction`() {
        val r = p("1 1/2 tasse de farine")
        assertEquals(1.5, r.quantity)
        assertEquals("cup", r.unit)
        assertEquals("farine", r.name)
    }

    @Test
    fun `parses a unicode fraction alone`() {
        val r = p("½ tasse de sucre")
        assertEquals(0.5, r.quantity)
        assertEquals("cup", r.unit)
        assertEquals("sucre", r.name)
    }

    @Test
    fun `parses a unicode fraction glued to an integer`() {
        val r = p("1½ tasses de farine")
        assertEquals(1.5, r.quantity)
        assertEquals("cup", r.unit)
        assertEquals("farine", r.name)
    }

    @Test
    fun `parses a whole number and a spaced unicode fraction (as displayed)`() {
        assertEquals(data(1.5, null, "tbsp", "sucre", ""), p("1 ½ c. à soupe de sucre"))
        assertEquals(2.25, p("2 ¼ tasses de lait").quantity)
        assertEquals(3.75, p("3 ¾ cups flour").quantity)
    }

    @Test
    fun `parses the fraction slash (U+2044) like a slash`() {
        assertEquals(data(0.5, null, "", "citron", ""), p("1${fractionSlash}2 citron"))
        val r = p("1 1${fractionSlash}2 tasse de farine")
        assertEquals(1.5, r.quantity)
        assertEquals("cup", r.unit)
        assertEquals("farine", r.name)
    }

    @Test
    fun `parses a hyphenated mixed number`() {
        assertEquals(data(1.5, null, "cup", "flour", ""), p("1-1/2 cups flour"))
        assertEquals(2.25, p("2-1${fractionSlash}4 tasses de lait").quantity)
    }

    @Test
    fun `keeps "1-2" a range, not a mixed number`() {
        val r = p("1-2 oignons")
        assertEquals(1.0, r.quantity)
        assertEquals(2.0, r.quantityMax)
        assertEquals("oignons", r.name)
    }

    @Test
    fun `parses ranges written with spaced unicode fractions (as displayed)`() {
        val a = p("1–1 ½ c. à soupe de sucre")
        assertEquals(listOf(1.0, 1.5, "tbsp", "sucre"), listOf(a.quantity, a.quantityMax, a.unit, a.name))
        val b = p("1 ½–2 tasses de farine")
        assertEquals(listOf(1.5, 2.0, "cup", "farine"), listOf(b.quantity, b.quantityMax, b.unit, b.name))
    }

    @Test
    fun `parses ¼ and ¾ and ⅓ and ⅔ and ⅛`() {
        assertEquals(0.25, p("¼ tasse de lait").quantity)
        assertEquals(0.75, p("¾ tasse de lait").quantity)
        assertEquals(1.0 / 3, p("⅓ tasse de lait").quantity!!, 0.005)
        assertEquals(2.0 / 3, p("⅔ tasse de lait").quantity!!, 0.005)
        assertEquals(0.125, p("⅛ c. à café de sel").quantity)
    }

    @Test
    fun `parses a range with "à"`() {
        val r = p("2 à 3 œufs")
        assertEquals(2.0, r.quantity)
        assertEquals(3.0, r.quantityMax)
        assertEquals("œufs", r.name)
    }

    @Test
    fun `parses a range with a dash`() {
        val r = p("2-3 oignons")
        assertEquals(2.0, r.quantity)
        assertEquals(3.0, r.quantityMax)
        assertEquals("oignons", r.name)
    }

    @Test
    fun `parses a range with "to"`() {
        val r = p("2 to 3 apples")
        assertEquals(2.0, r.quantity)
        assertEquals(3.0, r.quantityMax)
        assertEquals("apples", r.name)
    }

    @Test
    fun `parses a range with unaccented "a"`() {
        val r = p("2 a 3 carottes")
        assertEquals(2.0, r.quantity)
        assertEquals(3.0, r.quantityMax)
        assertEquals("carottes", r.name)
    }

    @Test
    fun `does not mistake "abricots" for a range separator`() {
        val r = p("2 abricots")
        assertEquals(2.0, r.quantity)
        assertNull(r.quantityMax)
        assertEquals("abricots", r.name)
    }

    @Test
    fun `matches "c, à soupe" (accented, dotted)`() {
        val r = p("2 c. à soupe de miel")
        assertEquals("tbsp", r.unit)
        assertEquals("miel", r.name)
    }

    @Test
    fun `matches "cuillère à soupe" (full word)`() {
        val r = p("1 cuillère à soupe de moutarde")
        assertEquals("tbsp", r.unit)
        assertEquals("moutarde", r.name)
    }

    @Test
    fun `matches "cs" shorthand`() {
        val r = p("2 cs de sucre")
        assertEquals("tbsp", r.unit)
        assertEquals("sucre", r.name)
    }

    @Test
    fun `matches "tbsp" (English)`() {
        val r = p("2 tbsp sugar")
        assertEquals("tbsp", r.unit)
        assertEquals("sugar", r.name)
    }

    @Test
    fun `matches "cac" or "c, à café" (teaspoon)`() {
        val r = p("1 c. à café de levure")
        assertEquals("tsp", r.unit)
        assertEquals("levure", r.name)
    }

    @Test
    fun `does not let "g" match inside "gousse"`() {
        val r = p("3 gousses d’ail")
        assertEquals("clove", r.unit)
        assertEquals("ail", r.name)
    }

    @Test
    fun `strips the "de " article after a unit`() {
        assertEquals("sucre", p("500 g de sucre").name)
    }

    @Test
    fun `strips the "d'" elision article`() {
        val r = p("1 l d'huile d'olive")
        assertEquals("l", r.unit)
        assertEquals("huile d'olive", r.name)
    }

    @Test
    fun `strips the "du " article`() {
        val r = p("1 pincée du sel")
        assertEquals("pinch", r.unit)
        assertEquals("sel", r.name)
    }

    @Test
    fun `strips the "des " article`() {
        val r = p("3 tranches des lardons fumés")
        assertEquals("slice", r.unit)
        assertEquals("lardons fumés", r.name)
    }

    @Test
    fun `extracts a parenthetical note`() {
        val r = p("200 g de farine (tamisée)")
        assertEquals("farine", r.name)
        assertEquals("tamisée", r.note)
    }

    @Test
    fun `extracts a note after a comma when quantity is present`() {
        val r = p("2 oignons, émincés")
        assertEquals("oignons", r.name)
        assertEquals("émincés", r.note)
    }

    @Test
    fun `keeps the whole line as name when there is no quantity (comma kept)`() {
        assertEquals(data(null, null, "", "sel, poivre", ""), p("sel, poivre"))
    }

    @Test
    fun `keeps original case, only trims`() {
        assertEquals("Parmesan râpé", p("  200 g de Parmesan râpé  ").name)
    }

    @Test
    fun `strips a leading "- " bullet`() {
        val r = p("- 2 œufs")
        assertEquals(2.0, r.quantity)
        assertEquals("œufs", r.name)
    }

    @Test
    fun `strips a leading "• " bullet`() {
        val r = p("• 100 g de beurre")
        assertEquals(100.0, r.quantity)
        assertEquals("beurre", r.name)
    }

    @Test
    fun `strips a leading "* " bullet`() {
        val r = p("* 1 pincée de sel")
        assertEquals("pinch", r.unit)
        assertEquals("sel", r.name)
    }

    @Test
    fun `handles a quantity with no unit and no article`() {
        assertEquals(data(3.0, null, "", "œufs", ""), p("3 œufs"))
    }

    @Test
    fun `parses "1 cup milk" (English cup)`() {
        val r = p("1 cup milk")
        assertEquals("cup", r.unit)
        assertEquals("milk", r.name)
    }

    @Test
    fun `parses "3 cloves garlic" (English)`() {
        val r = p("3 cloves garlic")
        assertEquals("clove", r.unit)
        assertEquals("garlic", r.name)
    }

    @Test
    fun `parses kg with a plural French unit word`() {
        val r = p("2 kilos de carottes")
        assertEquals("kg", r.unit)
        assertEquals("carottes", r.name)
    }

    @Test
    fun `parses an empty line`() {
        assertEquals(data(null, null, "", "", ""), p(""))
    }

    @Test
    fun `parses a note with both parentheses and a trailing word`() {
        val r = p("2 tomates (bien mûres) pelées")
        assertEquals("tomates pelées", r.name)
        assertEquals("bien mûres", r.note)
    }

    // parseIngredientLine — unit words that are the ingredient

    @Test
    fun `keeps "10 noix" as ten walnuts instead of a unit without name`() {
        assertEquals(data(10.0, null, "", "noix", ""), p("10 noix"))
        val r = p("3 gousses")
        assertEquals(listOf(3.0, "", "gousses"), listOf(r.quantity, r.unit, r.name))
    }

    @Test
    fun `reads names that start with a unit word`() {
        val a = p("1 bouquet garni")
        assertEquals(listOf(1.0, "", "bouquet garni"), listOf(a.quantity, a.unit, a.name))
        val b = p("2 noix de coco râpées")
        assertEquals(listOf("", "noix de coco râpées"), listOf(b.unit, b.name))
        val c = p("12 noix de Saint-Jacques")
        assertEquals(listOf("", "noix de Saint-Jacques"), listOf(c.unit, c.name))
    }

    @Test
    fun `still reads real units`() {
        assertEquals(listOf("knob", "beurre"), p("1 noix de beurre").let { listOf(it.unit, it.name) })
        assertEquals(listOf("bunch", "persil"), p("1 bouquet de persil").let { listOf(it.unit, it.name) })
        assertEquals(listOf("clove", "ail"), p("2 gousses d’ail").let { listOf(it.unit, it.name) })
    }
}

/** v1 "quantity round trip (display → parse)": re-parsing a displayed line gives the same quantity back. */
@RunWith(Parameterized::class)
class QuantityRoundTripTest(private val lang: String, private val unit: String) {
    companion object {
        private val QUANTITIES = listOf(0.25, 1.0 / 3, 0.5, 2.0 / 3, 0.75, 1.0, 1.25, 1.5, 2.0, 2.5, 3.75, 10.0)

        @JvmStatic
        @Parameterized.Parameters(name = "{0}, unit \"{1}\"")
        fun cases() = listOf("fr", "en").flatMap { lang -> listOf("", "g", "ml", "tsp", "tbsp", "cup", "clove").map { arrayOf(lang, it) } }
    }

    @Test
    fun roundTrip() {
        for (q in QUANTITIES) {
            val label = if (unit.isNotEmpty()) formatUnit(unit, q, lang) else ""
            val line = listOf(formatQuantity(q, lang, unit), label, "sucre").filter { it.isNotEmpty() }.joinToString(" ")
            val r = parseIngredientLine(line)
            assertTrue(line, kotlin.math.abs((r.quantity ?: Double.NaN) - q) < 0.02)
            assertNull(line, r.quantityMax)
            assertEquals(line, unit, r.unit)
            assertEquals(line, "sucre", r.name)
        }
    }
}
