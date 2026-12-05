package com.amaranto.core.layout

import com.amaranto.core.model.block.Image
import com.amaranto.core.model.block.TextWrap
import com.amaranto.core.model.style.Alignment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Ajuste del texto alrededor de imágenes: el texto fluye a su lado, detrás o delante. */
class TextWrapTest {
    private val letters = "a".repeat(30)

    private fun picture(wrap: TextWrap, align: Alignment = Alignment.START, width: Int = 500, height: Int = 150) =
        Image("m", width = width, height = height, wrap = wrap, align = align)

    private fun DocumentLayout.text() = pages.flatMap { it.fragments }.filterIsInstance<TextFragment>().first { it.role == TextRole.BODY }
    private fun DocumentLayout.image() = pages.flatMap { it.fragments }.filterIsInstance<ImageFragment>().first()

    @Test
    fun `con texto alrededor la primera linea es mas corta y queda junto a la imagen`() {
        val layout = layoutOf(documentOf(picture(TextWrap.SQUARE), p(letters)))
        val text = layout.text()
        // 400 - 100 de imagen - 8 de hueco = 292 unidades = 14 caracteres de 20.
        assertEquals(14, text.measured.lines[0].end)
        assertEquals(layout.image().bounds.top, text.bounds.top, 0.01f)
    }

    @Test
    fun `pasada la imagen el texto vuelve a usar todo el ancho`() {
        val layout = layoutOf(documentOf(picture(TextWrap.SQUARE), p(letters)))
        val lines = layout.text().measured.lines
        assertEquals(2, lines.size)
        assertEquals(16, lines[1].end - lines[1].start)
    }

    @Test
    fun `una imagen en linea no deja pasar el texto a su lado`() {
        val layout = layoutOf(documentOf(picture(TextWrap.INLINE), p(letters)))
        assertEquals(20, layout.text().measured.lines[0].end)
    }

    @Test
    fun `una imagen a la derecha deja el hueco al final de la linea`() {
        val layout = layoutOf(documentOf(picture(TextWrap.SQUARE, Alignment.END), p(letters)))
        assertEquals(14, layout.text().measured.lines[0].end)
        assertEquals(400f + 40f, layout.image().bounds.right, 0.01f)
    }

    @Test
    fun `una imagen detras del texto no ocupa sitio`() {
        val layout = layoutOf(documentOf(picture(TextWrap.BEHIND), p(letters)))
        assertEquals(20, layout.text().measured.lines[0].end)
        assertEquals(layout.image().bounds.top, layout.text().bounds.top, 0.01f)
        val order = layout.pages[0].fragments.map { it::class }
        assertTrue(order.indexOf(ImageFragment::class) < order.indexOf(TextFragment::class))
    }

    @Test
    fun `una imagen delante del texto se dibuja la ultima`() {
        val layout = layoutOf(documentOf(picture(TextWrap.IN_FRONT), p(letters)))
        assertTrue(layout.pages[0].fragments.last() is ImageFragment)
        assertEquals(20, layout.text().measured.lines[0].end)
    }

    @Test
    fun `una imagen casi tan ancha como la columna no flota`() {
        val layout = layoutOf(documentOf(picture(TextWrap.SQUARE, width = 1900), p(letters)))
        assertEquals(20, layout.text().measured.lines[0].end)
    }
}

/** Posición libre de las imágenes detrás o delante del texto. */
class FreePositionTest {
    @Test
    fun `una imagen suelta se corre lo que se le pidio`() {
        val base = layoutOf(documentOf(Image("m", 500, 150, wrap = TextWrap.BEHIND), p("hola")))
        val moved = layoutOf(
            documentOf(Image("m", 500, 150, wrap = TextWrap.BEHIND, offsetX = 500, offsetY = 100), p("hola")),
        )
        val a = base.pages[0].fragments.filterIsInstance<ImageFragment>().single().bounds
        val b = moved.pages[0].fragments.filterIsInstance<ImageFragment>().single().bounds
        // 500 twips son 100 unidades de diseño.
        assertEquals(a.left + 100f, b.left, 0.01f)
        assertEquals(a.top + 20f, b.top, 0.01f)
    }

    @Test
    fun `una imagen en linea ignora el desplazamiento`() {
        val layout = layoutOf(documentOf(Image("m", 500, 150, offsetX = 500, offsetY = 500)))
        val a = layoutOf(documentOf(Image("m", 500, 150))).pages[0].fragments.filterIsInstance<ImageFragment>().single().bounds
        val b = layout.pages[0].fragments.filterIsInstance<ImageFragment>().single().bounds
        assertEquals(a.left, b.left, 0.01f)
        assertEquals(a.top, b.top, 0.01f)
    }
}
