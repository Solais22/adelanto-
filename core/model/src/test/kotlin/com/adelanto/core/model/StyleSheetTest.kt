package com.adelanto.core.model

import com.adelanto.core.model.style.Alignment
import com.adelanto.core.model.style.CharFormat
import com.adelanto.core.model.style.NumberingRef
import com.adelanto.core.model.style.ParagraphProperties
import com.adelanto.core.model.style.Style
import com.adelanto.core.model.style.StyleSheet
import com.adelanto.core.model.style.StyleType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StyleSheetTest {
    private val sheet = StyleSheet.builtIn()
        .put(Style("Base", "Base", charFormat = CharFormat(color = 1, italic = true, fontSizeHalfPoints = 30)))
        .put(Style("Child", "Hijo", basedOn = "Base", charFormat = CharFormat(color = 2)))
        .put(
            Style(
                "Emphasis", "Énfasis", StyleType.CHARACTER,
                charFormat = CharFormat(color = 3, bold = true),
            ),
        )

    @Test
    fun `cascada directo, caracter, parrafo y valores por defecto`() {
        val result = sheet.resolveCharFormat(CharFormat(bold = false), "Emphasis", "Child")
        assertEquals(false, result.bold)
        assertEquals(3, result.color)
        assertEquals(true, result.italic)
        assertEquals(30, result.fontSizeHalfPoints)
        assertEquals("Carlito", result.fontFamily)
        assertEquals(false, result.underline)
    }

    @Test
    fun `la herencia basedOn da prioridad al hijo`() {
        assertEquals(2, sheet.resolveCharFormat(CharFormat(), null, "Child").color)
        assertEquals(listOf("Child", "Base"), sheet.chain("Child").map { it.id })
    }

    @Test
    fun `propiedades de parrafo en cascada`() {
        val direct = ParagraphProperties(alignment = Alignment.CENTER)
        val result = sheet.resolveParagraphProperties(direct, "Heading1")
        assertEquals(Alignment.CENTER, result.alignment)
        assertEquals(240, result.spaceBefore)
        assertEquals(259, result.lineSpacing)
        assertEquals(0, result.outlineLevel)
    }

    @Test
    fun `un estilo desconocido usa los valores por defecto`() {
        assertEquals(22, sheet.resolveCharFormat(CharFormat(), "nada", "nada").fontSizeHalfPoints)
        assertNull(sheet["nada"])
    }

    @Test
    fun `los ciclos se detectan y no bloquean la resolucion`() {
        val cyclic = Style("Base", "Base", basedOn = "Child")
        assertTrue(sheet.createsCycle(cyclic))
        assertFalse(sheet.createsCycle(Style("Nuevo", "Nuevo", basedOn = "Child")))
        assertEquals(2, sheet.put(cyclic).chain("Base").size)
    }

    @Test
    fun `el nivel de lista esta limitado`() {
        assertFailsWith<IllegalArgumentException> { NumberingRef(1, 9) }
    }
}
