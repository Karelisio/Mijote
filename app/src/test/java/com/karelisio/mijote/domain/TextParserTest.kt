package com.karelisio.mijote.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Port of v1 (tag v1.2.0) `tests/import/textParser.test.ts`. */
class TextParserTest {
    private fun s(name: String, vararg lines: String) = ImportedSection(name, lines.toList())

    @Test
    fun `parses a text with headings, sub-sections and a numbered steps list`() {
        val r = parseRecipeText(
            """
            Tarte aux pommes
            Pour 6 personnes
            Préparation : 20 min
            Cuisson : 45 min

            Ingrédients
            Pour la pâte :
            - 250 g de farine
            - 125 g de beurre
            - 1 pincée de sel

            Pour la garniture :
            - 4 pommes
            - 50 g de sucre

            Préparation
            1. Préparer la pâte et foncer le moule.
            2. Disposer les pommes coupées en lamelles.
            3. Cuire 45 minutes à 180°C.

            Notes
            Se déguste tiède.
            Regarde cette recette https://www.example.com/tarte via un ami
            """.trimIndent(),
        )
        assertEquals("Tarte aux pommes", r.title)
        assertEquals(6, r.servings)
        assertEquals(20, r.prepMinutes)
        assertEquals(45, r.cookMinutes)
        assertEquals("https://www.example.com/tarte", r.sourceUrl)
        assertEquals(2, r.sections.size)
        assertEquals(s("Pâte", "250 g de farine", "125 g de beurre", "1 pincée de sel"), r.sections[0])
        assertEquals(s("Garniture", "4 pommes", "50 g de sucre"), r.sections[1])
        assertEquals(
            listOf("Préparer la pâte et foncer le moule.", "Disposer les pommes coupées en lamelles.", "Cuire 45 minutes à 180°C."),
            r.steps,
        )
        assertEquals("Se déguste tiède.", r.notes)
        assertNull(r.category)
        assertEquals(emptyList<String>(), r.tags)
        assertNull(r.imageUrl)
    }

    @Test
    fun `parses a text with no headings at all (shape-based heuristics)`() {
        val r = parseRecipeText(
            """
            Salade de tomates
            2 tomates
            1 oignon rouge
            1 c. à soupe d'huile d'olive
            Couper les tomates en dés et mélanger avec l'oignon émincé.
            Assaisonner avec l'huile d'olive, du sel et du poivre puis servir frais.
            """.trimIndent(),
        )
        assertEquals("Salade de tomates", r.title)
        assertEquals(1, r.sections.size)
        assertEquals("", r.sections[0].name)
        assertEquals(listOf("2 tomates", "1 oignon rouge", "1 c. à soupe d'huile d'olive"), r.sections[0].lines)
        assertEquals(
            listOf(
                "Couper les tomates en dés et mélanger avec l'oignon émincé.",
                "Assaisonner avec l'huile d'olive, du sel et du poivre puis servir frais.",
            ),
            r.steps,
        )
    }

    @Test
    fun `parses an English text with "Serves" and "Prep time"`() {
        val r = parseRecipeText(
            """
            Pancakes
            Serves 4
            Prep time: 10 minutes
            Cook time: 15 minutes

            Ingredients
            - 200g flour
            - 2 eggs
            - 300ml milk

            Instructions
            1. Mix the flour and eggs.
            2. Whisk in the milk until smooth.
            3. Cook on a hot griddle.
            """.trimIndent(),
        )
        assertEquals("Pancakes", r.title)
        assertEquals(4, r.servings)
        assertEquals(10, r.prepMinutes)
        assertEquals(15, r.cookMinutes)
        assertEquals(listOf(s("", "200g flour", "2 eggs", "300ml milk")), r.sections)
        assertEquals(listOf("Mix the flour and eggs.", "Whisk in the milk until smooth.", "Cook on a hot griddle."), r.steps)
    }

    @Test
    fun `parses a bare-bones text with just a title and an ingredients heading`() {
        val r = parseRecipeText(
            """
            Riz cantonais

            Ingrédients
            - 2 tasses de riz cuit
            - 2 œufs
            - 100 g de petits pois

            Étapes
            Faire revenir les œufs battus.
            Ajouter le riz et les petits pois, bien mélanger.
            """.trimIndent(),
        )
        assertEquals("Riz cantonais", r.title)
        assertEquals(listOf(s("", "2 tasses de riz cuit", "2 œufs", "100 g de petits pois")), r.sections)
        assertEquals(listOf("Faire revenir les œufs battus.", "Ajouter le riz et les petits pois, bien mélanger."), r.steps)
        assertNull(r.servings)
        assertNull(r.prepMinutes)
        assertNull(r.cookMinutes)
        assertNull(r.sourceUrl)
    }

    @Test
    fun `extracts "Portions - 6" style metadata`() {
        val r = parseRecipeText(
            """
            Soupe de potiron
            Portions : 6

            Ingrédients
            - 1 kg de potiron
            - 1 oignon

            Préparation
            Cuire le potiron et l'oignon puis mixer.
            """.trimIndent(),
        )
        assertEquals(6, r.servings)
    }

    // parseRecipeText — metadata stays in the header

    @Test
    fun `keeps cooking steps that mention a duration or a number of portions`() {
        val r = parseRecipeText(
            """
            Pâtes au beurre
            Serves 2
            Cook time: 12 minutes

            Ingredients
            200 g pasta
            Instructions
            Cook the pasta for 10 minutes.
            Cook for 5 min, stirring often.
            Cuisson : enfourner 30 min à 180°C.
            Couper le gâteau en 8 portions.
            """.trimIndent(),
        )
        assertEquals(2, r.servings)
        assertEquals(12, r.cookMinutes)
        assertEquals(
            listOf(
                "Cook the pasta for 10 minutes.",
                "Cook for 5 min, stirring often.",
                "Cuisson : enfourner 30 min à 180°C.",
                "Couper le gâteau en 8 portions.",
            ),
            r.steps,
        )
    }

    @Test
    fun `does not read metadata from steps, even without a header value`() {
        val r = parseRecipeText(
            """
            Gâteau
            Ingrédients
            3 œufs
            Préparation
            Cook for 5 min, stirring often.
            Temps de cuisson : 30 min
            Couper le gâteau en 8 portions.
            """.trimIndent(),
        )
        assertNull(r.servings)
        assertNull(r.cookMinutes)
        assertEquals(3, r.steps.size)
    }

    @Test
    fun `never overwrites a value found first`() {
        val r = parseRecipeText(
            """
            Tarte
            Pour 6 personnes
            Cuisson : 45 min
            Temps de cuisson : 50 min
            Portions : 8
            Ingrédients
            4 pommes
            """.trimIndent(),
        )
        assertEquals(6, r.servings)
        assertEquals(45, r.cookMinutes)
    }

    @Test
    fun `reads the usual header forms before the first ingredient when there is no heading`() {
        val r = parseRecipeText(
            """
            Salade de tomates
            Pour 4 à 6 personnes
            Temps de préparation : 15 minutes
            Cuisson : 1 h 10
            2 tomates
            1 oignon rouge
            Prep time: 40 min
            """.trimIndent(),
        )
        assertEquals(4, r.servings)
        assertEquals(15, r.prepMinutes)
        assertEquals(70, r.cookMinutes)
        // After the first ingredient, a metadata-looking line is ordinary text.
        assertEquals(listOf("Prep time: 40 min"), r.steps)
    }

    @Test
    fun `reads a range of servings as the lower bound`() {
        val r = parseRecipeText("Crêpes\n4 à 6 personnes\n250 g de farine")
        assertEquals(4, r.servings)
        assertEquals(listOf(s("", "250 g de farine")), r.sections)
    }

    @Test
    fun `reads the number of servings that opens the ingredients list`() {
        val r = parseRecipeText("Crêpes\nIngrédients\nPour 4 personnes\n250 g de farine\nPréparation\nCouper en 8 portions.")
        assertEquals(4, r.servings)
        assertEquals(listOf(s("", "250 g de farine")), r.sections)
        assertEquals(listOf("Couper en 8 portions."), r.steps)
    }

    @Test
    fun `only takes a pure duration after the label`() {
        val r = parseRecipeText("Pain\nPréparation : 20 min + 1 h de repos\nCuisson : 35 minutes environ\nIngrédients\n500 g de farine")
        assertNull(r.prepMinutes)
        assertEquals(35, r.cookMinutes)
    }

    // parseRecipeText — ingredient sub-sections

    @Test
    fun `keeps short ingredient lines without a quantity as ingredients`() {
        val r = parseRecipeText("Quiche\nIngrédients\n3 œufs\nSel et poivre\n20 cl de crème\nHuile d olive\n1 oignon\nÉtapes\nMélanger.")
        assertEquals(listOf(s("", "3 œufs", "Sel et poivre", "20 cl de crème", "Huile d olive", "1 oignon")), r.sections)
    }

    @Test
    fun `starts a sub-section on "…-" or "Pour la-le-les …" lines`() {
        val r = parseRecipeText(
            "Tarte\nIngrédients\nPour la pâte\n250 g de farine\nGarniture :\n4 pommes\nPour l'assemblage\n1 jaune d'œuf\nPréparation\nCuire.",
        )
        assertEquals(
            listOf(s("Pâte", "250 g de farine"), s("Garniture", "4 pommes"), s("Assemblage", "1 jaune d'œuf")),
            r.sections,
        )
    }

    // parseRecipeText — numbered steps without headings

    @Test
    fun `classifies "1, …" lines as steps, not ingredients`() {
        val r = parseRecipeText("Salade\n2 tomates\n1,5 kg de pommes de terre\n1. Mélanger les tomates.\n2) Servir frais.")
        assertEquals(listOf(s("", "2 tomates", "1,5 kg de pommes de terre")), r.sections)
        assertEquals(listOf("Mélanger les tomates.", "Servir frais."), r.steps)
    }

    // guessCategoryFromTitle

    @Test
    fun `guesses common dishes`() {
        assertEquals("dessert", guessCategoryFromTitle("Gâteau au yaourt"))
        assertEquals("starter", guessCategoryFromTitle("Velouté de potimarron"))
        assertNull(guessCategoryFromTitle("Poulet rôti"))
    }
}
