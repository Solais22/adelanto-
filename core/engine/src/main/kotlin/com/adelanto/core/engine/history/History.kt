package com.adelanto.core.engine.history

import com.adelanto.core.engine.command.Grouping
import com.adelanto.core.model.Document
import com.adelanto.core.model.position.Selection

data class Snapshot(val document: Document, val selection: Selection)

/**
 * Pilas de deshacer y rehacer. Escribir de corrido en una palabra es un solo paso; una pausa
 * mayor que [pauseMillis] o un cambio de selección cierra el grupo.
 */
class History(
    private val maxSteps: Int = 200,
    private val pauseMillis: Long = 1000,
    /** Milisegundos de un reloj monótono: no salta si se cambia la hora del dispositivo. */
    private val clock: () -> Long = { System.nanoTime() / 1_000_000 },
) {
    private class Entry(val before: Snapshot, var after: Snapshot, var grouping: Grouping, var time: Long)

    private val undoStack = ArrayDeque<Entry>()
    private val redoStack = ArrayDeque<Entry>()
    private var open = false

    val canUndo: Boolean get() = undoStack.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()
    val undoDepth: Int get() = undoStack.size

    fun record(before: Snapshot, after: Snapshot, grouping: Grouping) {
        val now = clock()
        redoStack.clear()
        val last = undoStack.lastOrNull()
        if (open && last != null && accepts(last, before, grouping, now)) {
            last.after = after
            last.grouping = grouping
            last.time = now
        } else {
            undoStack.addLast(Entry(before, after, grouping, now))
            while (undoStack.size > maxSteps) undoStack.removeFirst()
        }
        open = grouping != Grouping.None
    }

    private fun accepts(last: Entry, before: Snapshot, grouping: Grouping, now: Long): Boolean {
        if (now - last.time > pauseMillis) return false
        if (before.document !== last.after.document || before.selection != last.after.selection) return false
        return when (val previous = last.grouping) {
            is Grouping.Typing -> grouping is Grouping.Typing && !startsWord(previous.text, grouping.text)
            Grouping.Deleting -> grouping == Grouping.Deleting
            Grouping.None -> false
        }
    }

    private fun startsWord(previous: String, next: String): Boolean =
        previous.isNotEmpty() && next.isNotEmpty() &&
            previous.last().isWhitespace() && !next.first().isWhitespace()

    fun closeGroup() {
        open = false
    }

    /** Estado al que volver, o null si no hay nada que deshacer. */
    fun undo(): Snapshot? {
        val entry = undoStack.removeLastOrNull() ?: return null
        redoStack.addLast(entry)
        open = false
        return entry.before
    }

    fun redo(): Snapshot? {
        val entry = redoStack.removeLastOrNull() ?: return null
        undoStack.addLast(entry)
        open = false
        return entry.after
    }

    fun clear() {
        undoStack.clear()
        redoStack.clear()
        open = false
    }
}
