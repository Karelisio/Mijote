package com.karelisio.mijote.domain

// The few Markdown forms of release notes (bullets, bold, code, links), for the update sheet.

data class MdSpan(val text: String, val bold: Boolean = false, val code: Boolean = false)

data class MdLine(val bullet: Boolean, val spans: List<MdSpan>)

private val BULLET = Regex("""^\s*[-*+]\s+""")
private val HEADING = Regex("""^\s*#{1,6}\s+""")
private val INLINE = Regex("""\*\*(.+?)\*\*|__(.+?)__|`([^`]+)`|\[([^\]]+)]\([^)]*\)""")

/** Non-blank lines of [notes]: a heading is a bold line, a link keeps only its text. */
fun markdownLines(notes: String): List<MdLine> = notes.lines().filter { it.isNotBlank() }.map { raw ->
    val bullet = BULLET.containsMatchIn(raw)
    val heading = !bullet && HEADING.containsMatchIn(raw)
    val text = raw.replaceFirst(BULLET, "").replaceFirst(HEADING, "").trim()
    val spans = inlineSpans(text).map { if (heading) it.copy(bold = true) else it }
    MdLine(bullet, spans)
}

private fun inlineSpans(text: String): List<MdSpan> {
    val spans = mutableListOf<MdSpan>()
    var at = 0
    for (m in INLINE.findAll(text)) {
        if (m.range.first > at) spans += MdSpan(text.substring(at, m.range.first))
        val (bold1, bold2, code, link) = m.destructured
        spans += when {
            bold1.isNotEmpty() -> MdSpan(bold1, bold = true)
            bold2.isNotEmpty() -> MdSpan(bold2, bold = true)
            code.isNotEmpty() -> MdSpan(code, code = true)
            else -> MdSpan(link)
        }
        at = m.range.last + 1
    }
    if (at < text.length) spans += MdSpan(text.substring(at))
    return spans
}
