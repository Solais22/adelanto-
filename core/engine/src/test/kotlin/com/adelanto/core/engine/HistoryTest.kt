package com.adelanto.core.engine

import com.adelanto.core.engine.command.CommandArgs
import com.adelanto.core.engine.command.Grouping
import com.adelanto.core.engine.history.History
import com.adelanto.core.engine.history.Snapshot
import com.adelanto.core.model.Document
import com.adelanto.core.model.position.Selection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HistoryTest {
    @Test
    fun `escribir una palabra es un solo paso`() {
        val editor = editor("")
        editor.typeText("hola")
        assertEquals(1, editor.undoDepth)
        assertTrue(editor.execute("edit.undo"))
        assertEquals(listOf(""), editor.texts)
        assertTrue(editor.execute("edit.redo"))
        assertEquals(listOf("hola"), editor.texts)
        assertEquals(at(0, 4), editor.cursor)
    }

    @Test
    fun `cada palabra nueva abre un grupo`() {
        val editor = editor("")
        editor.typeText("hola mundo")
        assertEquals(2, editor.undoDepth)
        editor.execute("edit.undo")
        assertEquals(listOf("hola "), editor.texts)
    }

    @Test
    fun `una pausa mayor de un segundo cierra el grupo`() {
        val clock = FakeClock()
        val editor = editor("", clock = clock)
        editor.typeText("ho")
        clock.advance(1000)
        editor.typeText("l")
        assertEquals(1, editor.undoDepth)
        clock.advance(1001)
        editor.typeText("a")
        assertEquals(2, editor.undoDepth)
        editor.execute("edit.undo")
        assertEquals(listOf("hol"), editor.texts)
    }

    @Test
    fun `cambiar la seleccion cierra el grupo aunque se vuelva al mismo sitio`() {
        val editor = editor("")
        editor.typeText("ab")
        editor.select(0, 0)
        editor.select(0, 2)
        editor.typeText("c")
        assertEquals(2, editor.undoDepth)
    }

    @Test
    fun `borrar se agrupa por separado de escribir`() {
        val editor = editor("")
        editor.typeText("abcd")
        editor.execute("edit.deleteBackward")
        editor.execute("edit.deleteBackward")
        assertEquals(2, editor.undoDepth)
        editor.execute("edit.undo")
        assertEquals(listOf("abcd"), editor.texts)
        assertEquals(at(0, 4), editor.cursor)
    }

    @Test
    fun `una edicion nueva vacia la pila de rehacer`() {
        val editor = editor("")
        editor.typeText("a")
        editor.execute("edit.undo")
        assertTrue(editor.canRedo)
        editor.typeText("b")
        assertFalse(editor.canRedo)
        assertFalse(editor.execute("edit.redo"))
    }

    @Test
    fun `escribir tras deshacer no se une al grupo anterior`() {
        val editor = editor("")
        editor.typeText("a b")
        editor.execute("edit.undo")
        editor.typeText("c")
        assertEquals(2, editor.undoDepth)
    }

    @Test
    fun `como maximo doscientos pasos`() {
        val editor = editor("")
        repeat(250) { editor.execute("edit.newParagraph") }
        assertEquals(200, editor.undoDepth)
        while (editor.canUndo) editor.execute("edit.undo")
        assertEquals(51, editor.texts.size)
    }

    @Test
    fun `sin cambios no hay paso`() {
        val editor = editor("abc")
        assertFalse(editor.execute("edit.undo"))
        assertFalse(editor.execute("edit.deleteBackward"))
        assertFalse(editor.execute("select.set", CommandArgs.Select(Selection(at(0, 0)))))
        editor.select(0, 0, 3)
        editor.execute("edit.copy")
        editor.run("para.spaceBefore", 100)
        editor.run("para.spaceBefore", 100)
        assertEquals(1, editor.undoDepth)
    }

    @Test
    fun `abrir otro documento borra el historial y conserva el portapapeles`() {
        val editor = editor("abc")
        editor.select(0, 0, 3)
        editor.execute("edit.cut")
        editor.open(Document())
        assertFalse(editor.canUndo)
        editor.execute("edit.paste")
        assertEquals(listOf("abc"), editor.texts)
    }

    @Test
    fun `uso directo del historial`() {
        val history = History(maxSteps = 1, clock = { 0 })
        val a = Snapshot(Document(), Selection(at(0, 0)))
        val b = Snapshot(Document(), Selection(at(0, 0)))
        history.record(a, b, Grouping.None)
        history.record(b, a, Grouping.None)
        assertEquals(1, history.undoDepth)
        assertEquals(b, history.undo())
        assertNull(history.undo())
        history.clear()
        assertNull(history.redo())
    }
}
