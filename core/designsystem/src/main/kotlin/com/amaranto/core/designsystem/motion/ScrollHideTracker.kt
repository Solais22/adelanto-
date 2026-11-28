package com.amaranto.core.designsystem.motion

/**
 * Decide cuándo ocultar las barras flotantes: se acumula el desplazamiento en una
 * misma dirección y al superar el umbral cambia el estado. Lógica pura.
 */
class ScrollHideTracker(
    private val hideDistance: Float,
    private val showDistance: Float,
) {
    var hidden: Boolean = false
        private set

    private var travelled = 0f

    /** [delta] negativo = el contenido sube (se avanza en la lista). */
    fun onScroll(delta: Float): Boolean {
        if (delta == 0f) return hidden
        if ((delta < 0f) != (travelled < 0f)) travelled = 0f
        travelled += delta
        if (travelled <= -hideDistance) hidden = true
        if (travelled >= showDistance) hidden = false
        return hidden
    }

    fun reset() {
        hidden = false
        travelled = 0f
    }
}
