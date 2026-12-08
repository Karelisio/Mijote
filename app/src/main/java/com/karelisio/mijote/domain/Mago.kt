package com.karelisio.mijote.domain

import kotlinx.serialization.json.JsonPrimitive
import kotlin.io.encoding.Base64

/* Sending items to Mago, as v1 (tag v1.2.0) `src/config/magoCategories.ts` and `src/features/mago/payload.ts`. */

/**
 * Mijote aisle → Mago item category. Mago's default set is "Produits frais", "Laiterie",
 * "Viande", "Pantry" and "Autres"; Mago falls back to its default category for unknown names.
 */
val MAGO_CATEGORY_BY_AISLE: Map<String, String> = mapOf(
    "produce" to "Produits frais",
    "bakery" to "Produits frais",
    "meat" to "Viande",
    "fish" to "Viande",
    "dairy" to "Laiterie",
    "frozen" to "Autres",
    "pantry" to "Pantry",
    "spices" to "Pantry",
    "drinks" to "Autres",
    "household" to "Autres",
    "other" to "Autres",
)

const val MAGO_DEFAULT_CATEGORY = "Autres"

/** Deep link handled by Mago's intent-filter (scheme "mago", host "import"). */
const val MAGO_IMPORT_URL = "mago://import"
const val MAGO_PACKAGE = "com.karelisio.mago"

data class MagoItem(
    val name: String,
    val quantity: Double?,
    val unit: String,
    val category: String,
    val note: String,
    val recipeTitle: String,
)

/** `version` is always 1 and `source` "Mijote"; `listName` is omitted when null. */
data class MagoPayload(val items: List<MagoItem>, val listName: String? = null) {
    val version = 1
    val source = "Mijote"

    /** Exactly v1's `JSON.stringify(payload)`: same key order (listName last, as v1 adds it after items) and numbers. */
    fun toJson(): String {
        fun str(s: String) = JsonPrimitive(s).toString()
        val items = items.joinToString(",") { i ->
            "{\"name\":${str(i.name)},\"quantity\":${i.quantity?.toJsString() ?: "null"},\"unit\":${str(i.unit)}," +
                "\"category\":${str(i.category)},\"note\":${str(i.note)},\"recipeTitle\":${str(i.recipeTitle)}}"
        }
        val list = listName?.let { ",\"listName\":${str(it)}" }.orEmpty()
        return "{\"version\":$version,\"source\":${str(source)},\"items\":[$items]$list}"
    }
}

private val BASE64_URL = Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT_OPTIONAL)

/** UTF-8 text → base64url without padding. */
fun encodeBase64Url(text: String): String = BASE64_URL.encode(text.encodeToByteArray())

fun decodeBase64Url(data: String): String = BASE64_URL.decode(data).decodeToString()

/** Merges duplicates and maps Mijote data to Mago's import format. */
fun buildMagoPayload(drafts: List<ShoppingDraft>, listName: String?, lang: String): MagoPayload {
    val items = mergeDrafts(drafts).map { i ->
        MagoItem(
            name = i.name,
            quantity = i.quantity,
            unit = if (getUnit(i.unit) != null) formatUnit(i.unit, i.quantity, lang) else i.unit,
            category = MAGO_CATEGORY_BY_AISLE[i.aisle] ?: MAGO_DEFAULT_CATEGORY,
            note = i.note,
            recipeTitle = i.recipeTitles.joinToString(", "),
        )
    }
    return MagoPayload(items, listName?.jsTrim()?.ifEmpty { null })
}

fun buildMagoUrl(payload: MagoPayload): String = "$MAGO_IMPORT_URL?data=${encodeBase64Url(payload.toJson())}"

/** Text share used when Mago is not installed (v1 `draftsToText`); `footer` is the "Shared from Mijote" label. */
fun draftsToText(drafts: List<ShoppingDraft>, title: String, lang: String, footer: String): String {
    val lines = buildMagoPayload(drafts, null, lang).items.map { i ->
        val qty = listOf(formatAmount(i.quantity, null, "", lang), i.unit).filter { it.isNotEmpty() }.joinToString(" ")
        "☐ ${if (qty.isNotEmpty()) "$qty " else ""}${i.name}${if (i.note.isNotEmpty()) " (${i.note})" else ""}"
    }
    return (listOf("🛒 $title", "") + lines + listOf("", "— $footer")).joinToString("\n")
}
