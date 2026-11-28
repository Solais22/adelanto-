package com.amaranto.core.designsystem.motion

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import com.amaranto.core.designsystem.theme.GlassSettings
import com.amaranto.core.designsystem.tokens.MotionTokens

/** Resorte para movimiento, ajustado a la velocidad elegida. */
fun <T> GlassSettings.motionSpring(
    damping: Float = MotionTokens.GeneralDamping,
    stiffness: Float = MotionTokens.StiffnessMediumLow,
    visibilityThreshold: T? = null,
): FiniteAnimationSpec<T> = if (animationsRemoved) {
    snap()
} else {
    spring(
        dampingRatio = damping,
        stiffness = MotionMath.stiffness(stiffness, speed),
        visibilityThreshold = visibilityThreshold,
    )
}

/** Tween reservado para fundidos. */
fun <T> GlassSettings.fadeSpec(delayMillis: Int = 0): FiniteAnimationSpec<T> = if (animationsRemoved) {
    snap()
} else {
    tween(
        durationMillis = MotionMath.millis(MotionTokens.FadeMillis, speed),
        delayMillis = MotionMath.millis(delayMillis, speed),
    )
}
