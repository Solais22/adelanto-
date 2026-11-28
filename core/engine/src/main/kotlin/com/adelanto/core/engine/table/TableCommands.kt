package com.adelanto.core.engine.table

import com.adelanto.core.engine.EditorState
import com.adelanto.core.engine.command.Command
import com.adelanto.core.engine.command.CommandArgs
import com.adelanto.core.engine.command.CommandResult
import com.adelanto.core.engine.command.command
import com.adelanto.core.engine.command.expect
import com.adelanto.core.engine.command.toggleOf
import com.adelanto.core.model.Document
import com.adelanto.core.model.block.Paragraph
import com.adelanto.core.model.block.Table
import com.adelanto.core.model.block.VerticalMerge
import com.adelanto.core.model.edit.CellRegion
import com.adelanto.core.model.edit.cellsIn
import com.adelanto.core.model.edit.deleteColumn
import com.adelanto.core.model.edit.deleteRow
import com.adelanto.core.model.edit.insertColumnRight
import com.adelanto.core.model.edit.insertRowBelow
import com.adelanto.core.model.edit.mapCells
import com.adelanto.core.model.edit.merge
import com.adelanto.core.model.edit.placeBlock
import com.adelanto.core.model.edit.regionOf
import com.adelanto.core.model.edit.splitCell
import com.adelanto.core.model.position.CellAddress
import com.adelanto.core.model.position.DocPosition
import com.adelanto.core.model.position.Selection

private class TableContext(val table: Table, val blockIndex: Int, val anchor: CellAddress, val region: CellRegion)

/** Tabla y celdas seleccionadas, si la selección está dentro de una sola tabla. */
private fun EditorState.tableContext(): TableContext? {
    val anchor = selection.anchor
    val focus = selection.focus
    val from = anchor.cell ?: return null
    val to = focus.cell ?: return null
    if (anchor.blockIndex != focus.blockIndex) return null
    val table = document.block(anchor.blockIndex) as? Table ?: return null
    return TableContext(table, anchor.blockIndex, from, table.regionOf(from, to))
}

private fun tableCommand(
    id: String,
    title: String,
    enabled: (TableContext) -> Boolean = { true },
    execute: (EditorState, TableContext, CommandArgs) -> CommandResult,
): Command = command(id, title, enabled = { state -> state.tableContext()?.let(enabled) == true }) { state, args ->
    state.tableContext()?.let { execute(state, it, args) }
}

/** Coloca el cursor en la celda que cubre (fila, columna), ajustando a los límites. */
private fun EditorState.inCell(document: Document, index: Int, row: Int, column: Int): CommandResult {
    val table = document.block(index) as Table
    val r = row.coerceIn(0, table.rows.lastIndex)
    val c = table.rows[r].cellIndexAt(column.coerceIn(0, table.columnCount - 1))
    val position = DocPosition(index, 0, CellAddress(r, c, 0))
    return CommandResult(copy(document = document, selection = Selection(position), typingFormat = null))
}

private fun EditorState.withTable(context: TableContext, table: Table, row: Int, column: Int) =
    inCell(document.replaceBlock(context.blockIndex, table), context.blockIndex, row, column)

private fun EditorState.removeTable(context: TableContext): CommandResult {
    val updated = document.replaceBlock(context.blockIndex, Paragraph())
    val position = DocPosition(context.blockIndex, 0)
    return CommandResult(copy(document = updated, selection = Selection(position), typingFormat = null))
}

private fun insertTable(state: EditorState, args: CommandArgs): CommandResult? {
    val size = args.expect<CommandArgs.TableSize>()
    val base = state.deleteSelection()
    val position = base.selection.start
    if (position.cell != null) return null
    val section = base.document.sections[base.document.sectionIndexOf(position.blockIndex)]
    val table = Table.create(size.rows, size.columns, section.pageSetup.contentWidth)
    val placed = base.document.placeBlock(position, table)
    return base.inCell(placed.document, placed.position.blockIndex - 1, 0, 0)
}

internal fun tableCommands(): List<Command> = listOf(
    command(
        "insert.table",
        "Insertar tabla",
        enabled = { it.selection.start.cell == null && it.selection.end.cell == null },
        execute = ::insertTable,
    ),
    tableCommand("table.insertRowBelow", "Insertar fila debajo") { state, context, _ ->
        val row = context.region.bottom
        state.withTable(context, context.table.insertRowBelow(row), row + 1, context.region.left)
    },
    tableCommand("table.insertColumnRight", "Insertar columna a la derecha") { state, context, _ ->
        val column = context.region.right
        state.withTable(context, context.table.insertColumnRight(column), context.region.top, column + 1)
    },
    tableCommand("table.deleteRow", "Eliminar filas") { state, context, _ ->
        var table: Table? = context.table
        for (row in context.region.bottom downTo context.region.top) table = table?.deleteRow(row)
        table?.let { state.withTable(context, it, context.region.top, context.region.left) }
            ?: state.removeTable(context)
    },
    tableCommand("table.deleteColumn", "Eliminar columnas") { state, context, _ ->
        var table: Table? = context.table
        for (column in context.region.right downTo context.region.left) table = table?.deleteColumn(column)
        table?.let { state.withTable(context, it, context.region.top, context.region.left) }
            ?: state.removeTable(context)
    },
    tableCommand("table.delete", "Eliminar tabla") { state, context, _ -> state.removeTable(context) },
    tableCommand(
        "table.mergeCells",
        "Combinar celdas",
        enabled = { context ->
            context.table.cellsIn(context.region)
                .count { (r, c) -> context.table.cell(r, c).verticalMerge != VerticalMerge.CONTINUE } > 1
        },
    ) { state, context, _ ->
        val region = context.region
        state.withTable(context, context.table.merge(region), region.top, region.left)
    },
    tableCommand("table.splitCell", "Dividir celda") { state, context, _ ->
        val cell = context.anchor
        val column = context.table.rows[cell.row].gridStart(cell.cell)
        state.withTable(context, context.table.splitCell(cell.row, cell.cell), cell.row, column)
    },
    tableCommand("table.shading", "Sombreado de celda") { state, context, args ->
        val color = args.expect<CommandArgs.Color>().argb
        val table = context.table.mapCells(context.region) { it.copy(shading = color) }
        CommandResult(state.copy(document = state.document.replaceBlock(context.blockIndex, table)))
    },
    tableCommand("table.borders", "Bordes de celda") { state, context, args ->
        val borders = args.expect<CommandArgs.Borders>().borders
        val table = context.table.mapCells(context.region) { it.copy(borders = borders) }
        CommandResult(state.copy(document = state.document.replaceBlock(context.blockIndex, table)))
    },
    command(
        "table.headerRow",
        "Repetir como fila de encabezado",
        enabled = { it.tableContext() != null },
        toggle = { state ->
            val context = state.tableContext()!!
            context.table.rows.subList(context.region.top, context.region.bottom + 1).toggleOf { it.isHeader }
        },
    ) { state, _ ->
        state.tableContext()?.let { context ->
            val range = context.region.top..context.region.bottom
            val header = !range.all { context.table.rows[it].isHeader }
            val rows = context.table.rows.mapIndexed { r, row ->
                if (r in range) row.copy(isHeader = header) else row
            }
            val table = context.table.copy(rows = rows)
            CommandResult(state.copy(document = state.document.replaceBlock(context.blockIndex, table)))
        }
    },
)
