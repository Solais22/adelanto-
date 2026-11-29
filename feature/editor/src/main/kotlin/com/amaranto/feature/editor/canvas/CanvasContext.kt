package com.amaranto.feature.editor.canvas

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import com.amaranto.core.engine.input.EditorSession
import com.amaranto.core.layout.DocumentLayout
import com.amaranto.core.layout.LayoutUnits
import com.amaranto.core.layout.TextFragment
import com.amaranto.core.layout.TextRole
import com.amaranto.core.model.position.DocPosition
import com.amaranto.core.model.position.Selection
import com.amaranto.feature.editor.input.InputController

enum class Handle { START, END, CARET }

/** Dónde está un asa en la pantalla y los extremos del cursor al que va unida. */
data class HandlePlace(val handle: Handle, val center: Offset, val caretTop: Offset, val caretBottom: Offset) {
    val caretMiddle: Offset get() = (caretTop + caretBottom) / 2f
}

/** Un asa que se está arrastrando. */
class HandleDrag(
    val handle: Handle,
    /** El otro extremo de la selección, que no se mueve; null al mover solo el cursor. */
    val fixed: DocPosition?,
    /** Distancia del dedo al cursor al tocar: evita que la selección salte al empezar. */
    val grab: Offset,
    var pointer: Offset,
) {
    var moved = false
}

/** Lo que se muestra sobre la hoja además del texto. */
@Stable
class CanvasState {
    var menuVisible by mutableStateOf(false)

    /** Muestra un asa bajo el cursor, tras colocarlo con un toque. */
    var caretHandle by mutableStateOf(false)

    /** Punto que amplía la lupa; [Offset.Unspecified] la oculta. */
    var magnifier by mutableStateOf(Offset.Unspecified)

    var drag by mutableStateOf<HandleDrag?>(null)
}

/** Reúne lo que necesitan los gestos y el dibujo de la hoja. */
class CanvasContext(
    val session: EditorSession,
    val input: InputController,
    val viewport: ViewportState,
    val ui: CanvasState,
    /** La paginación más reciente. */
    val layout: () -> DocumentLayout?,
) {
    /** Posición del texto más cercana a un punto de la pantalla. */
    fun positionAt(screen: Offset): DocPosition? {
        val current = layout() ?: return null
        if (!viewport.ready) return null
        val point = viewport.toPage(screen)
        return current.positionAt(point.page, point.x, point.y)
    }

    /** Si el punto cae sobre un párrafo (y no en un margen o entre hojas). */
    fun isOnText(screen: Offset): Boolean {
        val current = layout() ?: return false
        if (!viewport.ready) return false
        val point = viewport.toPage(screen)
        val page = current.pages.getOrNull(point.page) ?: return false
        val slack = LayoutUnits.fromTwips(100)
        return page.fragments.any {
            it is TextFragment && it.role == TextRole.BODY &&
                point.x >= it.bounds.left - slack && point.x <= it.bounds.right + slack &&
                point.y >= it.bounds.top - slack && point.y <= it.bounds.bottom + slack
        }
    }

    /** Rectángulo del cursor en la pantalla, como par (arriba, abajo). */
    fun caretOnScreen(position: DocPosition): Pair<Offset, Offset>? {
        val current = layout() ?: return null
        val box = current.caret(position) ?: return null
        if (!viewport.ready || box.page >= viewport.stack.count) return null
        return viewport.toScreen(box.page, box.x, box.top) to viewport.toScreen(box.page, box.x, box.bottom)
    }

    /**
     * Asas visibles, con la del final primero porque gana si se superponen. Como en el diseño
     * de referencia, la del final va encima de la línea y las demás debajo.
     */
    fun handles(radius: Float): List<HandlePlace> {
        val selection = session.state.selection
        val wanted = when {
            !selection.isCollapsed -> listOf(Handle.END to selection.end, Handle.START to selection.start)
            ui.caretHandle -> listOf(Handle.CARET to selection.focus)
            else -> emptyList()
        }
        return wanted.mapNotNull { (handle, position) ->
            val (top, bottom) = caretOnScreen(position) ?: return@mapNotNull null
            val center = if (handle == Handle.END) top - Offset(0f, radius) else bottom + Offset(0f, radius)
            HandlePlace(handle, center, top, bottom)
        }
    }

    /** Mueve la selección hasta donde lleva el dedo que arrastra un asa. */
    fun applyDrag(drag: HandleDrag) {
        val position = positionAt(drag.pointer - drag.grab) ?: return
        val fixed = drag.fixed
        when {
            fixed == null -> session.select(Selection(position))
            // Las asas no se pueden juntar: la selección nunca queda vacía.
            position != fixed -> session.select(Selection(fixed, position))
        }
        magnify(position)
    }

    fun magnify(position: DocPosition) {
        val (top, bottom) = caretOnScreen(position) ?: return
        ui.magnifier = Offset(bottom.x, (top.y + bottom.y) / 2)
    }
}
