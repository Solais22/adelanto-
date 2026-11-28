package com.adelanto.core.model.edit

import com.adelanto.core.model.Document
import com.adelanto.core.model.block.Block
import com.adelanto.core.model.block.Paragraph
import com.adelanto.core.model.block.Table
import com.adelanto.core.model.position.CellAddress
import com.adelanto.core.model.position.DocPosition
import com.adelanto.core.model.position.DocRange

/** Parte de un párrafo cubierta por una selección. [position] apunta al párrafo con offset 0. */
data class ParagraphSpan(val position: DocPosition, val paragraph: Paragraph, val start: Int, val end: Int) {
    val coversWhole: Boolean get() = start == 0 && end == paragraph.length
}

/** Una selección entre celdas distintas de la misma tabla. */
fun DocRange.isCellRange(): Boolean =
    start.cell != null && end.cell != null && start.blockIndex == end.blockIndex && !start.inSameContainer(end)

/**
 * Convierte un rango que cruza el borde de una tabla en un rango del cuerpo que incluye la
 * tabla completa. Los rangos de un mismo contenedor o entre celdas no cambian.
 */
fun DocRange.normalized(): DocRange {
    if (start.inSameContainer(end) || isCellRange()) return this
    val from = if (start.cell != null) DocPosition(start.blockIndex, 0) else start
    val to = if (end.cell != null) DocPosition(end.blockIndex, 1) else end
    return DocRange(from, to)
}

/** Todos los párrafos de una tabla, o solo los de las celdas indicadas. */
private fun tableSpans(table: Table, blockIndex: Int, cells: List<Pair<Int, Int>>? = null): List<ParagraphSpan> {
    val targets = cells ?: table.rows.indices.flatMap { r -> table.rows[r].cells.indices.map { r to it } }
    return targets.flatMap { (r, c) ->
        table.cell(r, c).blocks.mapIndexedNotNull { b, block ->
            (block as? Paragraph)?.let {
                ParagraphSpan(DocPosition(blockIndex, 0, CellAddress(r, c, b)), it, 0, it.length)
            }
        }
    }
}

/** Párrafos cubiertos por [range], en orden. */
fun Document.paragraphSpans(range: DocRange): List<ParagraphSpan> {
    val r = range.normalized()
    if (r.isCellRange()) {
        val table = block(r.start.blockIndex) as Table
        val region = table.regionOf(r.start.cell!!, r.end.cell!!)
        return tableSpans(table, r.start.blockIndex, table.cellsIn(region))
    }
    val first = r.start.localIndex
    val last = r.end.localIndex
    val result = ArrayList<ParagraphSpan>()
    for (i in first..last) {
        when (val block: Block = containerBlock(r.start, i)) {
            is Paragraph -> {
                val from = if (i == first) r.start.offset else 0
                val to = if (i == last) r.end.offset else block.length
                result.add(ParagraphSpan(r.start.at(i, 0), block, from, to))
            }
            is Table -> {
                val skipped = (i == first && r.start.offset == 1) || (i == last && r.end.offset == 0)
                if (!skipped) result.addAll(tableSpans(block, i))
            }
            else -> Unit
        }
    }
    return result
}

/** Sustituye el párrafo situado en [position]. */
fun Document.replaceParagraph(position: DocPosition, paragraph: Paragraph): Document =
    replaceInContainer(position, position.localIndex, position.localIndex + 1, listOf(paragraph))

/** Aplica [transform] a cada párrafo cubierto por [range]. */
fun Document.updateSpans(range: DocRange, transform: (ParagraphSpan) -> Paragraph): Document {
    var result = this
    for (span in paragraphSpans(range)) {
        val updated = transform(span)
        if (updated != span.paragraph) result = result.replaceParagraph(span.position, updated)
    }
    return result
}
