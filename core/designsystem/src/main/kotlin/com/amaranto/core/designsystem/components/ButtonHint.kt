package com.amaranto.core.designsystem.components

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import com.amaranto.core.designsystem.glass.GlassElevation
import com.amaranto.core.designsystem.glass.glass
import com.amaranto.core.designsystem.theme.LocalGlassPalette
import com.amaranto.core.designsystem.tokens.GlassTokens
import com.amaranto.core.designsystem.tokens.MotionTokens
import kotlinx.coroutines.delay

/** Si se está enseñando el cuadrito con el nombre de un botón. */
@Stable
class HintState {
    var visible by mutableStateOf(false)
        private set

    fun show() {
        visible = true
    }

    fun hide() {
        visible = false
    }
}

@Composable
fun rememberHintState(): HintState = remember { HintState() }

/**
 * Los botones apagados no reciben pulsaciones, pero también hay que poder saber cómo se
 * llaman: este modificador atiende su pulsación larga. En los encendidos no hace nada; allí
 * la pulsación larga la recoge el propio botón.
 */
@Suppress("ComposableModifierFactory")
@Composable
fun Modifier.hintWhenDisabled(enabled: Boolean, state: HintState): Modifier {
    if (enabled) return this
    val haptics = LocalHapticFeedback.current
    return pointerInput(state) {
        detectTapGestures(
            onLongPress = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                state.show()
            },
        )
    }
}

/** Coloca el cuadrito centrado sobre su botón; si arriba no cabe, debajo. */
private class AboveAnchor(private val gap: Int) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val centered = anchorBounds.left + (anchorBounds.width - popupContentSize.width) / 2
        val x = centered.coerceIn(0, maxOf(0, windowSize.width - popupContentSize.width))
        val above = anchorBounds.top - popupContentSize.height - gap
        val y = if (above >= 0) above else anchorBounds.bottom + gap
        return IntOffset(x, y)
    }
}

/**
 * El cuadrito con el nombre de un botón, como la ayuda que sale en la computadora al dejar el
 * ratón encima. Se pone dentro de la caja del botón, aparece al mantenerlo presionado y se
 * retira solo. No quita el foco, así que el teclado sigue abierto.
 */
@Composable
fun ButtonHint(text: String, state: HintState) {
    if (!state.visible) return
    LaunchedEffect(state) {
        delay(MotionTokens.HintMillis.toLong())
        state.hide()
    }
    val gap = with(LocalDensity.current) { GlassTokens.Space.Xs.roundToPx() }
    val position = remember(gap) { AboveAnchor(gap) }
    val palette = LocalGlassPalette.current
    Popup(popupPositionProvider = position) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = palette.content,
            textAlign = TextAlign.Center,
            modifier = Modifier
                // Los lectores de pantalla ya dicen el nombre del botón.
                .clearAndSetSemantics { }
                .padding(GlassTokens.Space.Xs)
                .glass(
                    shape = CircleShape,
                    elevation = GlassElevation.Card,
                    tint = palette.sheet.copy(alpha = GlassTokens.Alpha.SheetTint),
                )
                .padding(horizontal = GlassTokens.Space.M, vertical = GlassTokens.Space.S),
        )
    }
}
