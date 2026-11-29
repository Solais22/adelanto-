package com.amaranto.core.designsystem.motion

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.tween
import androidx.compose.runtime.staticCompositionLocalOf
import com.amaranto.core.designsystem.theme.GlassSettings
import com.amaranto.core.designsystem.tokens.MotionTokens

/**
 * Dice si la transición en curso la dirige el gesto Atrás. Lo anota la navegación al elegir
 * la transición y lo lee quien anima algo dentro de ella.
 */
class BackGestureState {
    var seeking: Boolean = false
}

val LocalBackGesture = staticCompositionLocalOf { BackGestureState() }

/**
 * Animación para el gesto Atrás. El gesto recorre la transición según lo que avanza el dedo,
 * así que debe ser lineal: un resorte haría casi todo el camino en los primeros milímetros.
 * [from] es la fracción del recorrido en la que empieza a moverse.
 */
fun <T> GlassSettings.backGestureSpec(from: Float = 0f): TweenSpec<T> {
    val total = MotionMath.millis(MotionTokens.BackGestureMillis, speed)
    val delay = (total * from).toInt()
    return tween(durationMillis = total - delay, delayMillis = delay, easing = LinearEasing)
}
