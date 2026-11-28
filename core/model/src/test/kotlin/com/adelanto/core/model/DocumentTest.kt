package com.adelanto.core.model

import com.adelanto.core.model.block.Image
import com.adelanto.core.model.block.PageBreak
import com.adelanto.core.model.block.Table
import com.adelanto.core.model.page.HeaderFooter
import com.adelanto.core.model.page.Margins
import com.adelanto.core.model.page.Orientation
import com.adelanto.core.model.page.PageSetup
import com.adelanto.core.model.page.Section
import com.adelanto.core.model.position.CellAddress
import com.adelanto.core.model.position.DocPosition
import com.adelanto.core.model.position.DocRange
import com.adelanto.core.model.position.Selection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

class DocumentTest {
    private val twoSections = Document(
        listOf(Section(listOf(paragraph("a"), paragraph("b"))), Section(listOf(paragraph("c")))),
    )

    @Test
    fun `los indices son continuos entre secciones`() {
        assertEquals(3, twoSections.blockCount)
        assertEquals(1, twoSections.sectionIndexOf(2))
        assertEquals(listOf("a", "b", "c"), twoSections.texts)
        assertFailsWith<IndexOutOfBoundsException> { twoSections.block(3) }
        assertFailsWith<IndexOutOfBoundsException> { twoSections.sectionIndexOf(3) }
    }

    @Test
    fun `sustituir bloques comparte lo no modificado`() {
        val updated = twoSections.replaceBlock(0, paragraph("z"))
        assertSame(twoSections.sections[1], updated.sections[1])
        assertSame(twoSections.block(1), updated.block(1))
    }

    @Test
    fun `una seccion vacia desaparece y el documento nunca queda vacio`() {
        assertEquals(1, twoSections.replaceBlocks(2, 3, emptyList()).sections.size)
        val empty = twoSections.replaceBlocks(0, 3, emptyList())
        assertEquals(listOf(""), empty.texts)
        assertEquals(listOf("a", "b", "c", "d"), twoSections.replaceBlocks(3, 3, listOf(paragraph("d"))).texts)
    }

    @Test
    fun `clamp ajusta posiciones fuera de rango`() {
        val table = Table.create(2, 2, 1000)
        val document = documentOf(paragraph("ab"), table)
        assertEquals(at(0, 2), document.clamp(at(0, 50)))
        assertEquals(at(1, 1), document.clamp(at(9, 9)))
        assertEquals(DocPosition(1, 0, CellAddress(1, 1, 0)), document.clamp(DocPosition(1, 4, CellAddress(7, 7, 7))))
        assertEquals(at(0, 1), document.clamp(DocPosition(0, 1, CellAddress(0, 0))))
    }

    @Test
    fun `posiciones inicial y final con tablas`() {
        val document = documentOf(Table.create(2, 2, 1000))
        assertEquals(DocPosition(0, 0, CellAddress(0, 0, 0)), document.startPosition)
        assertEquals(DocPosition(0, 0, CellAddress(1, 1, 0)), document.endPosition)
    }

    @Test
    fun `orden de posiciones dentro y fuera de una tabla`() {
        val inside = DocPosition(1, 0, CellAddress(0, 0))
        assertTrue(at(1, 0) < inside)
        assertTrue(inside < at(1, 1))
        assertTrue(at(0, 9) < inside)
        assertTrue(inside < DocPosition(1, 0, CellAddress(0, 1)))
        assertTrue(inside < DocPosition(1, 2, CellAddress(0, 0)))
        assertFalse(inside.inSameContainer(at(1, 0)))
        assertEquals(at(4, 2), at(1, 1).at(4, 2))
    }

    @Test
    fun `seleccion con foco antes que ancla`() {
        val selection = Selection(at(1, 0), at(0, 1))
        assertEquals(at(0, 1), selection.start)
        assertEquals(at(1, 0), selection.end)
        assertFailsWith<IllegalArgumentException> { DocRange(at(1, 0), at(0, 0)) }
    }

    @Test
    fun `texto plano y transformacion de todos los parrafos`() {
        val header = HeaderFooter(listOf(paragraph("cabecera")))
        val document = Document(
            listOf(Section(listOf(paragraph("a"), Table.create(1, 2, 100), PageBreak), header = header)),
        )
        val upper = document.mapAllParagraphs { paragraph(it.text.ifEmpty { "x" }.uppercase()) }
        assertEquals("A\nX\tX\n", upper.plainText())
        assertEquals("CABECERA", upper.sections[0].header!!.paragraphs[0].text)
    }

    @Test
    fun `configuracion de pagina`() {
        val landscape = PageSetup(orientation = Orientation.LANDSCAPE)
        assertEquals(15840, landscape.width)
        assertEquals(12960, landscape.contentWidth)
        assertEquals(9360, landscape.contentHeight)
        assertFailsWith<IllegalArgumentException> { PageSetup(margins = Margins(start = 9000, end = 9000)) }
        assertFailsWith<IllegalArgumentException> { Margins(top = -1) }
        assertFailsWith<IllegalArgumentException> { Document(emptyList()) }
        assertFailsWith<IllegalArgumentException> { Section(emptyList()) }
        assertFailsWith<IllegalArgumentException> { Image("a", 0, 1) }
    }
}
