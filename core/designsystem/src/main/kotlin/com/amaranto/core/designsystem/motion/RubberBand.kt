package com.amaranto.core.designsystem.motion

import com.amaranto.core.designsystem.tokens.MotionTokens
import kotlin.math.abs
import kotlin.math.sign

/**
 * Banda elástica de la Parte 1:
 * desplazamiento = dim × (1 − 1 / (arrastre × c / dim + 1)).
 * Son funciones puras para poder probarlas sin emulador.
 */
object RubberBand {

    private const val MaxFraction = 0.999f

    /** Desplazamiento visible para un arrastre acumulado [drag] sobre un contenedor de tamaño [dimension]. */
    fun displacement(
        drag: Float,
        dimension: Float,
        coefficient: Float = MotionTokens.RubberBandCoefficient,
    ): Float {
        if (dimension <= 0f || drag == 0f) return 0f
        val distance = abs(drag)
        return sign(drag) * dimension * (1f - 1f / (distance * coefficient / dimension + 1f))
    }

    /** Inversa de [displacement]: permite retomar el arrastre a mitad de un resorte. */
    fun drag(
        displacement: Float,
        dimension: Float,
        coefficient: Float = MotionTokens.RubberBandCoefficient,
    ): Float {
        if (dimension <= 0f || displacement == 0f) return 0f
        val distance = abs(displacement).coerceAtMost(dimension * MaxFraction)
        return sign(displacement) * distance * dimension / ((dimension - distance) * coefficient)
    }

    /** Cuánto se mueve la superficie por cada píxel de dedo en la posición actual. */
    fun slope(
        displacement: Float,
        dimension: Float,
        coefficient: Float = MotionTokens.RubberBandCoefficient,
    ): Float {
        if (dimension <= 0f) return 0f
        val remaining = 1f - abs(displacement).coerceAtMost(dimension) / dimension
        return coefficient * remaining * remaining
    }

    /**
     * Aplica [delta] a un eje que ya está estirado. Devuelve el nuevo desplazamiento
     * y la parte de [delta] que se gastó en regresar hacia el borde.
     */
    fun release(displacement: Float, delta: Float, dimension: Float): AxisStep {
        if (displacement == 0f || delta == 0f || sign(delta) == sign(displacement)) {
            return AxisStep(displacement, 0f)
        }
        val currentDrag = drag(displacement, dimension)
        return if (abs(delta) < abs(currentDrag)) {
            AxisStep(displacement(currentDrag + delta, dimension), delta)
        } else {
            AxisStep(0f, -currentDrag)
        }
    }

    /** Estira un eje con el sobrante [delta] que el contenido no pudo desplazar. */
    fun pull(displacement: Float, delta: Float, dimension: Float): Float {
        if (delta == 0f) return displacement
        return displacement(drag(displacement, dimension) + delta, dimension)
    }

    data class AxisStep(val displacement: Float, val consumed: Float)
}
