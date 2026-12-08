package com.karelisio.mijote.domain

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.jsoup.nodes.DataNode
import org.jsoup.nodes.Element
import org.jsoup.nodes.TextNode
import org.jsoup.parser.Parser
import org.jsoup.select.NodeTraversor
import java.net.URL

/* Shared helpers of the HTML extractors, as v1 (tag v1.2.0) `src/import/html/util.ts`, plus DOM equivalents for Jsoup. */

private val TAG_RE = jsRegex("""<[^>]+>""")
private val SPACES_RE = jsRegex("""\s+""")

/** Decodes HTML entities in a raw string (e.g. a JSON-LD value containing "&#039;"). */
internal fun decodeEntities(s: String): String = Parser.unescapeEntities(s, false)

/** Strips HTML tags and collapses whitespace. */
internal fun stripHtml(s: String): String = s.replace(TAG_RE, " ").replace(SPACES_RE, " ").jsTrim()

/** Collapses whitespace runs (for text already free of tags, e.g. from `textContent`). */
internal fun cleanText(s: String): String = s.replace(SPACES_RE, " ").jsTrim()

/** Resolves a possibly-relative URL against the page URL; the input unchanged on failure. */
internal fun resolveUrl(maybeRelative: String, base: String): String =
    runCatching { URL(URL(base), maybeRelative).toString() }.getOrDefault(maybeRelative)

/** Lower-case host of a URL without "www.", or "" when it is not a URL. */
internal fun hostOf(url: String): String = runCatching { URL(url).host.lowercase().removePrefix("www.") }.getOrDefault("")

/** A JSON value that is a JS string. */
internal val JsonElement?.string: String? get() = (this as? JsonPrimitive)?.takeIf { it.isString }?.content

/** JS `a ?? b` on a JSON object's member: null and missing both fall through. */
internal operator fun JsonObject.invoke(key: String): JsonElement? = this[key]?.takeUnless { it is JsonNull }

/** First string found in a value that may be a string, an array (mixed), or something else. */
internal fun firstString(v: JsonElement?): String? = v.string ?: (v as? JsonArray)?.firstNotNullOfOrNull { it.string }

/** All strings found directly in a value that may be a single string or an array of strings. */
internal fun allStrings(v: JsonElement?): List<String> = v.string?.let { listOf(it) } ?: (v as? JsonArray)?.mapNotNull { it.string }.orEmpty()

/** Dedupes, lower-cases and trims tag candidates, capped at `max`. */
internal fun normalizeTags(raw: List<String>, max: Int = 10): List<String> {
    val out = LinkedHashSet<String>()
    for (r in raw) {
        val t = cleanText(r).lowercase()
        if (t.isNotEmpty()) out += t
        if (out.size >= max) break
    }
    return out.toList()
}

/** DOM `textContent`: every text and script/style data descendant, as written (Jsoup's `text()` normalises). */
internal fun Element.textContent(): String = buildString {
    NodeTraversor.traverse({ node, _ ->
        when (node) {
            is TextNode -> append(node.wholeText)
            is DataNode -> append(node.wholeData)
        }
    }, this@textContent)
}

/** DOM `querySelectorAll` matching a predicate: descendants only, in document order. */
internal fun Element.descendants(predicate: (Element) -> Boolean = { true }): List<Element> =
    getAllElements().drop(1).filter(predicate)

/** DOM `contains` (inclusive). */
internal fun Element.containsNode(other: Element): Boolean {
    var cur: Element? = other
    while (cur != null) {
        if (cur === this) return true
        cur = cur.parent()
    }
    return false
}

/** DOM `closest` (inclusive). */
internal fun Element.closestMatching(predicate: (Element) -> Boolean): Element? {
    var cur: Element? = this
    while (cur != null) {
        if (predicate(cur)) return cur
        cur = cur.parent()
    }
    return null
}

/** CSS `[attr~="word"]`: the attribute's white-space separated words include `word` (Jsoup's `~=` is a regex). */
internal fun Element.hasWord(attr: String, word: String): Boolean = word in attr(attr).split(SPACES_RE)

/** `meta[property="…"]` content of the page, exact match as in the DOM. */
internal fun Element.metaProperty(property: String): String =
    descendants { it.normalName() == "meta" && it.attr("property") == property }.firstOrNull()?.attr("content").orEmpty()
