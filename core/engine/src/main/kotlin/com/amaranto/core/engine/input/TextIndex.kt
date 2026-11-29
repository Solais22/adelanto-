package com.amaranto.core.engine.input

import com.amaranto.core.model.Document
import com.amaranto.core.model.block.Block
import com.amaranto.core.model.block.Paragraph
import com.amaranto.core.model.block.Table
import com.amaranto.core.model.position.CellAddress
import com.amaranto.core.model.position.DocPosition
import com.amaranto.core.model.text.codePointLength

/**
 * El documento visto como una sola cadena, que es como lo entiende un teclado de Android:
 * offsets en unidades UTF-16 y un salto de línea entre párrafos. Una imagen o un salto de
 * página ocupan un carácter de relleno.
 */
class TextIndex(val document: Document) {

    private class Segment(val position: DocPosition, val text: String, val isText: Boolean, val start: Int) {
        val end: Int get() = start + text.length
    }

    private val segments = ArrayList<Segment>()
    private val byPosition = HashMap<DocPosition, Segment>()

    /** Longitud total en unidades UTF-16. */
    val length: Int

    init {
        var start = 0
        fun add(position: DocPosition, block: Block) {
            val segment = if (block is Paragraph) {
                Segment(position, block.text, true, start)
            } else {
                Segment(position, Placeholder, false, start)
            }
            segments.add(segment)
            byPosition[position] = segment
            start = segment.end + 1
        }
        var index = 0
        for (section in document.sections) {
            for (block in section.blocks) {
                if (block is Table) {
                    block.rows.forEachIndexed { r, row ->
                        row.cells.forEachIndexed { c, cell ->
                            cell.blocks.forEachIndexed { b, inner ->
                                add(DocPosition(index, 0, CellAddress(r, c, b)), inner)
                            }
                        }
                    }
                } else {
                    add(DocPosition(index, 0), block)
                }
                index++
            }
        }
        length = maxOf(0, start - 1)
    }

    fun offsetOf(position: DocPosition): Int {
        val segment = byPosition[position.copy(offset = 0)] ?: return outsideCells(position)
        return segment.offsetOf(position.offset)
    }

    /** Offset UTF-16 del punto de código [offset] de este tramo. */
    private fun Segment.offsetOf(offset: Int): Int = start + if (isText) {
        text.offsetByCodePoints(0, offset.coerceIn(0, text.codePointLength))
    } else {
        offset.coerceIn(0, 1)
    }

    /** Antes o después de una tabla, o una posición que ya no existe. */
    private fun outsideCells(position: DocPosition): Int {
        val inBlock = segments.filter { it.position.blockIndex == position.blockIndex }
        if (position.cell == null && inBlock.isNotEmpty()) {
            return if (position.offset == 0) inBlock.first().start else inBlock.last().end
        }
        val valid = document.clamp(position)
        val segment = byPosition[valid.copy(offset = 0)] ?: return 0
        return segment.offsetOf(valid.offset)
    }

    fun positionOf(offset: Int): DocPosition {
        val target = offset.coerceIn(0, length)
        val segment = segments[segmentAt(target)]
        val local = (target - segment.start).coerceIn(0, segment.text.length)
        val inner = if (segment.isText) segment.text.codePointCount(0, local) else local
        return segment.position.copy(offset = inner)
    }

    private fun segmentAt(offset: Int): Int {
        var low = 0
        var high = segments.lastIndex
        while (low < high) {
            val middle = (low + high + 1) / 2
            if (segments[middle].start <= offset) low = middle else high = middle - 1
        }
        return low
    }

    /** Texto entre dos offsets, con los saltos entre párrafos. */
    fun text(from: Int, to: Int): String {
        val first = from.coerceIn(0, length)
        val last = to.coerceIn(first, length)
        val result = StringBuilder(last - first)
        var index = segmentAt(first)
        while (index < segments.size && segments[index].start < last) {
            val segment = segments[index]
            val begin = maxOf(first, segment.start)
            val end = minOf(last, segment.end)
            if (begin < end) result.append(segment.text, begin - segment.start, end - segment.start)
            if (segment.end in first until last) result.append('\n')
            index++
        }
        return result.toString()
    }

    companion object {
        /** Carácter de sustitución de objetos, el que usa Android para lo que no es texto. */
        const val Placeholder = "￼"
    }
}
