package com.amaranto.core.engine

import com.amaranto.core.engine.layout.pageSetup
import com.amaranto.core.model.page.Orientation
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SectionBreakTest {

    @Test
    fun `el salto parte el parrafo y abre una seccion con el cursor al inicio`() {
        val editor = editor("Hola mundo", "Fin")
        editor.select(0, 4)
        assertTrue(editor.execute("layout.sectionBreak"))
        assertEquals(2, editor.document.sections.size)
        assertEquals(listOf("Hola", " mundo", "Fin"), editor.texts)
        assertEquals(1, editor.document.sections[0].blocks.size)
        assertEquals(2, editor.document.sections[1].blocks.size)
        assertEquals(at(1, 0), editor.cursor)
    }

    @Test
    fun `cada seccion puede tener su orientacion`() {
        val editor = editor("Uno", "Dos")
        editor.select(1, 0)
        editor.execute("layout.sectionBreak")
        editor.execute("layout.landscape")
        assertEquals(Orientation.LANDSCAPE, editor.state.pageSetup.orientation)
        editor.select(0, 0)
        assertEquals(Orientation.PORTRAIT, editor.state.pageSetup.orientation)
    }

    @Test
    fun `quitar el salto une la seccion con la anterior`() {
        val editor = editor("Uno", "Dos")
        editor.select(1, 0)
        editor.execute("layout.sectionBreak")
        assertTrue(editor.commandState("layout.removeSectionBreak").enabled)
        editor.execute("layout.removeSectionBreak")
        assertEquals(1, editor.document.sections.size)
        assertFalse(editor.commandState("layout.removeSectionBreak").enabled)
    }

    @Test
    fun `deshacer devuelve una sola seccion`() {
        val editor = editor("Uno")
        editor.select(0, 1)
        editor.execute("layout.sectionBreak")
        editor.execute("edit.undo")
        assertEquals(1, editor.document.sections.size)
        assertEquals(listOf("Uno"), editor.texts)
    }

    @Test
    fun `las columnas se ponen por seccion y se rechazan valores fuera de rango`() {
        val editor = editor("Uno", "Dos")
        editor.select(1, 0)
        editor.execute("layout.sectionBreak")
        editor.run("layout.columns", 2)
        assertEquals(2, editor.state.pageSetup.columns)
        editor.select(0, 0)
        assertEquals(1, editor.state.pageSetup.columns)
        editor.select(2, 0)
        assertEquals(2, editor.state.pageSetup.columns)
        assertFalse(editor.run("layout.columns", 4))
        assertEquals(2, editor.state.pageSetup.columns)
    }
}
