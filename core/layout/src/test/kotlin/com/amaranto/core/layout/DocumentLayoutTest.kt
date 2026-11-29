package com.amaranto.core.layout

import com.amaranto.core.model.block.Image
import com.amaranto.core.model.block.PageBreak
import com.amaranto.core.model.block.Table
import com.amaranto.core.model.block.TableCell
import com.amaranto.core.model.block.TableRow
import com.amaranto.core.model.position.CellAddress
import com.amaranto.core.model.position.DocPosition
import com.amaranto.core.model.style.ParagraphProperties
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

private fun at(block: Int, offset: Int) = DocPosition(block, offset)
private fun cell(row: Int, column: Int, offset: Int = 0) = DocPosition(0, offset, CellAddress(row, column, 0))

class DocumentLayoutTest {

    /** Líneas: [0,20), [20,40), [40,45). Las dos primeras en la página 0. */
    private val long = layoutOf(documentOf(p("a".repeat(19) + " " + "b".repeat(19) + " " + "c".repeat(5))))

    @Test
    fun `el cursor se coloca en su linea y pagina`() {
        assertEquals(CaretBox(0, 40f, 40f, 80f), long.caret(at(0, 0)))
        assertEquals(CaretBox(0, 80f, 80f, 120f), long.caret(at(0, 22)))
        assertEquals(CaretBox(1, 140f, 40f, 80f), long.caret(at(0, 45)))
        // Fuera de rango se ajusta; un bloque inexistente no tiene cursor.
        assertEquals(long.caret(at(0, 45)), long.caret(at(0, 99)))
        assertNull(long.caret(at(7, 0)))
    }

    @Test
    fun `tocar la pagina devuelve la posicion mas cercana`() {
        assertEquals(at(0, 2), long.positionAt(0, 79f, 50f))
        assertEquals(at(0, 22), long.positionAt(0, 81f, 90f))
        // Más allá del final de una línea partida se queda en esa línea.
        assertEquals(at(0, 19), long.positionAt(0, 900f, 50f))
        assertEquals(at(0, 45), long.positionAt(1, 900f, 900f))
        // En el margen superior se toma la primera línea.
        assertEquals(at(0, 0), long.positionAt(0, 0f, 0f))
    }

    @Test
    fun `el cursor no parte un emoji compuesto`() {
        val layout = layoutOf(documentOf(p("a👨‍👩‍👧b")))
        val fragment = layout.pages[0].fragments.single() as TextFragment
        val offsets = (0..200 step 5).map { fragment.offsetAt(0, 40f + it) }.toSet()
        assertEquals(setOf(0, 1, 6, 7), offsets)
    }

    @Test
    fun `la seleccion cubre cada linea y marca el salto de parrafo`() {
        val layout = layoutOf(documentOf(p("hola"), p("mundo")))
        val rects = layout.selectionRects(0, at(0, 2), at(1, 3))
        assertEquals(2, rects.size)
        assertEquals(LayoutRect(80f, 40f, 130f, 80f), rects[0])
        assertEquals(LayoutRect(40f, 80f, 100f, 120f), rects[1])
        assertEquals(emptyList(), layout.selectionRects(0, at(0, 1), at(0, 1)))
        assertEquals(emptyList(), layout.selectionRects(5, at(0, 0), at(1, 3)))
    }

    @Test
    fun `la seleccion pasa de una pagina a otra`() {
        assertEquals(2, long.selectionRects(0, at(0, 0), at(0, 45)).size)
        assertEquals(listOf(LayoutRect(40f, 40f, 80f, 80f)), long.selectionRects(1, at(0, 0), at(0, 42)))
    }

    @Test
    fun `principio y fin de linea`() {
        assertEquals(at(0, 20), long.lineStart(at(0, 25)))
        assertEquals(at(0, 39), long.lineEnd(at(0, 25)))
        assertEquals(at(0, 45), long.lineEnd(at(0, 41)))
    }

    @Test
    fun `subir y bajar conserva la columna a traves de las paginas`() {
        val down = long.moveVertically(at(0, 3), 1)!!
        assertEquals(at(0, 23), down.position)
        val nextPage = long.moveVertically(down.position, 1, down.goalX)!!
        assertEquals(at(0, 43), nextPage.position)
        assertNull(long.moveVertically(nextPage.position, 1, down.goalX))
        assertEquals(at(0, 23), long.moveVertically(nextPage.position, -1, down.goalX)!!.position)
        assertNull(long.moveVertically(at(0, 3), -1))
    }

    @Test
    fun `una linea corta no pierde la columna`() {
        val layout = layoutOf(documentOf(p("abcdefghij"), p("a"), setup = smallPage))
        val down = layout.moveVertically(at(0, 8), 1)!!
        assertEquals(at(1, 1), down.position)
        assertEquals(at(0, 8), layout.moveVertically(down.position, -1, down.goalX)!!.position)
    }

    @Test
    fun `un parrafo con sangria no se salta al bajar`() {
        val indented = ParagraphProperties(indentStart = 1000)
        val layout = layoutOf(documentOf(p("uno"), p("dos", indented), PageBreak, p("tres")))
        assertEquals(at(1, 0), layout.moveVertically(at(0, 0), 1)!!.position)
    }

    @Test
    fun `en una tabla bajar sigue en la misma columna`() {
        val row = { a: String, b: String -> TableRow(listOf(TableCell(listOf(p(a))), TableCell(listOf(p(b))))) }
        val table = Table(listOf(1000, 1000), listOf(row("aa", "bb"), row("cc", "dd")))
        val layout = layoutOf(documentOf(table))
        assertEquals(cell(1, 1, 1), layout.moveVertically(cell(0, 1, 1), 1)!!.position)
        assertEquals(cell(0, 0, 1), layout.moveVertically(cell(1, 0, 1), -1)!!.position)
        // Tocar dentro de una celda elige su contenido, aunque otra esté más cerca.
        assertEquals(cell(0, 1, 0), layout.positionAt(0, 241f, 41f))
        // Antes y después de la tabla.
        assertEquals(40f, layout.caret(at(0, 0))!!.x)
        assertEquals(440f, layout.caret(at(0, 1))!!.x)
    }

    @Test
    fun `imagenes y saltos admiten cursor antes y despues`() {
        val layout = layoutOf(documentOf(Image("m", 1000, 250), PageBreak))
        assertEquals(40f, layout.caret(at(0, 0))!!.x)
        assertEquals(240f, layout.caret(at(0, 1))!!.x)
        assertEquals(at(0, 1), layout.positionAt(0, 230f, 50f))
        assertEquals(1, layout.selectionRects(0, at(0, 0), at(0, 1)).size)
        // La página en blanco tras el salto manda el cursor al final de la anterior.
        assertEquals(at(1, 1), layout.positionAt(1, 100f, 50f))
    }
}
