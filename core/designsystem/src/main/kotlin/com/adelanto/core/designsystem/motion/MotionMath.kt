package com.adelanto.core.designsystem.motion

import com.adelanto.core.designsystem.tokens.MotionTokens

/** Ajuste de resortes y duraciones según el control "Velocidad de animación". */
object MotionMath {

    /** Convierte el porcentaje elegido (50–150) en un factor (0,5–1,5). */
    fun speedFactor(percent: Int): Float =
        percent.coerceIn(MotionTokens.SpeedMinPercent, MotionTokens.SpeedMaxPercent) / 100f

    /**
     * La duración de un resorte es proporcional a 1/√rigidez: para ir `speed` veces
     * más rápido sin cambiar su forma, la rigidez se multiplica por speed².
     */
    fun stiffness(base: Float, speed: Float): Float = base * speed * speed

    /** Duración de un fundido a la velocidad elegida. */
    fun millis(base: Int, speed: Float): Int = if (speed <= 0f) 0 else (base / speed).toInt()
}
