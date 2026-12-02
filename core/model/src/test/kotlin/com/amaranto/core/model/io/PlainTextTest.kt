package com.amaranto.core.model.io

import com.amaranto.core.model.Document
import com.amaranto.core.model.block.PageBreak
import com.amaranto.core.model.block.Paragraph
import com.amaranto.core.model.block.Table
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PlainTextTest {
    private fun paragraphs(document: Document) = document.blocks.filterIsInstance<Paragraph>()

    @Test
    fun `el texto plano conserva una linea por parrafo`() {
        val document = PlainText.import("Hola\n\nmundo\n", markdown = false)
        assertEquals(listOf("Hola", "", "mundo"), paragraphs(document).map { it.text })
        assertEquals("Hola\n\nmundo\n", PlainText.export(document, markdown = false))
    }

    @Test
    fun `un archivo vacio da un documento con un parrafo`() {
        assertEquals(1, PlainText.import("", markdown = false).blocks.size)
        assertEquals(1, PlainText.import("\n\n", markdown = true).blocks.size)
    }

    @Test
    fun `markdown lee titulos, listas, enfasis y saltos`() {
        val source = "# Informe\n\nTexto con **negrita** y *cursiva*.\n\n- uno\n- dos\n\n1. primero\n2. segundo\n\n---\n\n## Fin\n"
        val document = PlainText.import(source, markdown = true)
        val blocks = document.blocks
        assertEquals("Heading1", (blocks[0] as Paragraph).styleId)
        val runs = (blocks[1] as Paragraph).runs
        assertEquals(listOf("Texto con ", "negrita", " y ", "cursiva", "."), runs.map { it.text })
        assertEquals(true, runs[1].format.bold)
        assertEquals(true, runs[3].format.italic)
        val first = (blocks[2] as Paragraph).properties.numbering!!
        val second = (blocks[3] as Paragraph).properties.numbering!!
        assertEquals(first.numId, second.numId)
        assertTrue((blocks[4] as Paragraph).properties.numbering!!.numId != first.numId)
        assertTrue(blocks[6] is PageBreak)
        assertEquals("Heading2", (blocks[7] as Paragraph).styleId)
    }

    @Test
    fun `una marca sin pareja y un guion bajo en una palabra quedan como texto`() {
        val document = PlainText.import("2 * 3 y nombre_de_variable y **abierta", markdown = true)
        assertEquals("2 * 3 y nombre_de_variable y **abierta", (document.blocks[0] as Paragraph).text)
    }

    @Test
    fun `ida y vuelta de markdown conserva el contenido`() {
        val source = "# Título\n\nUn **párrafo** con *énfasis*.\n\n- a\n- b\n"
        val again = PlainText.export(PlainText.import(source, markdown = true), markdown = true)
        assertEquals(source, again)
    }

    @Test
    fun `las listas numeradas se cuentan en texto plano`() {
        val document = PlainText.import("1. uno\n2. dos\n", markdown = true)
        assertEquals("1. uno\n2. dos\n", PlainText.export(document, markdown = false))
    }

    @Test
    fun `una tabla sale con tabuladores o con barras`() {
        val table = Table(
            listOf(1000, 1000),
            listOf(
                com.amaranto.core.model.block.TableRow(listOf(cell("A"), cell("B"))),
                com.amaranto.core.model.block.TableRow(listOf(cell("1"), cell("2"))),
            ),
        )
        val document = Document(sections = listOf(com.amaranto.core.model.page.Section(listOf(table))))
        assertEquals("A\tB\n1\t2\n", PlainText.export(document, markdown = false))
        assertEquals("| A | B |\n| --- | --- |\n| 1 | 2 |\n", PlainText.export(document, markdown = true))
    }

    private fun cell(text: String) = com.amaranto.core.model.block.TableCell(
        listOf(Paragraph(listOf(com.amaranto.core.model.block.Run(text)))),
    )
}
