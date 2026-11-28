package com.adelanto.core.model

import com.adelanto.core.model.text.Boundaries
import com.adelanto.core.model.text.Graphemes
import com.adelanto.core.model.text.TextSpan
import com.adelanto.core.model.text.codePointLength
import com.adelanto.core.model.text.substringByCodePoints
import kotlin.test.Test
import kotlin.test.assertEquals

class TextTest {
    private val family = "👨‍👩‍👧"

    @Test
    fun `los offsets cuentan puntos de codigo`() {
        assertEquals(3, "a😀b".codePointLength)
        assertEquals("😀", "a😀b".substringByCodePoints(1, 2))
        assertEquals("😀b", "a😀b".substringByCodePoints(1))
    }

    @Test
    fun `un emoji compuesto es un solo grafema`() {
        val text = "a${family}b"
        val end = 1 + family.codePointLength
        assertEquals(1, Graphemes.previousBoundary(text, end))
        assertEquals(end, Graphemes.nextBoundary(text, 1))
    }

    @Test
    fun `banderas tonos de piel y acentos combinantes`() {
        val flags = "🇪🇸🇲🇽"
        assertEquals(2, Graphemes.nextBoundary(flags, 0))
        assertEquals(2, Graphemes.previousBoundary(flags, 4))
        assertEquals(2, Graphemes.nextBoundary("👍🏽x", 0))
        assertEquals(0, Graphemes.previousBoundary("e\u0301", 2))
        assertEquals(2, Graphemes.nextBoundary("\r\na", 0))
    }

    @Test
    fun `limites en texto vacio y extremos`() {
        assertEquals(0, Graphemes.previousBoundary("", 0))
        assertEquals(0, Graphemes.nextBoundary("", 0))
        assertEquals(0, Graphemes.previousBoundary("ab", 1))
        assertEquals(2, Graphemes.nextBoundary("ab", 1))
    }

    @Test
    fun `seleccion de palabra`() {
        val text = "hola, mundo_1  fin"
        assertEquals(TextSpan(0, 4), Boundaries.word(text, 2))
        assertEquals(TextSpan(0, 4), Boundaries.word(text, 4))
        assertEquals(TextSpan(6, 13), Boundaries.word(text, 8))
        assertEquals(TextSpan(13, 15), Boundaries.word(text, 14))
        assertEquals(TextSpan(15, 18), Boundaries.word(text, 18))
        assertEquals(TextSpan(0, 0), Boundaries.word("", 3))
    }

    @Test
    fun `seleccion de oracion`() {
        val text = "Uno. Dos 3.5 veces! (Tres.) Cuatro"
        assertEquals(TextSpan(0, 4), Boundaries.sentence(text, 1))
        assertEquals(TextSpan(5, 19), Boundaries.sentence(text, 7))
        assertEquals(TextSpan(20, 27), Boundaries.sentence(text, 22))
        assertEquals(TextSpan(28, 34), Boundaries.sentence(text, 30))
    }
}
