package com.amaranto.core.layout

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ViewportMathTest {

    private val stack = PageStack(layoutOf(documentOf(*Array(10) { p("línea $it") })).pages)

    @Test
    fun `las paginas se apilan con un hueco`() {
        assertEquals(5, stack.count)
        assertEquals(480f, stack.width)
        assertEquals(580f + 48f, stack.top(1))
        assertEquals(5 * 580f + 4 * 48f, stack.height)
    }

    @Test
    fun `solo se dibujan las paginas visibles y sus vecinas`() {
        assertEquals(0, stack.pageAt(-50f))
        assertEquals(0, stack.pageAt(600f))
        assertEquals(1, stack.pageAt(610f))
        assertEquals(4, stack.pageAt(99_999f))
        assertEquals(0..2, stack.visiblePages(700f, 900f))
        assertEquals(0..1, stack.visiblePages(0f, 100f))
        assertEquals(IntRange.EMPTY, PageStack(emptyList()).visiblePages(0f, 10f))
    }

    @Test
    fun `ajustar al ancho llena la pantalla`() {
        // 612 pt de hoja carta en 360 dp de ancho con 8 de margen.
        val fit = ViewportMath.fitZoom(1080f, 2448f, density = 3f, padding = 24f)
        assertEquals(1080f - 48f, 2448f * ViewportMath.scale(fit, 3f), 0.01f)
        assertEquals(0.25f, ViewportMath.minZoom(fit))
        assertEquals(0.2f, ViewportMath.minZoom(0.2f))
    }

    @Test
    fun `mas alla de los limites el zoom ofrece resistencia`() {
        assertEquals(1.5f, ViewportMath.rubberZoom(1.5f, 0.5f, 3f))
        val over = ViewportMath.rubberZoom(6f, 0.5f, 3f)
        assertTrue(over > 3f && over < 3f * 1.35f)
        val under = ViewportMath.rubberZoom(0.1f, 0.5f, 3f)
        assertTrue(under < 0.5f && under > 0.5f / 1.35f)
    }

    @Test
    fun `el desplazamiento se limita o se centra`() {
        assertEquals(40f..40f, ViewportMath.offsetRange(100f, 180f, 10f, 10f, center = true))
        assertEquals(10f..10f, ViewportMath.offsetRange(100f, 180f, 10f, 10f, center = false))
        assertEquals(-330f..10f, ViewportMath.offsetRange(500f, 180f, 10f, 10f, center = true))
    }

    @Test
    fun `el zoom deja quieto el punto pellizcado`() {
        val offset = ViewportMath.zoomOffset(offset = -100f, focus = 50f, from = 1f, to = 2f)
        // El punto del documento que estaba en 50 (150 unidades) sigue en 50.
        assertEquals(50f, offset + 150f * 2f)
        assertEquals(-100f, ViewportMath.zoomOffset(-100f, 50f, 0f, 2f))
    }

    @Test
    fun `el cursor se trae a la vista`() {
        assertEquals(0f, ViewportMath.reveal(0f, 100f, 120f, 500f, 20f))
        assertEquals(-40f, ViewportMath.reveal(0f, 500f, 520f, 500f, 20f))
        assertEquals(30f, ViewportMath.reveal(0f, -10f, 10f, 500f, 20f))
        assertEquals(-80f, ViewportMath.reveal(0f, 100f, 900f, 500f, 20f))
    }

    @Test
    fun `soltar cerca del ajuste deja la hoja ajustada`() {
        assertEquals(0.64f, ViewportMath.snapZoom(0.66f, 0.64f))
        assertEquals(0.64f, ViewportMath.snapZoom(0.60f, 0.64f))
        assertEquals(0.8f, ViewportMath.snapZoom(0.8f, 0.64f))
        assertEquals(0.4f, ViewportMath.snapZoom(0.4f, 0.64f))
    }

    @Test
    fun `el porcentaje de zoom no cuenta la goma`() {
        assertEquals(120, ViewportMath.percent(1.2f, 0.5f))
        assertEquals(63, ViewportMath.percent(0.6288f, 0.5f))
        assertEquals(500, ViewportMath.percent(5.4f, 0.5f))
        assertEquals(50, ViewportMath.percent(0.4f, 0.5f))
    }

    @Test
    fun `los botones de zoom recorren los pasos sin salirse del rango`() {
        assertEquals(110, ViewportMath.step(100, 1))
        assertEquals(90, ViewportMath.step(100, -1))
        // Desde un valor intermedio se va al paso vecino, no se salta uno.
        assertEquals(67, ViewportMath.step(63, 1))
        assertEquals(50, ViewportMath.step(63, -1))
        assertEquals(500, ViewportMath.step(500, 1))
        assertEquals(25, ViewportMath.step(25, -1))
    }

    @Test
    fun `el deslizador de zoom va de 25 a 500 y vuelve al mismo valor`() {
        assertEquals(0f, ViewportMath.sliderFraction(25))
        assertEquals(1f, ViewportMath.sliderFraction(500))
        assertEquals(25, ViewportMath.sliderPercent(-1f))
        assertEquals(500, ViewportMath.sliderPercent(2f))
        assertTrue(ViewportMath.sliderFraction(100) in 0.4f..0.55f)
        for (percent in 25..500) {
            assertEquals(percent, ViewportMath.sliderPercent(ViewportMath.sliderFraction(percent)))
        }
    }
}
