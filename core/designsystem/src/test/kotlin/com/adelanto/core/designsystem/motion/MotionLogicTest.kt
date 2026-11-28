package com.adelanto.core.designsystem.motion

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MotionLogicTest {

    @Test
    fun laVelocidadSeLimitaEntre50Y150() {
        assertEquals(0.5f, MotionMath.speedFactor(10))
        assertEquals(1f, MotionMath.speedFactor(100))
        assertEquals(1.5f, MotionMath.speedFactor(400))
    }

    @Test
    fun rigidezYDuracionSiguenLaVelocidad() {
        assertEquals(1600f, MotionMath.stiffness(400f, 2f))
        assertEquals(440, MotionMath.millis(220, 0.5f))
        assertEquals(0, MotionMath.millis(220, 0f))
    }

    @Test
    fun lasBarrasSeOcultanAlBajarYVuelvenAlSubir() {
        val tracker = ScrollHideTracker(hideDistance = 100f, showDistance = 40f)
        assertFalse(tracker.onScroll(-60f))
        assertTrue(tracker.onScroll(-60f))
        assertTrue(tracker.onScroll(30f))
        assertFalse(tracker.onScroll(20f))
    }

    @Test
    fun cambiarDeSentidoReiniciaLaCuenta() {
        val tracker = ScrollHideTracker(hideDistance = 100f, showDistance = 40f)
        tracker.onScroll(-90f)
        tracker.onScroll(5f)
        assertFalse(tracker.onScroll(-90f))
        assertFalse(tracker.onScroll(0f))
    }

    @Test
    fun reiniciarMuestraLasBarras() {
        val tracker = ScrollHideTracker(hideDistance = 10f, showDistance = 10f)
        tracker.onScroll(-20f)
        tracker.reset()
        assertFalse(tracker.hidden)
    }
}
