package com.amaranto.core.engine

import com.amaranto.core.engine.command.CommandArgs
import com.amaranto.core.engine.command.ToggleState
import com.amaranto.core.model.block.Border
import com.amaranto.core.model.block.BorderStyle
import com.amaranto.core.model.block.CellBorders
import com.amaranto.core.model.block.Crop
import com.amaranto.core.model.block.FieldType
import com.amaranto.core.model.block.Image
import com.amaranto.core.model.block.Table
import com.amaranto.core.model.block.TextWrap
import com.amaranto.core.model.block.VerticalMerge
import com.amaranto.core.model.page.Orientation
import com.amaranto.core.model.page.PageSetup
import com.amaranto.core.model.page.PageSize
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ObjectCommandsTest {
    private fun Editor.table(index: Int = 0) = document.block(index) as Table

    private fun tableEditor(rows: Int = 3, columns: Int = 3): Editor {
        val editor = editor("")
        editor.execute("insert.table", CommandArgs.TableSize(rows, columns))
        return editor
    }

    @Test
    fun `insertar tabla ocupa el ancho de la pagina y deja el cursor dentro`() {
        val editor = tableEditor()
        assertEquals(listOf("Table", ""), editor.texts)
        assertEquals(inCell(0, 0, 0), editor.cursor)
        assertEquals(9360, editor.table().columnWidths.sum())
        assertFalse(editor.commandState("insert.table").enabled)
        assertFalse(editor.commandState("insert.pageBreak").enabled)
        editor.typeText("hola")
        assertEquals("Table", editor.texts[0])
        editor.execute("edit.undo")
        editor.execute("edit.undo")
        assertEquals(listOf(""), editor.texts)
    }

    @Test
    fun `filas y columnas`() {
        val editor = tableEditor(2, 2)
        editor.execute("table.insertRowBelow")
        assertEquals(3 to inCell(0, 1, 0), editor.table().rows.size to editor.cursor)
        editor.execute("table.insertColumnRight")
        assertEquals(3 to inCell(0, 1, 1), editor.table().columnCount to editor.cursor)
        editor.execute("table.deleteRow")
        assertEquals(2, editor.table().rows.size)
        editor.execute("table.deleteColumn")
        assertEquals(2, editor.table().columnCount)
        editor.select(inCell(0, 0, 0), inCell(0, 1, 1))
        editor.execute("table.deleteRow")
        assertEquals(listOf("", ""), editor.texts)
    }

    @Test
    fun `eliminar todas las columnas o la tabla`() {
        val columns = tableEditor(1, 2)
        columns.select(inCell(0, 0, 0), inCell(0, 0, 1))
        columns.execute("table.deleteColumn")
        assertEquals(listOf("", ""), columns.texts)
        val whole = tableEditor()
        whole.execute("table.delete")
        assertEquals(at(0, 0), whole.cursor)
        assertFalse(whole.commandState("table.delete").enabled)
    }

    @Test
    fun `combinar y dividir celdas`() {
        val editor = tableEditor()
        assertFalse(editor.commandState("table.mergeCells").enabled)
        editor.select(inCell(0, 0, 0), inCell(0, 1, 1))
        editor.execute("table.mergeCells")
        assertEquals(2, editor.table().cell(0, 0).gridSpan)
        assertEquals(VerticalMerge.RESTART, editor.table().cell(0, 0).verticalMerge)
        assertFalse(editor.commandState("table.mergeCells").enabled)
        editor.execute("table.splitCell")
        assertTrue(editor.table().rows.all { it.cells.size == 3 })
    }

    @Test
    fun `sombreado, bordes y fila de encabezado`() {
        val editor = tableEditor()
        editor.execute("table.shading", CommandArgs.Color(7))
        assertEquals(7, editor.table().cell(0, 0).shading)
        val borders = CellBorders.all(Border(BorderStyle.DASHED))
        editor.execute("table.borders", CommandArgs.Borders(borders))
        assertEquals(borders, editor.table().cell(0, 0).borders)
        editor.execute("table.headerRow")
        assertTrue(editor.table().rows[0].isHeader)
        assertEquals(ToggleState.ON, editor.commandState("table.headerRow").toggle)
        editor.select(inCell(0, 0, 0), inCell(0, 1, 0))
        assertEquals(ToggleState.MIXED, editor.commandState("table.headerRow").toggle)
        editor.execute("table.headerRow")
        assertTrue(editor.table().rows[1].isHeader)
        editor.execute("table.headerRow")
        assertFalse(editor.table().rows[0].isHeader)
    }

    @Test
    fun `los comandos de tabla se deshabilitan fuera`() {
        val editor = editor("a")
        for (command in editor.registry.all.filter { it.id.startsWith("table.") }) {
            assertFalse(editor.commandState(command.id).enabled, command.id)
            assertFalse(editor.execute(command.id), command.id)
        }
    }

    @Test
    fun `insertar imagen la ajusta al ancho y la selecciona`() {
        val editor = editor("ab")
        editor.select(0, 1)
        editor.execute("insert.image", CommandArgs.Picture(Image("m", 18720, 1000)))
        assertEquals(listOf("a", "Image", "b"), editor.texts)
        val image = editor.document.block(1) as Image
        assertEquals(9360 to 500, image.width to image.height)
        assertTrue(editor.commandState("image.rotate").enabled)
    }

    @Test
    fun `una imagen en una celda se ajusta a la celda`() {
        val editor = tableEditor(1, 3)
        editor.execute("insert.image", CommandArgs.Picture(Image("m", 6240, 6240)))
        assertEquals(3120, (editor.table().cell(0, 0).blocks[0] as Image).width)
        editor.execute("image.rotate")
        assertEquals(90, (editor.table().cell(0, 0).blocks[0] as Image).rotationDegrees)
    }

    @Test
    fun `editar imagen`() {
        val editor = editorOf(Image("m", 100, 100))
        editor.select(0, 0)
        editor.execute("image.resize", CommandArgs.Size(50, 60))
        editor.run("image.rotate", -90)
        editor.execute("image.crop", CommandArgs.Cropping(Crop(left = 0.25f)))
        editor.execute("image.wrap", CommandArgs.Wrapping(TextWrap.SQUARE))
        editor.run("image.altText", "gato")
        val expected = Image("m", 50, 60, 270, Crop(left = 0.25f), TextWrap.SQUARE, "gato")
        assertEquals(expected, editor.document.block(0))
        assertFalse(editor("a").commandState("image.resize").enabled)
    }

    @Test
    fun `salto de pagina`() {
        val editor = editor("ab")
        editor.select(0, 1)
        editor.execute("insert.pageBreak")
        assertEquals(listOf("a", "PageBreak", "b"), editor.texts)
        assertEquals(at(2, 0), editor.cursor)
    }

    @Test
    fun `configurar pagina y orientacion`() {
        val editor = editor("a")
        editor.execute("layout.pageSetup", CommandArgs.Page(PageSetup(PageSize.A4)))
        assertEquals(PageSize.A4, editor.document.sections[0].pageSetup.size)
        assertEquals(ToggleState.ON, editor.commandState("layout.portrait").toggle)
        editor.execute("layout.landscape")
        assertEquals(Orientation.LANDSCAPE, editor.document.sections[0].pageSetup.orientation)
        assertEquals(ToggleState.OFF, editor.commandState("layout.portrait").toggle)
        assertFalse(editor.execute("layout.landscape"))
        editor.execute("layout.portrait")
        assertEquals(Orientation.PORTRAIT, editor.document.sections[0].pageSetup.orientation)
    }

    @Test
    fun `encabezado, pie y numeros de pagina`() {
        val editor = editor("a")
        editor.run("layout.header", "Informe\n2026")
        assertEquals(listOf("Informe", "2026"), editor.document.sections[0].header!!.paragraphs.map { it.text })
        editor.execute("layout.pageNumbers")
        editor.run("layout.footer", "Pie")
        val footer = editor.document.sections[0].footer!!.paragraphs
        assertEquals(FieldType.PAGE_NUMBER, footer.last().runs[0].field)
        assertEquals("Pie", footer.first().text)
        assertEquals(ToggleState.ON, editor.commandState("layout.pageNumbers").toggle)
        editor.execute("layout.pageNumbers")
        assertEquals(1, editor.document.sections[0].footer!!.paragraphs.size)
        editor.run("layout.footer", "")
        editor.run("layout.header", "")
        assertNull(editor.document.sections[0].footer)
        assertNull(editor.document.sections[0].header)
        editor.execute("layout.pageNumbers")
        editor.execute("layout.pageNumbers")
        assertNull(editor.document.sections[0].footer)
    }
}
