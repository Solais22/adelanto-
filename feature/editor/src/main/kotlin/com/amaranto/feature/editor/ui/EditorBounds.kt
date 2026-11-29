package com.amaranto.feature.editor.ui

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.toSize

/** Dónde queda la hoja dentro de la pantalla del editor, para colocar el menú flotante. */
@Stable
class EditorBounds {
    private var root by mutableStateOf(Offset.Zero)
    private var canvas by mutableStateOf(Rect.Zero)

    val rootModifier: Modifier = Modifier.onGloballyPositioned { root = it.positionInWindow() }

    val canvasModifier: Modifier = Modifier.onGloballyPositioned {
        canvas = it.size.toSize().toRect().translate(it.positionInWindow())
    }

    /** Rectángulo de la hoja en coordenadas de la pantalla del editor. */
    fun canvasInRoot(): Rect = canvas.translate(-root.x, -root.y)
}
