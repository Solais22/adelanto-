package com.amaranto.core.engine

import com.amaranto.core.engine.command.CommandArgs
import com.amaranto.core.engine.insert.selectedPicture
import com.amaranto.core.model.block.Image
import com.amaranto.core.model.block.ImageTone
import com.amaranto.core.model.block.TextWrap
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ImageAdjustTest {

    private fun conImagen(wrap: TextWrap = TextWrap.INLINE): Editor {
        val editor = editor("Hola")
        editor.select(0, 4)
        editor.execute("insert.image", CommandArgs.Picture(Image("m", 2000, 1000, wrap = wrap)))
        return editor
    }

    @Test
    fun `el brillo y el contraste se guardan y se limitan a 100`() {
        val editor = conImagen()
        assertTrue(editor.execute("image.adjust", CommandArgs.ImageAdjust(40, -25)))
        assertEquals(40, editor.state.selectedPicture?.brightness)
        assertEquals(-25, editor.state.selectedPicture?.contrast)
        editor.execute("image.adjust", CommandArgs.ImageAdjust(500, -500))
        assertEquals(100, editor.state.selectedPicture?.brightness)
        assertEquals(-100, editor.state.selectedPicture?.contrast)
    }

    @Test
    fun `el estilo de color cambia y se puede deshacer`() {
        val editor = conImagen()
        editor.execute("image.tone", CommandArgs.ImageToneChoice(ImageTone.SEPIA))
        assertEquals(ImageTone.SEPIA, editor.state.selectedPicture?.tone)
        editor.execute("edit.undo")
        assertEquals(ImageTone.NORMAL, editor.state.selectedPicture?.tone)
    }

    @Test
    fun `solo las imagenes detras o delante del texto se mueven`() {
        assertFalse(conImagen(TextWrap.INLINE).commandState("image.move").enabled)
        assertFalse(conImagen(TextWrap.SQUARE).commandState("image.move").enabled)
        val editor = conImagen(TextWrap.BEHIND)
        assertTrue(editor.commandState("image.move").enabled)
        editor.execute("image.move", CommandArgs.Nudge(300, -100))
        editor.execute("image.move", CommandArgs.Nudge(300, -100))
        assertEquals(600, editor.state.selectedPicture?.offsetX)
        assertEquals(-200, editor.state.selectedPicture?.offsetY)
    }

    @Test
    fun `el desplazamiento tiene un limite`() {
        val editor = conImagen(TextWrap.IN_FRONT)
        editor.execute("image.move", CommandArgs.Nudge(1_000_000, -1_000_000))
        assertEquals(20000, editor.state.selectedPicture?.offsetX)
        assertEquals(-20000, editor.state.selectedPicture?.offsetY)
    }
}
