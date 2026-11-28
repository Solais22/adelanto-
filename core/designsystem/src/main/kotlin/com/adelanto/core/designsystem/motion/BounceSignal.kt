package com.adelanto.core.designsystem.motion

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Intensidad del rebote en curso (0–1). Las superficies de vidrio la leen solo al
 * dibujar, para avivar su borde sin recomponer.
 */
@Stable
class BounceSignal {
    var intensity: Float by mutableFloatStateOf(0f)
}

val LocalBounceSignal = staticCompositionLocalOf { BounceSignal() }
