package com.amaranto.core.model

import com.amaranto.core.model.block.FieldType
import com.amaranto.core.model.block.Paragraph
import com.amaranto.core.model.block.Run
import com.amaranto.core.model.block.normalizeRuns
import com.amaranto.core.model.review.Revision
import com.amaranto.core.model.style.CharFormat
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class ParagraphTest {
    private val base = Paragraph(listOf(Run("hola "), Run("mundo", BOLD)))

    @Test
    fun `insertar en el limite entre runs une con el que tiene el mismo formato`() {
        val plain = base.insertText(5, "gran ", CharFormat())
        assertEquals(listOf("hola gran ", "mundo"), plain.runs.map { it.text })
        val bold = base.insertText(5, "gran ", BOLD)
        assertEquals(listOf("hola ", "gran mundo"), bold.runs.map { it.text })
    }

    @Test
    fun `insertar en medio de un run con otro formato lo parte en tres`() {
        val result = base.insertText(2, "X", ITALIC)
        assertEquals(listOf("ho", "X", "la ", "mundo"), result.runs.map { it.text })
    }

    @Test
    fun `insertar al principio y al final`() {
        assertEquals("¡hola mundo", base.insertText(0, "¡", CharFormat()).text)
        assertEquals("hola mundo!", base.insertText(10, "!", BOLD).text)
    }

    @Test
    fun `borrar a traves de runs y volver a unirlos`() {
        val split = Paragraph(listOf(Run("ab"), Run("cd", BOLD), Run("ef")))
        val result = split.deleteRange(2, 4)
        assertEquals(listOf("abef"), result.runs.map { it.text })
        assertEquals("af", split.deleteRange(1, 5).text)
    }

    @Test
    fun `offsets con emoji no parten pares subrogados`() {
        val emoji = paragraph("a😀🎉b")
        assertEquals(4, emoji.length)
        assertEquals("a🎉b", emoji.deleteRange(1, 2).text)
        assertEquals("a😀x🎉b", emoji.insertText(2, "x", CharFormat()).text)
        val (head, tail) = emoji.split(2)
        assertEquals("a😀" to "🎉b", head.text to tail.text)
    }

    @Test
    fun `dividir conserva formatos y marcas`() {
        val marked = base.copy(markDeletion = Revision(1, "Ana", 0))
        val (head, tail) = marked.split(7)
        assertEquals("hola mu", head.text)
        assertEquals("ndo", tail.text)
        assertNull(head.markDeletion)
        assertEquals(1, tail.markDeletion?.id)
        assertEquals(true, head.markFormat.bold)
    }

    @Test
    fun `dividir al final hereda el formato en la linea vacia`() {
        val (_, tail) = base.split(base.length)
        assertEquals(0, tail.length)
        assertEquals(true, tail.typingFormatAt(0).bold)
    }

    @Test
    fun `combinar parrafos`() {
        val first = paragraph("uno").copy(styleId = "Heading1")
        val second = paragraph("dos").copy(styleId = "Title")
        val merged = first.merge(second)
        assertEquals("unodos", merged.text)
        assertEquals("Heading1", merged.styleId)
        assertEquals(1, merged.runs.size)
        assertEquals("Title", paragraph("").merge(second).styleId)
    }

    @Test
    fun `formato de escritura y tramos`() {
        assertNull(base.typingFormatAt(0).bold)
        assertNull(base.typingFormatAt(5).bold)
        assertEquals(true, base.typingFormatAt(6).bold)
        assertNull(paragraph("").runAt(0))
        assertFailsWith<IllegalArgumentException> { base.runsBetween(3, 99) }
    }

    @Test
    fun `los campos no se unen y los runs vacios desaparecen`() {
        val field = Run("1", field = FieldType.PAGE_NUMBER)
        assertEquals(3, normalizeRuns(listOf(field, field, Run(""), Run("a"))).size)
    }

    @Test
    fun `mapRuns solo afecta al tramo`() {
        val result = base.mapRuns(0, 4) { it.copy(format = ITALIC) }
        assertEquals(listOf("hola", " ", "mundo"), result.runs.map { it.text })
    }
}
