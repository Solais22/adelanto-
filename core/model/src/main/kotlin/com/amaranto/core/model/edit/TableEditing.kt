package com.amaranto.core.model.edit

import com.amaranto.core.model.block.Paragraph
import com.amaranto.core.model.block.Table
import com.amaranto.core.model.block.TableCell
import com.amaranto.core.model.block.TableRow
import com.amaranto.core.model.block.VerticalMerge
import com.amaranto.core.model.position.CellAddress

/** Rectángulo de la cuadrícula, con límites incluidos. */
data class CellRegion(val top: Int, val bottom: Int, val left: Int, val right: Int)

/** Rectángulo que contiene ambas celdas, ampliado para no partir ninguna combinación. */
fun Table.regionOf(a: CellAddress, b: CellAddress): CellRegion {
    val aLeft = rows[a.row].gridStart(a.cell)
    val bLeft = rows[b.row].gridStart(b.cell)
    var top = minOf(a.row, b.row)
    var bottom = maxOf(a.row, b.row)
    var left = minOf(aLeft, bLeft)
    var right = maxOf(aLeft + cell(a.row, a.cell).gridSpan, bLeft + cell(b.row, b.cell).gridSpan) - 1
    while (true) {
        val before = CellRegion(top, bottom, left, right)
        for (r in before.top..before.bottom) {
            rows[r].cells.forEachIndexed { c, cell ->
                val start = rows[r].gridStart(c)
                val end = start + cell.gridSpan - 1
                if (start <= right && end >= left) {
                    left = minOf(left, start)
                    right = maxOf(right, end)
                    if (r == top && cell.verticalMerge == VerticalMerge.CONTINUE) top = minOf(top, r - 1)
                }
            }
        }
        if (bottom < rows.lastIndex && continuesInto(bottom + 1, left, right)) bottom++
        if (CellRegion(top, bottom, left, right) == before) return before
    }
}

private fun Table.continuesInto(row: Int, left: Int, right: Int): Boolean =
    rows[row].cells.indices.any { c ->
        val start = rows[row].gridStart(c)
        val cell = cell(row, c)
        cell.verticalMerge == VerticalMerge.CONTINUE && start <= right && start + cell.gridSpan - 1 >= left
    }

/** Celdas (fila, índice) contenidas en [region]. */
fun Table.cellsIn(region: CellRegion): List<Pair<Int, Int>> =
    (region.top..region.bottom).flatMap { r ->
        rows[r].cells.indices
            .filter { rows[r].gridStart(it) in region.left..region.right }
            .map { r to it }
    }

fun Table.mapCells(region: CellRegion, transform: (TableCell) -> TableCell): Table {
    val targets = cellsIn(region).toSet()
    return copy(rows = rows.mapIndexed { r, row ->
        row.copy(cells = row.cells.mapIndexed { c, cell -> if ((r to c) in targets) transform(cell) else cell })
    })
}

private fun isBlank(cell: TableCell) =
    cell.blocks.all { it is Paragraph && it.length == 0 }

/** Combina las celdas de [region] en una sola, juntando su contenido. */
fun Table.merge(region: CellRegion): Table {
    val sources = cellsIn(region).map { (r, c) -> cell(r, c) }
    val content = sources.filter { it.verticalMerge != VerticalMerge.CONTINUE && !isBlank(it) }
        .flatMap { it.blocks }
        .ifEmpty { listOf(Paragraph()) }
    val first = sources.first()
    val span = region.right - region.left + 1
    val tall = region.bottom > region.top
    val newRows = rows.mapIndexed { r, row ->
        if (r !in region.top..region.bottom) return@mapIndexed row
        val before = row.cells.filterIndexed { c, _ -> row.gridStart(c) < region.left }
        val after = row.cells.filterIndexed { c, _ -> row.gridStart(c) > region.right }
        val merged = first.copy(
            blocks = if (r == region.top) content else listOf(Paragraph()),
            gridSpan = span,
            verticalMerge = when {
                !tall -> VerticalMerge.NONE
                r == region.top -> VerticalMerge.RESTART
                else -> VerticalMerge.CONTINUE
            },
        )
        row.copy(cells = before + merged + after)
    }
    return rebuilt(columnWidths, newRows)
}

/**
 * Si la celda está combinada, la separa en celdas de una columna. Si no, la divide en dos
 * añadiendo una columna a la cuadrícula.
 */
fun Table.splitCell(row: Int, cellIndex: Int): Table {
    val column = rows[row].gridStart(cellIndex)
    val target = cell(row, cellIndex)
    val span = target.gridSpan
    var top = row
    while (cell(top, rows[top].cellIndexAt(column)).verticalMerge == VerticalMerge.CONTINUE) top--
    val origin = cell(top, rows[top].cellIndexAt(column))
    if (span > 1 || origin.verticalMerge == VerticalMerge.RESTART) {
        var bottom = top
        while (bottom < rows.lastIndex &&
            rows[bottom + 1].cellMatching(column, span)?.verticalMerge == VerticalMerge.CONTINUE
        ) {
            bottom++
        }
        val newRows = rows.mapIndexed { r, current ->
            if (r !in top..bottom) return@mapIndexed current
            val index = current.cellIndexAt(column)
            val parts = List(span) { part ->
                current.cells[index].copy(
                    blocks = if (r == top && part == 0) origin.blocks else listOf(Paragraph()),
                    gridSpan = 1,
                    verticalMerge = VerticalMerge.NONE,
                )
            }
            current.copy(cells = current.cells.subList(0, index) + parts +
                current.cells.subList(index + 1, current.cells.size))
        }
        return rebuilt(columnWidths, newRows)
    }
    val width = columnWidths[column]
    val half = maxOf(1, width / 2)
    val widths = columnWidths.subList(0, column) + half + maxOf(1, width - half) +
        columnWidths.subList(column + 1, columnCount)
    val newRows = rows.mapIndexed { r, current ->
        val index = current.cellIndexAt(column)
        val cell = current.cells[index]
        val replacement = if (r == row) {
            listOf(cell, cell.copy(blocks = listOf(Paragraph()), verticalMerge = VerticalMerge.NONE))
        } else {
            listOf(cell.copy(gridSpan = cell.gridSpan + 1))
        }
        current.copy(cells = current.cells.subList(0, index) + replacement +
            current.cells.subList(index + 1, current.cells.size))
    }
    return rebuilt(widths, newRows)
}

fun Table.insertRowBelow(row: Int): Table {
    val source = rows[row]
    val cells = source.cells.mapIndexed { c, cell ->
        val below = rows.getOrNull(row + 1)?.cellMatching(source.gridStart(c), cell.gridSpan)
        val continues = below?.verticalMerge == VerticalMerge.CONTINUE
        cell.copy(
            blocks = listOf(Paragraph()),
            verticalMerge = if (continues) VerticalMerge.CONTINUE else VerticalMerge.NONE,
        )
    }
    val added = TableRow(cells, minHeight = source.minHeight)
    return rebuilt(columnWidths, rows.subList(0, row + 1) + added + rows.subList(row + 1, rows.size))
}

fun Table.insertRowAbove(row: Int): Table {
    val source = rows[row]
    val cells = source.cells.map { cell ->
        // Si una combinación venía de arriba, la fila nueva queda dentro de ella.
        val continues = cell.verticalMerge == VerticalMerge.CONTINUE
        cell.copy(
            blocks = listOf(Paragraph()),
            verticalMerge = if (continues) VerticalMerge.CONTINUE else VerticalMerge.NONE,
        )
    }
    // Entre filas de encabezado, o encima de la primera, la nueva también lo es.
    val header = source.isHeader && (row == 0 || rows[row - 1].isHeader)
    val added = TableRow(cells, isHeader = header, minHeight = source.minHeight)
    return rebuilt(columnWidths, rows.subList(0, row) + added + rows.subList(row, rows.size))
}

/** Elimina una fila; devuelve null si era la única. */
fun Table.deleteRow(row: Int): Table? {
    if (rows.size == 1) return null
    val removed = rows[row]
    val remaining = rows.toMutableList()
    val below = remaining.getOrNull(row + 1)
    if (below != null) {
        // Si se borra el origen de una combinación, la celda de abajo pasa a serlo.
        remaining[row + 1] = below.copy(cells = below.cells.mapIndexed { c, cell ->
            val above = removed.cellMatching(below.gridStart(c), cell.gridSpan)
            if (cell.verticalMerge == VerticalMerge.CONTINUE && above?.verticalMerge == VerticalMerge.RESTART) {
                cell.copy(blocks = above.blocks, verticalMerge = VerticalMerge.RESTART)
            } else {
                cell
            }
        })
    }
    remaining.removeAt(row)
    return rebuilt(columnWidths, removeSingleRowMerges(remaining))
}

private fun removeSingleRowMerges(rows: List<TableRow>): List<TableRow> = rows.mapIndexed { r, row ->
    row.copy(cells = row.cells.mapIndexed { c, cell ->
        val next = rows.getOrNull(r + 1)?.cellMatching(row.gridStart(c), cell.gridSpan)
        if (cell.verticalMerge == VerticalMerge.RESTART && next?.verticalMerge != VerticalMerge.CONTINUE) {
            cell.copy(verticalMerge = VerticalMerge.NONE)
        } else {
            cell
        }
    })
}

fun Table.insertColumnRight(column: Int): Table {
    val widths = columnWidths.subList(0, column + 1) + columnWidths[column] +
        columnWidths.subList(column + 1, columnCount)
    val newRows = rows.map { row ->
        val index = row.cellIndexAt(column)
        val cell = row.cells[index]
        val covers = row.gridStart(index) + cell.gridSpan - 1 > column
        val replacement = if (covers) {
            listOf(cell.copy(gridSpan = cell.gridSpan + 1))
        } else {
            listOf(cell, cell.copy(blocks = listOf(Paragraph()), gridSpan = 1, verticalMerge = VerticalMerge.NONE))
        }
        row.copy(cells = row.cells.subList(0, index) + replacement + row.cells.subList(index + 1, row.cells.size))
    }
    return rebuilt(widths, newRows)
}

fun Table.insertColumnLeft(column: Int): Table {
    val widths = columnWidths.subList(0, column) + columnWidths[column] +
        columnWidths.subList(column, columnCount)
    val newRows = rows.map { row ->
        val index = row.cellIndexAt(column)
        val cell = row.cells[index]
        // Una celda combinada que cruza el borde se ensancha en vez de partirse.
        val replacement = if (row.gridStart(index) < column) {
            listOf(cell.copy(gridSpan = cell.gridSpan + 1))
        } else {
            listOf(cell.copy(blocks = listOf(Paragraph()), gridSpan = 1, verticalMerge = VerticalMerge.NONE), cell)
        }
        row.copy(cells = row.cells.subList(0, index) + replacement + row.cells.subList(index + 1, row.cells.size))
    }
    return rebuilt(widths, newRows)
}

/** La misma tabla con [width] de ancho total, conservando la proporción entre columnas. */
fun Table.scaledTo(width: Int): Table {
    val total = columnWidths.sumOf { it.toLong() }
    // Se redondean los bordes y no los anchos: así la suma no se desvía.
    var sum = 0L
    var previous = 0
    val widths = columnWidths.map { column ->
        sum += column
        val edge = ((sum * width + total / 2) / total).toInt()
        val result = maxOf(1, edge - previous)
        previous = edge
        result
    }
    return copy(columnWidths = widths)
}

/** Estrecha la tabla solo si pasa de [maxWidth]. */
fun Table.fitWithin(maxWidth: Int): Table =
    if (columnWidths.sum() > maxWidth) scaledTo(maxWidth) else this

/** Reparte a partes iguales el ancho que suman las columnas de [columns]. */
fun Table.distributeColumns(columns: IntRange): Table {
    val total = columns.sumOf { columnWidths[it] }
    val count = columns.last - columns.first + 1
    val widths = columnWidths.mapIndexed { index, width ->
        if (index !in columns) {
            width
        } else {
            val part = index - columns.first
            maxOf(1, total * (part + 1) / count - total * part / count)
        }
    }
    return copy(columnWidths = widths)
}

/** Celda donde empieza lo que se ve en (fila, columna): sube hasta el origen de una combinación. */
fun Table.originOf(row: Int, column: Int): CellAddress {
    var r = row
    var index = rows[r].cellIndexAt(column)
    while (cell(r, index).verticalMerge == VerticalMerge.CONTINUE) {
        r--
        index = rows[r].cellIndexAt(column)
    }
    return CellAddress(r, index, 0)
}

/** Elimina una columna de la cuadrícula; devuelve null si era la única. */
fun Table.deleteColumn(column: Int): Table? {
    if (columnCount == 1) return null
    val widths = columnWidths.filterIndexed { i, _ -> i != column }
    val newRows = rows.map { row ->
        val index = row.cellIndexAt(column)
        val cell = row.cells[index]
        val replacement = if (cell.gridSpan > 1) listOf(cell.copy(gridSpan = cell.gridSpan - 1)) else emptyList()
        row.copy(cells = row.cells.subList(0, index) + replacement + row.cells.subList(index + 1, row.cells.size))
    }
    return rebuilt(widths, newRows)
}
