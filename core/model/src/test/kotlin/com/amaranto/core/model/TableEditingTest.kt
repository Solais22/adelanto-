package com.amaranto.core.model

import com.amaranto.core.model.block.PageBreak
import com.amaranto.core.model.block.Paragraph
import com.amaranto.core.model.block.Table
import com.amaranto.core.model.block.TableCell
import com.amaranto.core.model.block.TableRow
import com.amaranto.core.model.block.VerticalMerge
import com.amaranto.core.model.edit.CellRegion
import com.amaranto.core.model.edit.deleteColumn
import com.amaranto.core.model.edit.deleteRow
import com.amaranto.core.model.edit.insertColumnRight
import com.amaranto.core.model.edit.insertRowBelow
import com.amaranto.core.model.edit.merge
import com.amaranto.core.model.edit.regionOf
import com.amaranto.core.model.edit.splitCell
import com.amaranto.core.model.position.CellAddress
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TableEditingTest {
    /** Tabla 3×3 con el texto "fila,columna" en cada celda. */
    private fun grid() = Table(
        List(3) { 100 },
        List(3) { r -> TableRow(List(3) { c -> TableCell(listOf(paragraph("$r$c"))) }) },
    )

    private fun Table.shape() = rows.map { row -> row.cells.map { "${it.gridSpan}${it.verticalMerge.name.first()}" } }

    private fun TableCell.text() = blocks.joinToString("|") { (it as Paragraph).text }

    @Test
    fun `invariantes del constructor`() {
        assertFailsWith<IllegalArgumentException> { Table(listOf(1, 1), listOf(TableRow(listOf(TableCell())))) }
        assertFailsWith<IllegalArgumentException> {
            Table(listOf(1), listOf(TableRow(listOf(TableCell(verticalMerge = VerticalMerge.CONTINUE)))))
        }
        assertFailsWith<IllegalArgumentException> { TableCell(listOf(PageBreak)) }
        assertFailsWith<IllegalArgumentException> { TableCell(emptyList()) }
        assertFailsWith<IllegalArgumentException> { TableCell(gridSpan = 0) }
        assertFailsWith<IllegalArgumentException> { Table.create(0, 2, 100) }
    }

    @Test
    fun `combinar un rectangulo junta el contenido`() {
        val merged = grid().merge(CellRegion(0, 1, 0, 1))
        assertEquals(listOf("2R", "1N"), merged.shape()[0])
        assertEquals(listOf("2C", "1N"), merged.shape()[1])
        assertEquals("00|01|10|11", merged.cell(0, 0).text())
    }

    @Test
    fun `la region se amplia para no partir combinaciones`() {
        val merged = grid().merge(CellRegion(0, 1, 0, 1))
        val region = merged.regionOf(CellAddress(2, 0), CellAddress(1, 1))
        assertEquals(CellRegion(0, 2, 0, 2), region)
        assertEquals(CellRegion(0, 1, 0, 1), merged.regionOf(CellAddress(0, 0), CellAddress(0, 0)))
    }

    @Test
    fun `dividir una celda combinada restaura la cuadricula`() {
        val merged = grid().merge(CellRegion(0, 1, 0, 1))
        val split = merged.splitCell(1, 0)
        assertEquals(List(3) { List(3) { "1N" } }, split.shape())
        assertEquals("00|01|10|11", split.cell(0, 0).text())
    }

    @Test
    fun `dividir una celda simple anade una columna`() {
        val split = grid().splitCell(1, 1)
        assertEquals(4, split.columnCount)
        assertEquals(listOf("1N", "2N", "1N"), split.shape()[0])
        assertEquals(listOf("1N", "1N", "1N", "1N"), split.shape()[1])
        assertEquals(300, split.columnWidths.sum())
    }

    @Test
    fun `insertar fila dentro de una combinacion la prolonga`() {
        val merged = grid().merge(CellRegion(0, 1, 0, 0))
        val inside = merged.insertRowBelow(0)
        assertEquals(VerticalMerge.CONTINUE, inside.cell(1, 0).verticalMerge)
        val outside = merged.insertRowBelow(1)
        assertEquals(VerticalMerge.NONE, outside.cell(2, 0).verticalMerge)
        assertEquals(4, outside.rows.size)
    }

    @Test
    fun `borrar la fila de origen traslada el contenido`() {
        val tall = grid().merge(CellRegion(0, 2, 0, 0)).deleteRow(0)!!
        assertEquals(VerticalMerge.RESTART, tall.cell(0, 0).verticalMerge)
        assertEquals("00|10|20", tall.cell(0, 0).text())
        val short = grid().merge(CellRegion(0, 1, 0, 0)).deleteRow(1)!!
        assertEquals(VerticalMerge.NONE, short.cell(0, 0).verticalMerge)
        assertNull(Table.create(1, 1, 10).deleteRow(0))
    }

    @Test
    fun `columnas con celdas combinadas`() {
        val merged = grid().merge(CellRegion(0, 0, 0, 1))
        assertEquals(listOf("3N", "1N"), merged.insertColumnRight(0).shape()[0])
        assertEquals(listOf("2N", "1N", "1N"), merged.insertColumnRight(1).shape()[0])
        assertEquals(listOf("1N", "1N"), merged.deleteColumn(0)!!.shape()[0])
        assertNull(Table.create(2, 1, 10).deleteColumn(0))
    }

    @Test
    fun `operaciones al azar mantienen una tabla valida`() {
        val random = Random(7)
        var table = Table.create(3, 3, 900)
        repeat(2000) {
            val row = random.nextInt(table.rows.size)
            val cell = random.nextInt(table.rows[row].cells.size)
            val column = random.nextInt(table.columnCount)
            val otherRow = random.nextInt(table.rows.size)
            val other = CellAddress(otherRow, random.nextInt(table.rows[otherRow].cells.size))
            // El constructor de Table valida las invariantes y falla si algo queda incoherente.
            val next = when (random.nextInt(6)) {
                0 -> table.merge(table.regionOf(CellAddress(row, cell), other))
                1 -> if (table.columnCount < 12) table.splitCell(row, cell) else table
                2 -> if (table.rows.size < 12) table.insertRowBelow(row) else table
                3 -> table.deleteRow(row)
                4 -> if (table.columnCount < 12) table.insertColumnRight(column) else table
                else -> table.deleteColumn(column)
            }
            table = next ?: Table.create(3, 3, 900)
            assertNotNull(table)
        }
    }

    @Test
    fun `las filas nuevas nacen altas y la fila insertada copia el alto de la de arriba`() {
        val table = Table.create(2, 2, 9000)
        assertTrue(table.rows.all { it.minHeight == Table.NewRowHeight })
        val grown = table.insertRowBelow(0)
        assertEquals(3, grown.rows.size)
        assertEquals(Table.NewRowHeight, grown.rows[1].minHeight)
    }
}
