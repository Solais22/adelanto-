package com.amaranto.core.designsystem.motion

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import com.amaranto.core.designsystem.theme.LocalGlassSettings

/** Los rellena la navegación; nulos en vistas previas o fuera de ella. */
val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }
val LocalScreenVisibilityScope = compositionLocalOf<AnimatedVisibilityScope?> { null }

/** Clave compartida entre el elemento pulsado en una lista y el editor. */
fun documentSharedKey(origin: String, documentId: String): String = "$origin/$documentId"

/** Transición de elemento compartido de una fila o miniatura hacia el editor. */
@Suppress("ComposableModifierFactory")
@Composable
fun Modifier.sharedDocument(key: String): Modifier {
    val settings = LocalGlassSettings.current
    val shared = LocalSharedTransitionScope.current
    val visibility = LocalScreenVisibilityScope.current
    val backGesture = LocalBackGesture.current
    if (shared == null || visibility == null || settings.animationsRemoved) return this

    return with(shared) {
        this@sharedDocument.sharedBounds(
            sharedContentState = rememberSharedContentState(key),
            animatedVisibilityScope = visibility,
            // Ningún fundido dura más que el recorrido del gesto Atrás: si lo hiciera,
            // el resto de la transición dejaría de seguir al dedo en proporción.
            enter = fadeIn(settings.backGestureSpec()),
            exit = fadeOut(settings.backGestureSpec()),
            boundsTransform = BoundsTransform { _, _ ->
                if (backGesture.seeking) {
                    settings.backGestureSpec()
                } else {
                    settings.motionSpring(visibilityThreshold = Rect.VisibilityThreshold)
                }
            },
        )
    }
}
