package com.karelisio.mijote.res

import org.junit.Assert.assertEquals
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/** Every translatable French string (and plural) has its English version, and nothing more. */
class TranslationsTest {
    private fun keys(path: String): Set<String> {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File(path))
        return listOf("string", "plurals", "string-array").flatMap { tag ->
            val nodes = doc.getElementsByTagName(tag)
            (0 until nodes.length).map { nodes.item(it) as Element }
                .filter { it.getAttribute("translatable") != "false" }
                .map { "$tag/${it.getAttribute("name")}" }
        }.toSet()
    }

    @Test
    fun englishMatchesFrench() {
        val fr = keys("src/main/res/values/strings.xml")
        val en = keys("src/main/res/values-en/strings.xml")
        assertEquals("missing in English", emptySet<String>(), fr - en)
        assertEquals("only in English", emptySet<String>(), en - fr)
    }
}
