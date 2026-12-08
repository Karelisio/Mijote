package com.karelisio.mijote.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class MarkdownTest {
    @Test
    fun `splits bullets bold code and links`() {
        assertEquals(
            listOf(
                MdLine(true, listOf(MdSpan("Planning "), MdSpan("hebdo", bold = true), MdSpan(" et "), MdSpan("Mago", code = true))),
                MdLine(true, listOf(MdSpan("Voir "), MdSpan("le guide"), MdSpan("."))),
                MdLine(false, listOf(MdSpan("Plain text"))),
            ),
            markdownLines("- Planning **hebdo** et `Mago`\n\n* Voir [le guide](https://example.com).\r\nPlain text  "),
        )
    }

    @Test
    fun `headings are bold lines and underscores bold too`() {
        assertEquals(
            listOf(
                MdLine(false, listOf(MdSpan("Nouveautés", bold = true))),
                MdLine(true, listOf(MdSpan("très", bold = true), MdSpan(" rapide"))),
                MdLine(false, listOf(MdSpan("Lien ", bold = true), MdSpan("doc", bold = true))),
            ),
            markdownLines("## Nouveautés\n+ __très__ rapide\n# Lien [doc](x)"),
        )
    }

    @Test
    fun `blank notes give no line and unmatched markers stay text`() {
        assertEquals(emptyList<MdLine>(), markdownLines(" \n\n"))
        assertEquals(listOf(MdLine(false, listOf(MdSpan("2 * 3 = **6")))), markdownLines("2 * 3 = **6"))
    }
}
