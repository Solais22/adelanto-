package com.amaranto.core.designsystem.motion

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val Height = 2000f
private const val Tolerance = 0.5f

class RubberBandTest {

    @Test
    fun formulaDeLaParte1() {
        // dim × (1 − 1 / (arrastre × 0,55 / dim + 1))
        val expected = Height * (1f - 1f / (500f * 0.55f / Height + 1f))
        assertEquals(expected, RubberBand.displacement(500f, Height), 0.001f)
    }

    @Test
    fun sinArrastreOSinTamanoNoHayDesplazamiento() {
        assertEquals(0f, RubberBand.displacement(0f, Height))
        assertEquals(0f, RubberBand.displacement(100f, 0f))
        assertEquals(0f, RubberBand.drag(100f, 0f))
        assertEquals(0f, RubberBand.slope(100f, 0f))
    }

    @Test
    fun esSimetricaYNuncaSuperaElContenedor() {
        assertEquals(-RubberBand.displacement(300f, Height), RubberBand.displacement(-300f, Height))
        assertTrue(RubberBand.displacement(1_000_000f, Height) < Height)
    }

    @Test
    fun laResistenciaCreceConElArrastre() {
        val first = RubberBand.displacement(100f, Height)
        val second = RubberBand.displacement(200f, Height) - first
        assertTrue(second < first)
        assertTrue(RubberBand.slope(500f, Height) < RubberBand.slope(0f, Height))
    }

    @Test
    fun dragEsLaInversa() {
        val displacement = RubberBand.displacement(-750f, Height)
        assertEquals(-750f, RubberBand.drag(displacement, Height), Tolerance)
    }

    @Test
    fun tirarEnDosPasosEquivaleAUno() {
        val inTwo = RubberBand.pull(RubberBand.pull(0f, 100f, Height), 150f, Height)
        assertEquals(RubberBand.displacement(250f, Height), inTwo, Tolerance)
        assertEquals(inTwo, RubberBand.pull(inTwo, 0f, Height))
    }

    @Test
    fun regresarParcialmenteGastaTodoElMovimiento() {
        val stretched = RubberBand.displacement(300f, Height)
        val step = RubberBand.release(stretched, -100f, Height)
        assertEquals(-100f, step.consumed)
        assertEquals(RubberBand.displacement(200f, Height), step.displacement, Tolerance)
    }

    @Test
    fun alPasarDelBordeDevuelveElSobrante() {
        val stretched = RubberBand.displacement(300f, Height)
        val step = RubberBand.release(stretched, -500f, Height)
        assertEquals(0f, step.displacement)
        assertTrue(abs(step.consumed + 300f) < Tolerance)
    }

    @Test
    fun seguirEnElMismoSentidoNoLoGastaElRegreso() {
        assertEquals(0f, RubberBand.release(50f, 10f, Height).consumed)
        assertEquals(0f, RubberBand.release(0f, 10f, Height).consumed)
    }
}
