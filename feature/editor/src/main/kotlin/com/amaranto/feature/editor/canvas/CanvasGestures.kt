package com.amaranto.feature.editor.canvas

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import com.amaranto.core.designsystem.tokens.GlassTokens
import com.amaranto.core.model.position.Selection

private enum class Decision { TAP, MOVE, CANCEL }

/** Cuenta los toques seguidos en el mismo sitio. */
private class TapCounter {
    private var time = 0L
    private var position = Offset.Zero
    private var count = 0

    fun register(down: PointerInputChange, timeout: Long, slop: Float): Int {
        val follows = count > 0 && down.uptimeMillis - time <= timeout &&
            (down.position - position).getDistance() <= slop
        count = if (follows) count % 3 + 1 else 1
        return count
    }

    fun finish(up: Long, at: Offset) {
        time = up
        position = at
    }

    fun reset() {
        count = 0
    }
}

/**
 * Gestos de la hoja: tocar (una, dos o tres veces), mantener presionado, arrastrar asas,
 * desplazar y pellizcar.
 *
 * [onLongPress] avisa para que el teléfono vibre.
 */
suspend fun PointerInputScope.documentGestures(context: CanvasContext, onLongPress: () -> Unit) {
    val taps = TapCounter()
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        down.consume()
        val viewport = context.viewport
        val wasMoving = viewport.stop()
        val handleTouch = GlassTokens.Editor.HandleTouch.toPx()
        val handle = context.handles(GlassTokens.Editor.HandleRadius.toPx())
            .firstOrNull { (it.center - down.position).getDistance() <= handleTouch }
        if (handle != null) {
            taps.reset()
            dragHandle(context, down, handle)
            if (wasMoving) settle(viewport)
            return@awaitEachGesture
        }

        var released = down
        // withTimeoutOrNull devuelve null cuando se agota el tiempo: es una pulsación larga.
        val decision = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
            var result: Decision? = null
            while (result == null) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == down.id }
                result = when {
                    event.changes.count { it.pressed } > 1 -> Decision.MOVE
                    change == null || change.isConsumed -> Decision.CANCEL
                    change.changedToUp() -> {
                        released = change
                        change.consume()
                        Decision.TAP
                    }
                    (change.position - down.position).getDistance() > viewConfiguration.touchSlop -> Decision.MOVE
                    else -> null
                }
            }
            result
        }

        when (decision) {
            Decision.TAP -> if (wasMoving) {
                // El toque solo sirvió para frenar la hoja.
                taps.reset()
                settle(viewport)
            } else {
                val count = taps.register(
                    down,
                    viewConfiguration.doubleTapTimeoutMillis,
                    GlassTokens.Editor.MultiTapSlop.toPx(),
                )
                taps.finish(released.uptimeMillis, down.position)
                if (tap(context, down.position, count)) taps.reset()
            }
            Decision.MOVE -> {
                taps.reset()
                moveSheet(context, down)
            }
            null -> {
                taps.reset()
                onLongPress()
                longPress(context, down)
                if (wasMoving) settle(viewport)
            }
            Decision.CANCEL -> if (wasMoving) settle(viewport)
        }
    }
}

/** Devuelve a su sitio una hoja que se detuvo fuera de los límites. */
private fun settle(viewport: ViewportState) {
    viewport.beginGesture()
    viewport.endGesture(Offset.Zero)
}

/** Devuelve true si la serie de toques termina aquí. */
private fun tap(context: CanvasContext, at: Offset, count: Int): Boolean {
    val ui = context.ui
    if (count == 2 && !context.isOnText(at)) {
        ui.menuVisible = false
        context.viewport.toggleZoom(at)
        return true
    }
    val position = context.positionAt(at) ?: return true
    val selection = context.session.state.selection
    if (count == 1 && selection.isCollapsed && selection.focus == position && ui.caretHandle) {
        // Tocar donde ya está el cursor abre o cierra el menú.
        ui.menuVisible = !ui.menuVisible
    } else {
        context.session.tap(position, count)
        ui.menuVisible = count > 1
        ui.caretHandle = count == 1
    }
    context.input.showKeyboard()
    return false
}

private suspend fun AwaitPointerEventScope.moveSheet(context: CanvasContext, down: PointerInputChange) {
    val viewport = context.viewport
    context.ui.menuVisible = false
    val tracker = VelocityTracker()
    tracker.addPointerInputChange(down)
    var fingers = 1
    viewport.beginGesture()
    var completed = false
    try {
        while (true) {
            val event = awaitPointerEvent()
            val pressed = event.changes.filter { it.pressed }
            if (pressed.isEmpty()) break
            if (pressed.size >= 2) {
                viewport.pinch(
                    event.calculateZoom(),
                    event.calculateCentroid(useCurrent = true),
                    event.calculatePan(),
                )
                tracker.resetTracking()
            } else {
                if (fingers != 1) tracker.resetTracking()
                viewport.drag(event.calculatePan())
                tracker.addPointerInputChange(pressed.first())
            }
            fingers = pressed.size
            event.changes.forEach { it.consume() }
        }
        completed = true
    } finally {
        val velocity = if (completed && fingers == 1) {
            val measured = tracker.calculateVelocity()
            Offset(measured.x, measured.y)
        } else {
            Offset.Zero
        }
        viewport.endGesture(velocity)
    }
}

/** Selecciona la palabra bajo el dedo; si se arrastra, la selección se extiende. */
private suspend fun AwaitPointerEventScope.longPress(context: CanvasContext, down: PointerInputChange) {
    val ui = context.ui
    val session = context.session
    ui.menuVisible = false
    ui.caretHandle = false
    context.input.focus()
    val position = context.positionAt(down.position) ?: return
    val selection = session.state.selection
    val inside = !selection.isCollapsed && position >= selection.start && position <= selection.end
    if (!inside) session.tap(position, if (context.isOnText(down.position)) 2 else 1)
    val base = session.state.selection
    var extending = false
    try {
        while (true) {
            val event = awaitPointerEvent()
            val change = event.changes.firstOrNull { it.id == down.id } ?: break
            change.consume()
            if (!change.pressed) break
            if ((change.position - down.position).getDistance() > viewConfiguration.touchSlop) extending = true
            if (!extending) continue
            val target = context.positionAt(change.position) ?: continue
            session.select(
                when {
                    target < base.start -> Selection(base.end, target)
                    target > base.end -> Selection(base.start, target)
                    else -> base
                },
            )
            context.magnify(target)
        }
    } finally {
        ui.magnifier = Offset.Unspecified
    }
    ui.menuVisible = true
}

private suspend fun AwaitPointerEventScope.dragHandle(
    context: CanvasContext,
    down: PointerInputChange,
    place: HandlePlace,
) {
    val ui = context.ui
    val selection = context.session.state.selection
    val fixed = when (place.handle) {
        Handle.START -> selection.end
        Handle.END -> selection.start
        Handle.CARET -> null
    }
    val drag = HandleDrag(place.handle, fixed, down.position - place.caretMiddle, down.position)
    val menuWasVisible = ui.menuVisible
    ui.menuVisible = false
    ui.drag = drag
    try {
        while (true) {
            val event = awaitPointerEvent()
            val change = event.changes.firstOrNull { it.id == down.id } ?: break
            change.consume()
            if (!change.pressed) break
            if ((change.position - down.position).getDistance() > viewConfiguration.touchSlop) drag.moved = true
            if (!drag.moved) continue
            drag.pointer = change.position
            context.applyDrag(drag)
        }
    } finally {
        ui.drag = null
        ui.magnifier = Offset.Unspecified
    }
    // Tocar el asa del cursor sin moverla abre o cierra el menú.
    ui.menuVisible = if (!drag.moved && place.handle == Handle.CARET) !menuWasVisible else true
}
