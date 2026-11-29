package com.amaranto.core.model

import com.amaranto.core.model.block.Paragraph
import com.amaranto.core.model.block.PageBreak
import com.amaranto.core.model.block.Run
import com.amaranto.core.model.position.DocPosition
import kotlin.test.Test
import kotlin.test.assertEquals

class StatisticsOutlineTest {

    @Test
    fun `cuenta palabras caracteres y parrafos`() {
        val doc = documentOf(paragraph("Hola, mundo — adiós"), paragraph(""), PageBreak, paragraph("  dos   palabras "))
        val all = TextStatistics.of(doc)
        // La raya suelta no es una palabra.
        assertEquals(5, all.words)
        assertEquals(36, all.characters)
        assertEquals(27, all.charactersWithoutSpaces)
        assertEquals(2, all.paragraphs)
    }

    @Test
    fun `un emoji cuenta como un caracter y no como palabra`() {
        val statistics = TextStatistics.of(document("sí 😀"))
        assertEquals(1, statistics.words)
        assertEquals(4, statistics.characters)
        assertEquals(3, statistics.charactersWithoutSpaces)
    }

    @Test
    fun `cuenta solo lo seleccionado`() {
        val doc = document("uno dos tres", "cuatro cinco")
        val selected = TextStatistics.of(doc, range(0, 4, 1, 6))
        assertEquals(3, selected.words)
        assertEquals(14, selected.characters)
        assertEquals(2, selected.paragraphs)
        assertEquals(TextStatistics(), TextStatistics.of(doc, range(0, 4, 0, 4)))
    }

    @Test
    fun `un documento vacio no tiene nada`() {
        assertEquals(TextStatistics(), TextStatistics.of(document("")))
    }

    @Test
    fun `el esquema recoge los titulos con su nivel y su sitio`() {
        fun styled(text: String, style: String) = Paragraph(
            if (text.isEmpty()) emptyList() else listOf(Run(text)),
            styleId = style,
        )
        val doc = documentOf(
            styled("Informe", "Title"),
            styled("Primero", "Heading1"),
            paragraph("texto"),
            styled("   ", "Heading1"),
            styled(" Detalle ", "Heading3"),
        )
        assertEquals(
            listOf(
                Heading(0, "Primero", DocPosition(1, 0)),
                Heading(2, "Detalle", DocPosition(4, 0)),
            ),
            Outline.of(doc),
        )
    }
}
