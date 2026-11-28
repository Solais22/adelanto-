package com.adelanto.core.model

import com.adelanto.core.model.block.Paragraph
import com.adelanto.core.model.block.Run
import com.adelanto.core.model.block.Table
import com.adelanto.core.model.block.TableCell
import com.adelanto.core.model.block.TableRow
import com.adelanto.core.model.page.HeaderFooter
import com.adelanto.core.model.page.Section
import com.adelanto.core.model.review.FormatChange
import com.adelanto.core.model.review.Revision
import com.adelanto.core.model.review.RevisionType
import com.adelanto.core.model.review.RunAnnotations
import com.adelanto.core.model.review.hasRevisions
import com.adelanto.core.model.review.resolveRevisions
import com.adelanto.core.model.review.revisions
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

class RevisionTest {
    private fun revision(id: Int) = Revision(id, "Ana", 0)

    private val document = documentOf(
        Paragraph(
            listOf(
                Run("base "),
                Run("nuevo ", annotations = RunAnnotations(insertion = revision(1))),
                Run("viejo ", annotations = RunAnnotations(deletion = revision(2))),
                Run("fuerte", BOLD, annotations = RunAnnotations(formatChange = FormatChange(revision(3), ITALIC))),
            ),
            markInsertion = revision(4),
        ),
        paragraph("sigue"),
    )

    @Test
    fun `lista los cambios en orden`() {
        val list = document.revisions()
        assertEquals(listOf(1, 2, 3, 4), list.map { it.revision.id })
        assertEquals(RevisionType.FORMAT, list[2].type)
        assertTrue(document.hasRevisions())
    }

    @Test
    fun `aceptar todo`() {
        val result = document.resolveRevisions(accept = true)
        assertEquals(listOf("base nuevo fuerte", "sigue"), result.texts)
        assertFalse(result.hasRevisions())
        assertEquals(true, (result.block(0) as Paragraph).runs.last().format.bold)
    }

    @Test
    fun `rechazar todo une el parrafo insertado y restaura formato`() {
        val result = document.resolveRevisions(accept = false)
        assertEquals(listOf("base viejo fuertesigue"), result.texts)
        val paragraph = result.block(0) as Paragraph
        assertTrue(paragraph.runs.any { it.format.italic == true })
        assertFalse(result.hasRevisions())
    }

    @Test
    fun `resolver solo algunos`() {
        val result = document.resolveRevisions(accept = true, ids = setOf(2))
        assertEquals(listOf(1, 3, 4), result.revisions().map { it.revision.id })
        assertSame(document, document.resolveRevisions(true, setOf(99)))
    }

    @Test
    fun `revisiones en tablas y encabezados`() {
        val marked = Paragraph(listOf(Run("t", annotations = RunAnnotations(insertion = revision(5)))))
        val table = Table(listOf(10), listOf(TableRow(listOf(TableCell(listOf(marked))))))
        val inHeader = Document(listOf(Section(listOf(table), header = HeaderFooter(listOf(marked)))))
        assertTrue(inHeader.hasRevisions())
        assertEquals(2, inHeader.revisions().size)
        assertFalse(inHeader.resolveRevisions(false).hasRevisions())
        val footerOnly = Document(listOf(Section(footer = HeaderFooter(listOf(marked)))))
        assertTrue(footerOnly.hasRevisions())
    }

    @Test
    fun `una marca eliminada en un parrafo vacio antes de una imagen lo quita`() {
        val empty = Paragraph(markDeletion = revision(6))
        val result = documentOf(empty, com.adelanto.core.model.block.PageBreak).resolveRevisions(true)
        assertEquals(listOf("PageBreak"), result.texts)
    }
}
