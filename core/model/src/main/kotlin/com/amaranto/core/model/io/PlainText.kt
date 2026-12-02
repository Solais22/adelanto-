package com.amaranto.core.model.io

import com.amaranto.core.model.Document
import com.amaranto.core.model.block.Block
import com.amaranto.core.model.block.Image
import com.amaranto.core.model.block.PageBreak
import com.amaranto.core.model.block.Paragraph
import com.amaranto.core.model.block.Run
import com.amaranto.core.model.block.Table
import com.amaranto.core.model.list.ListKind
import com.amaranto.core.model.list.Numbering
import com.amaranto.core.model.page.Section
import com.amaranto.core.model.style.CharFormat
import com.amaranto.core.model.style.NumberingRef
import com.amaranto.core.model.style.ParagraphProperties
import com.amaranto.core.model.style.StyleSheet

/**
 * Convierte documentos en texto sin formato o en Markdown y al revés. Solo lleva lo que esos
 * formatos pueden decir: títulos, negrita y cursiva (en Markdown), listas, tablas sencillas y
 * saltos de página.
 */
object PlainText {
    private val HeadingStyles = mapOf(1 to "Heading1", 2 to "Heading2", 3 to "Heading3")
    private val Bullet = Regex("""^(\s*)[-*+•]\s+(.*)$""")
    private val Ordered = Regex("""^(\s*)\d{1,9}[.)]\s+(.*)$""")
    private val Hash = Regex("""^(#{1,6})\s+(.*?)\s*#*\s*$""")
    private val Rule = Regex("""^\s{0,3}([-*_])(\s*\1){2,}\s*$""")

    /** Escribe [document] como texto; con [markdown], con las marcas de Markdown. */
    fun export(document: Document, markdown: Boolean): String {
        val out = StringBuilder()
        val counters = HashMap<Int, Int>()
        for (block in document.blocks) {
            when (block) {
                is Paragraph -> {
                    val line = paragraphLine(document, block, markdown, counters)
                    out.append(line).append('\n')
                    // En Markdown, un párrafo que no es de lista necesita una línea en blanco detrás.
                    if (markdown && block.properties.numbering == null) out.append('\n')
                }
                is Table -> {
                    counters.clear()
                    appendTable(out, block, markdown)
                }
                is PageBreak -> out.append(if (markdown) "---\n\n" else "\n")
                is Image -> Unit
                else -> Unit
            }
        }
        return out.toString().trimEnd('\n') + "\n"
    }

    private fun paragraphLine(document: Document, paragraph: Paragraph, markdown: Boolean, counters: MutableMap<Int, Int>): String {
        val text = if (markdown) inlineMarkdown(paragraph.runs) else paragraph.text
        val numbering = paragraph.properties.numbering
        if (numbering != null) {
            val indent = "  ".repeat(numbering.level)
            val kind = document.numbering.kindOf(numbering.numId)
            if (kind == null || kind == ListKind.BULLET) return "$indent${if (markdown) "-" else "•"} $text"
            val next = (counters[numbering.numId] ?: 0) + 1
            counters[numbering.numId] = next
            return "$indent${if (markdown) "1" else next.toString()}. $text"
        }
        counters.clear()
        if (!markdown) return text
        val level = when (paragraph.styleId) {
            "Title", "Heading1" -> 1
            "Heading2" -> 2
            "Heading3" -> 3
            else -> 0
        }
        return if (level > 0 && text.isNotBlank()) "${"#".repeat(level)} $text" else text
    }

    private fun inlineMarkdown(runs: List<Run>): String = buildString {
        for (run in runs) {
            val text = run.text
            val bare = text.trim()
            if (bare.isEmpty()) {
                append(text)
                continue
            }
            val mark = when {
                run.format.bold == true && run.format.italic == true -> "***"
                run.format.bold == true -> "**"
                run.format.italic == true -> "*"
                else -> ""
            }
            // Las marcas van pegadas al texto, no a los espacios de los bordes.
            append(text.substring(0, text.indexOf(bare))).append(mark).append(bare).append(mark)
            append(text.substring(text.indexOf(bare) + bare.length))
        }
    }

    private fun appendTable(out: StringBuilder, table: Table, markdown: Boolean) {
        val rows = table.rows.map { row ->
            row.cells.map { cell ->
                cell.blocks.filterIsInstance<Paragraph>().joinToString(" ") { it.text }.replace('|', '/').trim()
            }
        }
        if (rows.isEmpty()) return
        if (!markdown) {
            rows.forEach { out.append(it.joinToString("\t")).append('\n') }
            return
        }
        val columns = rows.maxOf { it.size }
        fun line(cells: List<String>) = "| " + (cells + List(columns - cells.size) { "" }).joinToString(" | ") + " |\n"
        out.append(line(rows.first()))
        out.append("|").append(" --- |".repeat(columns)).append('\n')
        rows.drop(1).forEach { out.append(line(it)) }
        out.append('\n')
    }

    /** Lee [text] como documento; con [markdown], entiende títulos, listas, saltos y énfasis. */
    fun import(text: String, markdown: Boolean): Document {
        val lines = text.removePrefix("﻿").replace("\r\n", "\n").replace('\r', '\n').split('\n')
        val blocks = ArrayList<Block>()
        var numbering = Numbering()
        var currentList: Int? = null
        var currentKind: ListKind? = null
        fun paragraph(body: String, style: String = StyleSheet.NORMAL, list: NumberingRef? = null) = Paragraph(
            runs = if (markdown) inlineRuns(body) else if (body.isEmpty()) emptyList() else listOf(Run(body)),
            styleId = style,
            properties = ParagraphProperties(numbering = list),
        )
        for (raw in lines) {
            if (!markdown) {
                blocks.add(paragraph(raw))
                continue
            }
            val line = raw.trimEnd()
            val heading = Hash.matchEntire(line)
            val bullet = Bullet.matchEntire(line)
            val ordered = Ordered.matchEntire(line)
            when {
                line.isBlank() -> currentList = null
                Rule.matches(line) -> {
                    currentList = null
                    blocks.add(PageBreak)
                }
                heading != null -> {
                    currentList = null
                    val level = heading.groupValues[1].length.coerceAtMost(3)
                    blocks.add(paragraph(heading.groupValues[2], HeadingStyles.getValue(level)))
                }
                bullet != null || ordered != null -> {
                    val match = (bullet ?: ordered)!!
                    val kind = if (bullet != null) ListKind.BULLET else ListKind.DECIMAL
                    if (currentList == null || currentKind != kind) {
                        val (updated, id) = numbering.addList(kind)
                        numbering = updated
                        currentList = id
                        currentKind = kind
                    }
                    val level = (match.groupValues[1].replace("\t", "  ").length / 2).coerceIn(0, 8)
                    blocks.add(paragraph(match.groupValues[2], list = NumberingRef(currentList!!, level)))
                }
                else -> {
                    currentList = null
                    blocks.add(paragraph(line.trim()))
                }
            }
        }
        // Un archivo vacío (o solo con líneas en blanco) da un documento con un párrafo.
        if (blocks.isEmpty()) blocks.add(Paragraph())
        if (!markdown) {
            // El texto termina en salto de línea: esa última línea vacía no es un párrafo.
            if (blocks.size > 1 && (blocks.last() as? Paragraph)?.runs?.isEmpty() == true) blocks.removeAt(blocks.lastIndex)
        }
        return Document(sections = listOf(Section(blocks)), numbering = numbering)
    }

    /** Negrita (`**`), cursiva (`*` o `_`) y ambas (`***`); una marca sin pareja queda como texto. */
    private fun inlineRuns(body: String): List<Run> {
        val runs = ArrayList<Run>()
        val buffer = StringBuilder()
        var bold = false
        var italic = false
        fun flush() {
            if (buffer.isEmpty()) return
            runs.add(Run(buffer.toString(), CharFormat(bold = bold.takeIf { it }, italic = italic.takeIf { it })))
            buffer.setLength(0)
        }
        var i = 0
        while (i < body.length) {
            val c = body[i]
            when {
                c == '*' && body.startsWith("**", i) && canToggle(body, i, 2, bold) -> {
                    flush()
                    bold = !bold
                    i += 2
                }
                (c == '*' || c == '_') && canToggle(body, i, 1, italic) -> {
                    flush()
                    italic = !italic
                    i += 1
                }
                else -> {
                    buffer.append(c)
                    i++
                }
            }
        }
        flush()
        // Marcas sin cerrar: se devuelven como texto para no perder lo escrito.
        return if (bold || italic) listOf(Run(body)) else runs
    }

    /** Una marca abre si lo que sigue no es un espacio; cierra si lo que precede no lo es. */
    private fun canToggle(body: String, at: Int, length: Int, open: Boolean): Boolean {
        val before = body.getOrNull(at - 1)
        val after = body.getOrNull(at + length)
        // Un guion bajo dentro de una palabra (nombre_de_variable) no es cursiva.
        if (body[at] == '_' && before?.isLetterOrDigit() == true && after?.isLetterOrDigit() == true) return false
        return if (open) before != null && !before.isWhitespace() else after != null && !after.isWhitespace()
    }
}
