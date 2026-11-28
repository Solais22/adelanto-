package com.adelanto.core.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import com.adelanto.core.designsystem.motion.ScrollHideTracker
import com.adelanto.core.designsystem.tokens.GlassTokens

/**
 * Visibilidad de las barras flotantes (barra inferior y mini barra): se ocultan al
 * desplazar hacia abajo, vuelven al subir y desaparecen mientras haya una hoja abierta.
 */
@Stable
class ChromeState internal constructor(private val tracker: ScrollHideTracker) {

    private var hiddenByScroll by mutableStateOf(false)
    private var overlays by mutableIntStateOf(0)

    val barsVisible: Boolean get() = !hiddenByScroll && overlays == 0

    /** Se conecta al contenedor de las pantallas con `Modifier.nestedScroll`. */
    val scrollConnection: NestedScrollConnection = object : NestedScrollConnection {
        override fun onPostScroll(
            consumed: Offset,
            available: Offset,
            source: NestedScrollSource,
        ): Offset {
            if (source == NestedScrollSource.UserInput) {
                hiddenByScroll = tracker.onScroll(consumed.y)
            }
            return Offset.Zero
        }
    }

    /** Vuelve a mostrar las barras, por ejemplo al cambiar de pantalla. */
    fun show() {
        tracker.reset()
        hiddenByScroll = false
    }

    internal fun addOverlay() {
        overlays++
    }

    internal fun removeOverlay() {
        overlays--
    }
}

@Composable
fun rememberChromeState(): ChromeState {
    val density = LocalDensity.current
    return remember(density) {
        with(density) {
            ChromeState(
                ScrollHideTracker(
                    hideDistance = GlassTokens.Scroll.HideDistance.toPx(),
                    showDistance = GlassTokens.Scroll.ShowDistance.toPx(),
                ),
            )
        }
    }
}

val LocalChromeState = staticCompositionLocalOf<ChromeState?> { null }

/** Espacio que las pantallas dejan libre al final para no quedar bajo las barras. */
val LocalBottomBarPadding = compositionLocalOf<Dp> { GlassTokens.Space.None }
