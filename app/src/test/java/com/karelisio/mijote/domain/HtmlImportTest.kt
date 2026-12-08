package com.karelisio.mijote.domain

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import org.jsoup.Jsoup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

private fun fixture(name: String): String = HtmlImportTest::class.java.getResource("/fixtures/$name")!!.readText()

private fun s(name: String, vararg lines: String) = ImportedSection(name, lines.toList())

/** Port of v1 (tag v1.2.0) `tests/import/html.test.ts` (one class per v1 `describe`). */
class HtmlImportTest {
    // parseRecipeHtml — marmiton.html (JSON-LD)
    private val marmitonUrl = "https://www.marmiton.org/recettes/recette_tarte-tatin_12345.aspx"
    private val marmiton by lazy { parseRecipeHtml(fixture("marmiton.html"), marmitonUrl) }

    @Test
    fun `marmiton - parses successfully`() = assertNotNull(marmiton)

    @Test
    fun `marmiton - decodes HTML entities in the title`() = assertEquals("La tarte Tatin de l'auberge", marmiton?.title)

    @Test
    fun `marmiton - extracts servings and durations`() {
        assertEquals(4, marmiton?.servings)
        assertEquals(20, marmiton?.prepMinutes)
        assertEquals(45, marmiton?.cookMinutes)
    }

    @Test
    fun `marmiton - extracts ingredients into a single default section`() {
        assertEquals(1, marmiton?.sections?.size)
        assertEquals("", marmiton?.sections?.get(0)?.name)
        assertEquals(5, marmiton?.sections?.get(0)?.lines?.size)
    }

    @Test
    fun `marmiton - extracts steps from HowToStep`() {
        assertEquals(4, marmiton?.steps?.size)
        assertEquals("Préparer la pâte sablée et la laisser reposer 30 minutes.", marmiton?.steps?.get(0))
    }

    @Test
    fun `marmiton - resolves the image to an absolute URL (first of the array)`() =
        assertEquals("https://cdn.marmiton.org/images/tarte-tatin-400.jpg", marmiton?.imageUrl)

    @Test
    fun `marmiton - extracts tags from the keywords string`() =
        assertEquals(listOf("tarte", "pomme", "dessert", "automne"), marmiton?.tags)

    @Test
    fun `marmiton - maps the category`() = assertEquals("dessert", marmiton?.category)

    @Test
    fun `marmiton - sets sourceUrl to the page URL`() = assertEquals(marmitonUrl, marmiton?.sourceUrl)

    // parseRecipeHtml — 750g.html (JSON-LD with HowToSection)
    private val r750g by lazy { parseRecipeHtml(fixture("750g.html"), "https://www.750g.com/quiche-lorraine-r12345.htm") }

    @Test
    fun `750g - parses successfully`() = assertNotNull(r750g)

    @Test
    fun `750g - has the right title and servings`() {
        assertEquals("Quiche lorraine maison", r750g?.title)
        assertEquals(6, r750g?.servings)
    }

    @Test
    fun `750g - derives prepMinutes from totalTime - cookTime`() {
        assertEquals(35, r750g?.cookMinutes)
        assertEquals(15, r750g?.prepMinutes)
    }

    @Test
    fun `750g - extracts 5 ingredients`() = assertEquals(5, r750g?.sections?.get(0)?.lines?.size)

    @Test
    fun `750g - flattens HowToSection steps, ignoring section names`() {
        assertEquals(5, r750g?.steps?.size)
        assertEquals("Étaler la pâte brisée dans un moule.", r750g?.steps?.get(0))
        assertEquals("Verser sur la pâte et cuire 35 minutes à 200°C.", r750g?.steps?.get(4))
    }

    @Test
    fun `750g - resolves the ImageObject url`() = assertEquals("https://images.750g.com/quiche-lorraine.jpg", r750g?.imageUrl)

    @Test
    fun `750g - combines keywords and recipeCuisine into tags`() =
        assertEquals(listOf("quiche", "lorraine", "lardons", "française"), r750g?.tags)

    @Test
    fun `750g - maps "Plat principal" to main`() = assertEquals("main", r750g?.category)

    // parseRecipeHtml — cuisineaz.html (no JSON-LD, site heuristics)
    private val cuisineaz by lazy {
        parseRecipeHtml(fixture("cuisineaz.html"), "https://www.cuisineaz.com/recettes/poulet-basquaise-12345.aspx")
    }

    @Test
    fun `cuisineaz - parses successfully`() = assertNotNull(cuisineaz)

    @Test
    fun `cuisineaz - gets the title from h1 (no og-title present)`() = assertEquals("Poulet basquaise traditionnel", cuisineaz?.title)

    @Test
    fun `cuisineaz - has no servings or duration metadata (not present in markup)`() {
        assertNull(cuisineaz?.servings)
        assertNull(cuisineaz?.prepMinutes)
        assertNull(cuisineaz?.cookMinutes)
    }

    @Test
    fun `cuisineaz - extracts ingredients from #ingredients li`() {
        assertEquals(1, cuisineaz?.sections?.size)
        assertEquals(5, cuisineaz?.sections?.get(0)?.lines?.size)
    }

    @Test
    fun `cuisineaz - extracts steps from #preparation p`() = assertEquals(3, cuisineaz?.steps?.size)

    @Test
    fun `cuisineaz - resolves the image from og-image`() =
        assertEquals("https://static.cuisineaz.com/imgs/poulet-basquaise.jpg", cuisineaz?.imageUrl)

    @Test
    fun `cuisineaz - has no tags or category (heuristics does not set them)`() {
        assertEquals(emptyList<String>(), cuisineaz?.tags)
        assertNull(cuisineaz?.category)
    }

    // parseRecipeHtml — microdata.html (schema.org microdata)
    private val microdata by lazy { parseRecipeHtml(fixture("microdata.html"), "https://www.example-blog.fr/recettes/ratatouille") }

    @Test
    fun `microdata - parses successfully`() = assertNotNull(microdata)

    @Test
    fun `microdata - gets the title from the Recipe scope, not the nested author`() =
        assertEquals("Ratatouille provençale", microdata?.title)

    @Test
    fun `microdata - extracts servings and durations from datetime attributes`() {
        assertEquals(4, microdata?.servings)
        assertEquals(15, microdata?.prepMinutes)
        assertEquals(40, microdata?.cookMinutes)
    }

    @Test
    fun `microdata - extracts 4 ingredients`() = assertEquals(4, microdata?.sections?.get(0)?.lines?.size)

    @Test
    fun `microdata - extracts 3 steps from itemListElement or HowToStep`() {
        assertEquals(3, microdata?.steps?.size)
        assertEquals("Laisser mijoter 30 minutes à feu doux.", microdata?.steps?.get(2))
    }

    @Test
    fun `microdata - resolves a relative image src to an absolute URL`() =
        assertEquals("https://www.example-blog.fr/images/ratatouille.jpg", microdata?.imageUrl)

    @Test
    fun `microdata - splits keywords into tags`() = assertEquals(listOf("légumes", "été", "provence"), microdata?.tags)

    @Test
    fun `microdata - maps "Accompagnement" to side`() = assertEquals("side", microdata?.category)

    // parseRecipeHtml — generic-blog.html (no structured data)
    private val blog by lazy { parseRecipeHtml(fixture("generic-blog.html"), "https://blog.example.com/recettes/cheesecake-citron") }

    @Test
    fun `generic blog - parses successfully`() = assertNotNull(blog)

    @Test
    fun `generic blog - gets the title from og-title`() = assertEquals("Cheesecake au citron", blog?.title)

    @Test
    fun `generic blog - splits ingredients into named sub-sections`() {
        assertEquals(2, blog?.sections?.size)
        assertEquals(listOf("Pâte", "Garniture"), blog?.sections?.map { it.name })
        assertEquals(2, blog?.sections?.get(0)?.lines?.size)
        assertEquals(3, blog?.sections?.get(1)?.lines?.size)
    }

    @Test
    fun `generic blog - extracts 4 steps from the ordered list`() = assertEquals(4, blog?.steps?.size)

    @Test
    fun `generic blog - resolves the image from og-image`() =
        assertEquals("https://blog.example.com/images/cheesecake.jpg", blog?.imageUrl)

    @Test
    fun `generic blog - has no tags or category`() {
        assertEquals(emptyList<String>(), blog?.tags)
        assertNull(blog?.category)
    }

    // parseRecipeHtml — no-recipe.html

    @Test
    fun `returns null for a page with no recipe content`() =
        assertNull(parseRecipeHtml(fixture("no-recipe.html"), "https://blog.example.com/articles/choisir-couteau"))
}

/** v1 "extractHeuristics — generic blog pages". */
class GenericBlogHeuristicsTest {
    private fun parse(body: String) =
        extractHeuristics(Jsoup.parse("<html><body>$body</body></html>"), "https://blog.example.com/recette")

    @Test
    fun `reads each list once and stops at the comments, forms, footer and menus`() {
        val r = parse(
            """
            <nav><ul><li>Accueil</li><li>Recettes</li></ul></nav>
            <article>
              <h1>Tarte</h1>
              <p><strong>Temps de préparation : 20 min</strong></p>
              <h2>Ingrédients</h2>
              <ul><li>200 g de farine</li><li>3 œufs</li></ul>
              <h2>Préparation</h2>
              <ol><li><p>Mélanger la farine.</p></li><li><p>Cuire <strong>20 min</strong>.</p></li></ol>
              <p><strong>Ne pas trop cuire.</strong></p>
              <h2>Commentaires</h2>
              <p>Super recette, merci !</p>
              <ul><li>Répondre</li></ul>
            </article>
            <form class="newsletter"><p>Inscrivez-vous</p></form>
            <footer><ul><li>Mentions légales</li></ul></footer>
            """,
        )
        assertEquals(listOf(s("", "200 g de farine", "3 œufs")), r?.sections)
        assertEquals(listOf("Mélanger la farine.", "Cuire 20 min.", "Ne pas trop cuire."), r?.steps)
    }

    @Test
    fun `knows the usual steps headings`() {
        for (heading in listOf("Mode de préparation", "La préparation", "Réalisation", "Étapes de la recette")) {
            val r = parse("<h2>Ingrédients</h2><ul><li>1 citron</li></ul><h2>$heading</h2><p>Presser.</p>")
            assertEquals(heading, listOf("Presser."), r?.steps)
        }
    }

    @Test
    fun `keeps the steps going across "Étape n" sub-headings`() {
        val r = parse(
            """
            <h2>Ingrédients</h2><ul><li>1 citron</li></ul>
            <h2>Préparation</h2>
            <h4>Étape 1</h4><p>Presser.</p>
            <h4>Le conseil du chef</h4><p>Filtrer le jus.</p>
            <h2>Commentaires</h2><p>Top !</p>
            """,
        )
        assertEquals(listOf("Presser.", "Filtrer le jus."), r?.steps)
    }

    @Test
    fun `does not take "Temps de préparation" for the steps heading`() {
        val r = parse(
            """
            <h2>Ingrédients</h2>
            <ul><li>1 citron</li></ul>
            <h3>Temps de préparation</h3>
            <p>15 minutes</p>
            <h2>Étapes</h2>
            <p>Presser le citron.</p>
            """,
        )
        assertEquals(listOf("1 citron"), r?.sections?.get(0)?.lines)
        assertEquals(listOf("Presser le citron."), r?.steps)
    }

    @Test
    fun `keeps to the main content and ends the steps at the next heading of the same level`() {
        val r = parse(
            """
            <div class="sidebar"><h2>Préparation</h2><p>Nos meilleures recettes</p></div>
            <main>
              <article>
                <h3>Ingrédients</h3>
                <p><strong>Pour la sauce :</strong></p>
                <ul><li>2 tomates</li></ul>
                <h3>Préparation</h3>
                <h4>Étape 1</h4>
                <p>Couper les tomates.</p>
                <p>Cuire 10 min.</p>
                <h3>Vous aimerez aussi</h3>
                <ul><li>Gratin de courgettes</li></ul>
                <p>Partagez cette recette !</p>
              </article>
            </main>
            <div class="widget"><ul><li>Archives</li></ul></div>
            """,
        )
        assertEquals(listOf(s("Sauce", "2 tomates")), r?.sections)
        assertEquals(listOf("Couper les tomates.", "Cuire 10 min."), r?.steps)
    }

    @Test
    fun `keeps a page-wide form wrapping the whole content`() {
        val r = parse(
            """
            <form id="aspnetForm">
              <h2>Ingrédients</h2><ul><li>1 poulet</li></ul>
              <h2>Préparation</h2><ol><li>Rôtir 1 h.</li></ol>
            </form>
            """,
        )
        assertEquals(listOf("1 poulet"), r?.sections?.get(0)?.lines)
        assertEquals(listOf("Rôtir 1 h."), r?.steps)
    }
}

/** v1 "extractJsonLd — durations and instructions". */
class JsonLdTest {
    private fun page(extra: JsonObject): ImportedRecipe? {
        val recipe = buildJsonObject {
            put("@type", "Recipe")
            put("name", "Soupe")
            putJsonArray("recipeIngredient") { add(JsonPrimitive("2 carottes")) }
            extra.forEach { (k, v) -> put(k, v) }
        }
        return parseRecipeHtml(
            "<html><head><script type=\"application/ld+json\">$recipe</script></head><body></body></html>",
            "https://example.com/soupe",
        )
    }

    private fun page(vararg fields: Pair<String, String>) = page(JsonObject(fields.associate { (k, v) -> k to JsonPrimitive(v) }))

    @Test
    fun `reads long ISO forms, text durations and a lone total time`() {
        page("prepTime" to "P0Y0M0DT0H20M0.000S", "cookTime" to "PT1H").let { assertEquals(20 to 60, it?.prepMinutes to it?.cookMinutes) }
        page("prepTime" to "20 min", "cookTime" to "1 h 10").let { assertEquals(20 to 70, it?.prepMinutes to it?.cookMinutes) }
        page("totalTime" to "PT45M").let { assertEquals(45 to null, it?.prepMinutes to it?.cookMinutes) }
    }

    @Test
    fun `splits HTML instructions written on a single line`() {
        assertEquals(listOf("Éplucher.", "Cuire 20 min."), page("recipeInstructions" to "<p>Éplucher.</p><p>Cuire 20 min.</p>")?.steps)
        assertEquals(listOf("Éplucher.", "Couper.", "Cuire."), page("recipeInstructions" to "Éplucher.<br>Couper.<br/>Cuire.")?.steps)
        assertEquals(listOf("Éplucher.", "Cuire."), page("recipeInstructions" to "<ol><li>Éplucher.</li><li>Cuire.</li></ol>")?.steps)
        assertEquals(
            listOf("Éplucher.", "Cuire."),
            page("recipeInstructions" to "&lt;p&gt;Éplucher.&lt;/p&gt;&lt;p&gt;Cuire.&lt;/p&gt;")?.steps,
        )
        // One HowToStep stays one step.
        val oneStep = buildJsonObject {
            putJsonArray("recipeInstructions") {
                add(buildJsonObject { put("@type", "HowToStep"); put("text", "<p>Éplucher.</p><p>Puis couper.</p>") })
            }
        }
        assertEquals(listOf("Éplucher. Puis couper."), page(oneStep)?.steps)
    }
}
