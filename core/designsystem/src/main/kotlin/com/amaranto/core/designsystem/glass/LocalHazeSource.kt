package com.amaranto.core.designsystem.glass

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

/** Contenido que las superficies flotantes pueden desenfocar. Nulo = sin desenfoque. */
internal val LocalHazeSource = compositionLocalOf<HazeState?> { null }

/** Identifica una zona de contenido que luego se verá difuminada bajo las barras. */
class BackdropState internal constructor(internal val haze: HazeState)

@Composable
fun rememberBackdropState(): BackdropState {
    val haze = rememberHazeState()
    return remember(haze) { BackdropState(haze) }
}

/** Marca el contenido que queda detrás de las superficies flotantes. */
fun Modifier.backdropSource(state: BackdropState): Modifier = hazeSource(state.haze)

/**
 * Las superficies flotantes dentro de [content] desenfocan [state].
 * [content] nunca debe estar dentro del propio origen: se produciría recursión.
 */
@Composable
fun BackdropConsumer(state: BackdropState, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalHazeSource provides state.haze, content = content)
}
