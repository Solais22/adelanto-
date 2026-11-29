package com.amaranto.feature.editor.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.amaranto.core.designsystem.glass.GlassElevation
import com.amaranto.core.designsystem.glass.glass
import com.amaranto.core.designsystem.icons.AmarantoIcons
import com.amaranto.core.designsystem.tokens.GlassTokens
import com.amaranto.core.engine.input.EditorSession

/** Barra sobre el teclado: formato básico, listas, deshacer y ocultar el teclado. */
@Composable
fun KeyboardBar(session: EditorSession, revision: () -> Int, onHideKeyboard: () -> Unit) {
    Row(
        modifier = Modifier
            .padding(horizontal = GlassTokens.Space.S)
            .padding(bottom = GlassTokens.Space.S)
            .widthIn(max = GlassTokens.Size.MaxContentWidth)
            .fillMaxWidth()
            .glass(CircleShape, GlassElevation.Card)
            .padding(horizontal = GlassTokens.Space.Xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Cada botón reparte el ancho: así caben los siete en pantallas estrechas.
        val share = Modifier.weight(1f)
        CommandButton(session, revision, "format.bold", AmarantoIcons.Bold, "Negrita", share)
        CommandButton(session, revision, "format.italic", AmarantoIcons.Italic, "Cursiva", share)
        CommandButton(session, revision, "format.underline", AmarantoIcons.Underline, "Subrayado", share)
        CommandButton(session, revision, "para.bullets", AmarantoIcons.BulletList, "Viñetas", share)
        CommandButton(session, revision, "para.numbering", AmarantoIcons.NumberedList, "Numeración", share)
        CommandButton(session, revision, "edit.undo", AmarantoIcons.Undo, "Deshacer", share, toggles = false)
        BarButton(AmarantoIcons.KeyboardHide, "Ocultar teclado", onClick = onHideKeyboard, modifier = share)
    }
}
