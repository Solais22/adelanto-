package com.amaranto.core.model.edit

import com.amaranto.core.model.Document
import com.amaranto.core.model.block.Block
import com.amaranto.core.model.block.Paragraph
import com.amaranto.core.model.block.Run
import com.amaranto.core.model.block.Table
import com.amaranto.core.model.block.TableCell
import com.amaranto.core.model.block.normalizeRuns
import com.amaranto.core.model.position.CellAddress
import com.amaranto.core.model.position.DocPosition
import com.amaranto.core.model.position.DocRange
import com.amaranto.core.model.review.RunAnnotations
import com.amaranto.core.model.style.CharFormat

/** Documento resultante y posición donde queda el cursor. */
data class EditResult(val document: Document, val position: DocPosition)

/** Borra el contenido de [range]. Entre celdas vacía las celdas sin romper la tabla. */
fun Document.deleteRange(range: DocRange): EditResult {
    val r = range.normalized()
    if (r.isEmpty) return EditResult(this, r.start)
    if (r.isCellRange()) return clearCells(r)

    val start = r.start
    val first = start.localIndex
    val last = r.end.localIndex
    val firstBlock = containerBlock(start, first)
    val lastBlock = containerBlock(start, last)

    if (first == last && firstBlock is Paragraph) {
        return EditResult(replaceParagraph(start, firstBlock.deleteRange(start.offset, r.end.offset)), start)
    }
    if (first == last && !(start.offset == 0 && r.end.offset == 1)) return EditResult(this, start)

    val head: Block? = when {
        firstBlock is Paragraph -> firstBlock.split(start.offset).first
        start.offset == 0 -> null
        else -> firstBlock
    }
    val tail: Block? = when {
        lastBlock is Paragraph -> lastBlock.split(r.end.offset).second
        r.end.offset == 1 -> null
        else -> lastBlock
    }
    val replacement: List<Block> = if (head is Paragraph && tail is Paragraph) {
        listOf(head.merge(tail))
    } else {
        listOfNotNull(head, tail)
    }
    val coversContainer = first == 0 && last == containerSize(start) - 1
    val safe = if (replacement.isEmpty() && coversContainer) listOf(Paragraph()) else replacement
    val updated = replaceInContainer(start, first, last + 1, safe)

    val cursor = when {
        head is Paragraph -> start.at(first, head.length)
        head != null -> start.at(first, 1)
        first < updated.containerSize(start) -> start.at(first, 0)
        else -> start.at(first - 1, updated.containerBlock(start, first - 1).positionLength)
    }
    return EditResult(updated, updated.clamp(cursor))
}

private fun Document.clearCells(range: DocRange): EditResult {
    val index = range.start.blockIndex
    val table = block(index) as Table
    val region = table.regionOf(range.start.cell!!, range.end.cell!!)
    val targets = table.cellsIn(region).toSet()
    val rows = table.rows.mapIndexed { r, row ->
        row.copy(cells = row.cells.mapIndexed { c, cell ->
            if ((r to c) in targets) cell.copy(blocks = listOf(Paragraph())) else cell
        })
    }
    val (row, cell) = table.cellsIn(region).first()
    return EditResult(replaceBlock(index, table.copy(rows = rows)), DocPosition(index, 0, CellAddress(row, cell, 0)))
}

/** Devuelve una posición sobre un párrafo; si apunta a otro bloque, inserta uno vacío al lado. */
fun Document.ensureParagraph(position: DocPosition): EditResult {
    if (paragraphAt(position) != null) return EditResult(this, position)
    val index = position.localIndex + if (position.offset == 0) 0 else 1
    val updated = replaceInContainer(position, index, index, listOf(Paragraph()))
    return EditResult(updated, position.at(index, 0))
}

/** Inserta texto sin saltos de línea. */
fun Document.insertText(position: DocPosition, text: String, format: CharFormat, styleId: String? = null): EditResult {
    require('\n' !in text) { "Usa splitParagraph para los saltos de línea" }
    val (document, at) = ensureParagraph(position)
    val paragraph = document.paragraphAt(at)!!
    val updated = paragraph.insertText(at.offset, text, format, styleId)
    val cursor = at.copy(offset = at.offset + updated.length - paragraph.length)
    return EditResult(document.replaceParagraph(at, updated), cursor)
}

/** Divide el párrafo en [position]; el cursor queda al inicio del segundo. */
fun Document.splitParagraph(position: DocPosition): EditResult {
    val paragraph = paragraphAt(position) ?: return ensureParagraph(position)
    var (head, tail) = paragraph.split(position.offset)
    // Al pulsar Enter al final de un título, el párrafo nuevo toma el estilo siguiente.
    val next = styles[paragraph.styleId]?.nextStyleId
    if (position.offset == paragraph.length && next != null && next != paragraph.styleId) {
        tail = tail.copy(
            styleId = next,
            properties = tail.properties.copy(alignment = null, spaceBefore = null, spaceAfter = null),
            markFormat = CharFormat(),
        )
    }
    val index = position.localIndex
    val updated = replaceInContainer(position, index, index + 1, listOf(head, tail))
    return EditResult(updated, position.at(index + 1, 0))
}

/** Copia el contenido de [range] sin comentarios, revisiones ni texto marcado como eliminado. */
fun Document.extract(range: DocRange): List<Block> {
    val r = range.normalized()
    if (r.isEmpty) return emptyList()
    fun clean(runs: List<Run>) = normalizeRuns(
        runs.filter { it.annotations.deletion == null }.map { it.copy(annotations = RunAnnotations(link = it.annotations.link)) },
    )
    fun cleanParagraph(p: Paragraph, runs: List<Run>) =
        p.copy(runs = clean(runs), markInsertion = null, markDeletion = null)
    fun cleanBlock(block: Block): Block = when (block) {
        is Paragraph -> cleanParagraph(block, block.runs)
        is Table -> block.copy(rows = block.rows.map { row ->
            row.copy(cells = row.cells.map { it.copy(blocks = it.blocks.map(::cleanBlock)) })
        })
        else -> block
    }
    if (r.isCellRange()) return paragraphSpans(r).map { cleanParagraph(it.paragraph, it.paragraph.runs) }

    val first = r.start.localIndex
    val last = r.end.localIndex
    return (first..last).mapNotNull { i ->
        val block = containerBlock(r.start, i)
        val from = if (i == first) r.start.offset else 0
        val to = if (i == last) r.end.offset else block.positionLength
        when {
            block is Paragraph -> cleanParagraph(block, block.runsBetween(from, to))
            from == 0 && to == 1 -> cleanBlock(block)
            else -> null
        }
    }
}

/** Inserta bloques (por ejemplo, del portapapeles) en [position]. */
fun Document.insertFragment(position: DocPosition, fragment: List<Block>): EditResult {
    if (fragment.isEmpty()) return EditResult(this, position)
    val (document, at) = ensureParagraph(position)
    val items = if (at.cell == null) fragment else fragment.flatMap(::fitForCell)
    if (items.isEmpty()) return EditResult(this, position)
    val target = document.paragraphAt(at)!!
    val index = at.localIndex
    val firstItem = items.first()

    if (items.size == 1 && firstItem is Paragraph) {
        val inserted = target.replaceRange(at.offset, at.offset, firstItem.runs)
        val merged = if (target.length == 0) {
            inserted.copy(styleId = firstItem.styleId, properties = firstItem.properties)
        } else {
            inserted
        }
        return EditResult(document.replaceParagraph(at, merged), at.copy(offset = at.offset + firstItem.length))
    }

    val (head, tail) = target.split(at.offset)
    val result = ArrayList<Block>()
    if (firstItem is Paragraph) {
        val base = if (head.length == 0) firstItem else head
        result.add(base.copy(runs = normalizeRuns(head.runs + firstItem.runs), markInsertion = null, markDeletion = null))
    } else {
        if (head.length > 0) result.add(head)
        result.add(firstItem)
    }
    for (i in 1 until items.lastIndex) result.add(items[i])
    val lastItem = items.last()
    var cursorOffset = 0
    if (items.size > 1 && lastItem is Paragraph) {
        val base = if (tail.length == 0) lastItem else tail
        result.add(
            base.copy(
                runs = normalizeRuns(lastItem.runs + tail.runs),
                markInsertion = tail.markInsertion,
                markDeletion = tail.markDeletion,
            ),
        )
        cursorOffset = lastItem.length
    } else {
        if (items.size > 1) result.add(lastItem)
        result.add(tail)
    }
    val updated = document.replaceInContainer(at, index, index + 1, result)
    return EditResult(updated, at.at(index + result.lastIndex, cursorOffset))
}

/** Las celdas no admiten tablas ni saltos de página: la tabla pegada se aplana a párrafos. */
private fun fitForCell(block: Block): List<Block> = when (block) {
    is Table -> block.rows.flatMap { row -> row.cells.flatMap { cell: TableCell -> cell.blocks } }
    is Paragraph -> listOf(block)
    is com.amaranto.core.model.block.Image -> listOf(block)
    else -> emptyList()
}

/**
 * Coloca un bloque (tabla, imagen o salto) en [position], dividiendo el párrafo si hace falta.
 * Siempre queda un párrafo después, donde se sitúa el cursor.
 */
fun Document.placeBlock(position: DocPosition, block: Block): EditResult {
    val current = blockAt(position)
    val index = position.localIndex
    if (current !is Paragraph) {
        val insertAt = index + if (position.offset == 0) 0 else 1
        val updated = replaceInContainer(position, insertAt, insertAt, listOf(block, Paragraph()))
        return EditResult(updated, position.at(insertAt + 1, 0))
    }
    val (head, tail) = current.split(position.offset)
    val result = if (position.offset > 0) listOf(head, block, tail) else listOf(block, tail)
    val updated = replaceInContainer(position, index, index + 1, result)
    return EditResult(updated, position.at(index + result.lastIndex, 0))
}
