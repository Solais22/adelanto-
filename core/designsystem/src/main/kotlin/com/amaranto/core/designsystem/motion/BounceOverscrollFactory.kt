package com.amaranto.core.designsystem.motion

import androidx.compose.foundation.OverscrollEffect
import androidx.compose.foundation.OverscrollFactory

/** Al ser `data class`, cambiar la velocidad recrea los efectos y nada más. */
data class BounceOverscrollFactory(
    private val speed: Float,
    private val signal: BounceSignal,
) : OverscrollFactory {
    override fun createOverscrollEffect(): OverscrollEffect = BounceOverscrollEffect(speed, signal)
}
