package com.adelanto.core.model

import com.adelanto.core.model.block.Image
import com.adelanto.core.model.block.PageBreak
import com.adelanto.core.model.block.Paragraph
import com.adelanto.core.model.block.Run
import com.adelanto.core.model.block.Table
import com.adelanto.core.model.edit.deleteRange
import com.adelanto.core.model.edit.ensureParagraph
import com.adelanto.core.model.edit.extract
import com.adelanto.core.model.edit.insertFragment
import com.adelanto.core.model.edit.insertText
import com.adelanto.core.model.edit.isCellRange
import com.adelanto.core.model.edit.paragraphSpans
import com.adelanto.core.model.edit.placeBlock
import com.adelanto.core.model.edit.splitParagraph
import com.adelanto.core.model.page.Section
import com.adelanto.core.model.position.CellAddress
import com.adelanto.core.model.position.DocPosition
import com.adelanto.core.model.position.DocRange
import com.adelanto.core.model.review.Revision
import com.adelanto.core.model.review.RunAnnotations
import com.adelanto.core.model.style.CharFormat
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RangeEditingTest {
    private val image = Image("img", 100, 100)

    private fun cell(row: Int, column: Int, offset: Int = 0) = DocPosition(1, offset, CellAddress(row, column, 0))

    private fun withTable(): Document {
        var document = documentOf(paragraph("antes"), Table.create(2, 2, 1000), paragraph("después"))
        listOf("a", "b", "c", "d").forEachIndexed { i, text ->
            document = document.insertText(cell(i / 2, i % 2), text, CharFormat()).document
        }
        return document
    }

    @Test
    fun `borrar entre parrafos los combina`() {
        val result = document("hola", "medio", "mundo").deleteRange(range(0, 2, 2, 3))
        assertEquals(listOf("hodo"), result.document.texts)
        assertEquals(at(0, 2), result.position)
    }

    @Test
    fun `borrar a traves de secciones`() {
        val document = Document(listOf(Section(listOf(paragraph("uno"))), Section(listOf(paragraph("dos")))))
        val result = document.deleteRange(range(0, 1, 1, 2))
        assertEquals(listOf("us"), result.document.texts)
        assertEquals(1, result.document.sections.size)
    }

    @Test
    fun `borrar un rango vacio no cambia nada`() {
        val document = document("a")
        assertEquals(document, document.deleteRange(range(0, 1, 0, 1)).document)
    }

    @Test
    fun `borrar bloques sin texto`() {
        val document = documentOf(paragraph("ab"), image, paragraph("cd"))
        assertEquals(listOf("ab", "cd"), document.deleteRange(range(1, 0, 1, 1)).document.texts)
        assertEquals(listOf("ad"), document.deleteRange(range(0, 1, 2, 1)).document.texts)
        assertEquals(listOf("ab", "Image", "d"), document.deleteRange(range(1, 1, 2, 1)).document.texts)
        assertEquals(listOf("a", "Image", "cd"), document.deleteRange(range(0, 1, 1, 0)).document.texts)
        val only = documentOf(image).deleteRange(range(0, 0, 0, 1))
        assertEquals(listOf(""), only.document.texts)
        val last = documentOf(paragraph("a"), image).deleteRange(range(1, 0, 1, 1))
        assertEquals(at(0, 1), last.position)
    }

    @Test
    fun `un rango que sale de una tabla la incluye entera`() {
        val result = withTable().deleteRange(DocRange(cell(0, 1), at(2, 2)))
        assertEquals(listOf("antes", "spués"), result.document.texts)
    }

    @Test
    fun `borrar entre celdas vacia sin romper la tabla`() {
        val range = DocRange(cell(0, 0), cell(1, 0, 1))
        assertTrue(range.isCellRange())
        val table = withTable().deleteRange(range).document.block(1) as Table
        assertEquals(listOf("", "b", "", "d"), table.rows.flatMap { r -> r.cells.map { (it.blocks[0] as Paragraph).text } })
    }

    @Test
    fun `borrar dentro de una celda`() {
        val result = withTable().deleteRange(DocRange(cell(0, 1), cell(0, 1, 1)))
        assertEquals("", result.document.paragraphAt(cell(0, 1))!!.text)
    }

    @Test
    fun `los tramos de parrafo recorren el documento en orden`() {
        val spans = withTable().paragraphSpans(range(0, 2, 2, 3))
        assertEquals(listOf("antes", "a", "b", "c", "d", "después"), spans.map { it.paragraph.text })
        assertEquals(2, spans.first().start)
        assertEquals(3, spans.last().end)
        assertEquals(1, withTable().paragraphSpans(range(1, 1, 2, 1)).size)
    }

    @Test
    fun `escribir junto a una imagen crea un parrafo`() {
        val before = documentOf(image).insertText(at(0, 0), "a", CharFormat())
        assertEquals(listOf("a", "Image"), before.document.texts)
        val after = documentOf(image).ensureParagraph(at(0, 1))
        assertEquals(listOf("Image", ""), after.document.texts)
    }

    @Test
    fun `enter al final de un titulo usa el estilo siguiente`() {
        val title = paragraph("Título").copy(styleId = "Heading1")
        val result = documentOf(title).splitParagraph(at(0, 6))
        assertEquals("Normal", (result.document.block(1) as Paragraph).styleId)
        assertEquals(at(1, 0), result.position)
        val middle = documentOf(title).splitParagraph(at(0, 2))
        assertEquals("Heading1", (middle.document.block(1) as Paragraph).styleId)
    }

    @Test
    fun `extraer omite revisiones eliminadas`() {
        val deleted = Run("borrado", annotations = RunAnnotations(deletion = Revision(1, "Ana", 0)))
        val document = documentOf(Paragraph(listOf(Run("si "), deleted)), image, paragraph("fin"))
        val fragment = document.extract(range(0, 1, 2, 2))
        assertEquals(3, fragment.size)
        assertEquals("i ", (fragment[0] as Paragraph).text)
        assertEquals("fi", (fragment[2] as Paragraph).text)
        assertTrue(document.extract(range(0, 1, 0, 1)).isEmpty())
        assertEquals(1, document.extract(range(0, 10, 1, 1)).filterIsInstance<Image>().size)
    }

    @Test
    fun `extraer celdas`() {
        val fragment = withTable().extract(DocRange(cell(0, 0), cell(0, 1, 1)))
        assertEquals(listOf("a", "b"), fragment.map { (it as Paragraph).text })
        val whole = withTable().extract(range(1, 0, 1, 1))
        assertTrue(whole.single() is Table)
    }

    @Test
    fun `pegar un parrafo en medio de otro`() {
        val result = document("ab").insertFragment(at(0, 1), listOf(paragraph("XY", BOLD)))
        assertEquals(listOf("aXYb"), result.document.texts)
        assertEquals(at(0, 3), result.position)
    }

    @Test
    fun `pegar en un parrafo vacio adopta el estilo`() {
        val source = paragraph("t").copy(styleId = "Title")
        val result = document("").insertFragment(at(0, 0), listOf(source))
        assertEquals("Title", (result.document.block(0) as Paragraph).styleId)
    }

    @Test
    fun `pegar varios bloques`() {
        val fragment = listOf(paragraph("1"), image, paragraph("2"))
        val result = document("ab").insertFragment(at(0, 1), fragment)
        assertEquals(listOf("a1", "Image", "2b"), result.document.texts)
        assertEquals(at(2, 1), result.position)
    }

    @Test
    fun `pegar bloques sin texto en los extremos`() {
        val result = document("ab").insertFragment(at(0, 1), listOf(image, PageBreak))
        assertEquals(listOf("a", "Image", "PageBreak", "b"), result.document.texts)
        assertEquals(at(3, 0), result.position)
        val single = document("").insertFragment(at(0, 0), listOf(image))
        assertEquals(listOf("Image", ""), single.document.texts)
        assertEquals(document("a"), document("a").insertFragment(at(0, 0), emptyList()).document)
    }

    @Test
    fun `pegar una tabla dentro de una celda la aplana`() {
        val table = withTable().block(1)
        val result = withTable().insertFragment(cell(0, 0, 1), listOf(table, PageBreak))
        val target = (result.document.block(1) as Table).cell(0, 0)
        assertEquals("aaabcd".length - 1, target.blocks.sumOf { (it as Paragraph).length })
        assertEquals(withTable(), withTable().insertFragment(cell(0, 0), listOf(PageBreak)).document)
    }

    @Test
    fun `colocar un bloque divide el parrafo`() {
        val middle = document("abcd").placeBlock(at(0, 2), PageBreak)
        assertEquals(listOf("ab", "PageBreak", "cd"), middle.document.texts)
        assertEquals(at(2, 0), middle.position)
        val start = document("ab").placeBlock(at(0, 0), image)
        assertEquals(listOf("Image", "ab"), start.document.texts)
        val besides = documentOf(image).placeBlock(at(0, 1), PageBreak)
        assertEquals(listOf("Image", "PageBreak", ""), besides.document.texts)
    }
}
