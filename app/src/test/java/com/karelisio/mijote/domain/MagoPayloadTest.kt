package com.karelisio.mijote.domain

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Port of v1 (tag v1.2.0) `tests/features/magoPayload.test.ts`, plus the exact v1 JSON. */
class MagoPayloadTest {
    // base64url

    @Test
    fun `round-trips UTF-8 text without padding or unsafe chars`() {
        val s = "Crème brûlée — œufs ½ 🍳 ??>>"
        val enc = encodeBase64Url(s)
        assertTrue(Regex("^[A-Za-z0-9_-]+$").matches(enc))
        assertEquals(s, decodeBase64Url(enc))
    }

    // buildMagoPayload

    @Test
    fun `merges duplicates and maps categories and units`() {
        val p = buildMagoPayload(
            listOf(
                ShoppingDraft("Farine", 250.0, "g", recipeTitle = "Crêpes"),
                ShoppingDraft("farine", 200.0, "g", recipeTitle = "Quiche"),
                ShoppingDraft("Lait", 1.0, "tbsp", recipeTitle = "Crêpes", note = "entier"),
                ShoppingDraft("Poulet", 600.0, "g", recipeTitle = "Curry"),
                ShoppingDraft("Truc", null, ""),
            ),
            listName = "  Courses  ",
            lang = "fr",
        )
        assertEquals(1, p.version)
        assertEquals("Mijote", p.source)
        assertEquals("Courses", p.listName)
        assertEquals(4, p.items.size)
        assertEquals(MagoItem("Farine", 450.0, "g", "Pantry", "", "Crêpes, Quiche"), p.items[0])
        assertEquals(listOf("c. à soupe", "Laiterie", "entier"), p.items[1].let { listOf(it.unit, it.category, it.note) })
        assertEquals("Viande", p.items[2].category)
        assertEquals(listOf(null, "", "Autres", ""), p.items[3].let { listOf(it.quantity, it.unit, it.category, it.recipeTitle) })
    }

    @Test
    fun `omits an empty list name`() {
        val p = buildMagoPayload(listOf(ShoppingDraft("Sel", null, "")), listName = " ", lang = "en")
        assertNull(p.listName)
        assertTrue("listName" !in p.toJson())
    }

    @Test
    fun `builds a mago-import deep link that decodes back to the payload`() {
        val p = buildMagoPayload(listOf(ShoppingDraft("Œufs", 6.0, "")), listName = null, lang = "fr")
        val url = buildMagoUrl(p)
        assertTrue(url.startsWith("mago://import?data="))
        val json = decodeBase64Url(url.substringAfter("?data="))
        assertEquals(p.toJson(), json)
        assertEquals(Json.parseToJsonElement(p.toJson()), Json.parseToJsonElement(json))
    }

    @Test
    fun `writes exactly the JSON and link of v1`() {
        // Expected strings produced by the v1 code (JSON.stringify, btoa): key order with listName
        // last, 450 not 450.0, JS escapes and number forms.
        val p = buildMagoPayload(
            listOf(
                ShoppingDraft("Farine", 250.0, "g", recipeTitle = "Crêpes"),
                ShoppingDraft("farine", 200.0, "g", recipeTitle = "Quiche"),
                ShoppingDraft("Lait \"entier\"", 1.0 / 3, "tbsp", recipeTitle = "Crêpes", note = "a\\b\n\t\u0001é"),
                ShoppingDraft("Poulet", 600.0, "g", recipeTitle = "Curry"),
                ShoppingDraft("Truc", null, ""),
                ShoppingDraft("Sucre", 0.0005, "kg"),
            ),
            listName = "  Courses  ",
            lang = "fr",
        )
        assertEquals(
            """{"version":1,"source":"Mijote","items":[{"name":"Farine","quantity":450,"unit":"g","category":"Pantry","note":"","recipeTitle":"Crêpes, Quiche"},{"name":"Lait \"entier\"","quantity":0.3333333333333333,"unit":"c. à soupe","category":"Laiterie","note":"a\\b\n\t\u0001é","recipeTitle":"Crêpes"},{"name":"Poulet","quantity":600,"unit":"g","category":"Viande","note":"","recipeTitle":"Curry"},{"name":"Truc","quantity":null,"unit":"","category":"Autres","note":"","recipeTitle":""},{"name":"Sucre","quantity":0.0005,"unit":"kg","category":"Pantry","note":"","recipeTitle":""}],"listName":"Courses"}""",
            p.toJson(),
        )
        assertEquals("mago://import?data=eyJ2ZXJzaW9uIjoxLCJzb3VyY2UiOiJNaWpvdGUiLCJpdGVtcyI6W3sibmFtZSI6IkZhcmluZSIsInF1YW50aXR5Ijo0NTAsInVuaXQiOiJnIiwiY2F0ZWdvcnkiOiJQYW50cnkiLCJub3RlIjoiIiwicmVjaXBlVGl0bGUiOiJDcsOqcGVzLCBRdWljaGUifSx7Im5hbWUiOiJMYWl0IFwiZW50aWVyXCIiLCJxdWFudGl0eSI6MC4zMzMzMzMzMzMzMzMzMzMzLCJ1bml0IjoiYy4gw6Agc291cGUiLCJjYXRlZ29yeSI6IkxhaXRlcmllIiwibm90ZSI6ImFcXGJcblx0XHUwMDAxw6kiLCJyZWNpcGVUaXRsZSI6IkNyw6pwZXMifSx7Im5hbWUiOiJQb3VsZXQiLCJxdWFudGl0eSI6NjAwLCJ1bml0IjoiZyIsImNhdGVnb3J5IjoiVmlhbmRlIiwibm90ZSI6IiIsInJlY2lwZVRpdGxlIjoiQ3VycnkifSx7Im5hbWUiOiJUcnVjIiwicXVhbnRpdHkiOm51bGwsInVuaXQiOiIiLCJjYXRlZ29yeSI6IkF1dHJlcyIsIm5vdGUiOiIiLCJyZWNpcGVUaXRsZSI6IiJ9LHsibmFtZSI6IlN1Y3JlIiwicXVhbnRpdHkiOjAuMDAwNSwidW5pdCI6ImtnIiwiY2F0ZWdvcnkiOiJQYW50cnkiLCJub3RlIjoiIiwicmVjaXBlVGl0bGUiOiIifV0sImxpc3ROYW1lIjoiQ291cnNlcyJ9", buildMagoUrl(p))
    }
}
