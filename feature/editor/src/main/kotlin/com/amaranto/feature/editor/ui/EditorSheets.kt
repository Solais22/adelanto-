package com.amaranto.feature.editor.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.amaranto.core.designsystem.components.GlassSheet
import com.amaranto.core.designsystem.components.SheetAction
import com.amaranto.core.designsystem.icons.AmarantoIcons
import com.amaranto.core.designsystem.theme.LocalGlassPalette
import com.amaranto.core.designsystem.tokens.GlassTokens
import com.amaranto.core.engine.input.PlainClipboard
import com.amaranto.feature.editor.canvas.CanvasContext

/** Hojas inferiores del editor: opciones del documento y formato. */
@Composable
fun EditorSheets(state: EditorUiState, context: CanvasContext, revision: () -> Int, clipboard: PlainClipboard) {
    val session = context.session
    val dismiss = { state.panel = null }
    fun closing(action: () -> Unit): () -> Unit = {
        dismiss()
        action()
    }

    GlassSheet(visible = state.panel == EditorPanel.ACTIONS, title = "Opciones", onDismiss = dismiss) {
        SheetAction(AmarantoIcons.Undo, "Deshacer", closing { session.execute("edit.undo") })
        SheetAction(AmarantoIcons.Redo, "Rehacer", closing { session.execute("edit.redo") })
        SheetAction(AmarantoIcons.Search, "Buscar", closing(state::openFind))
        SheetAction(
            AmarantoIcons.SelectAll,
            "Seleccionar todo",
            closing {
                session.execute("select.all")
                context.ui.menuVisible = true
            },
        )
        SheetAction(AmarantoIcons.Paste, "Pegar", closing { session.paste(clipboard) })
        SheetAction(AmarantoIcons.FitWidth, "Ajustar al ancho", closing(context.viewport::fitWidth))
        SheetAction(AmarantoIcons.ActualSize, "Tamaño real (100 %)", closing(context.viewport::actualSize))
    }

    GlassSheet(visible = state.panel == EditorPanel.FORMAT, title = "Formato", onDismiss = dismiss) {
        FormatGroup("Texto") {
            CommandButton(session, revision, "format.bold", AmarantoIcons.Bold, "Negrita")
            CommandButton(session, revision, "format.italic", AmarantoIcons.Italic, "Cursiva")
            CommandButton(session, revision, "format.underline", AmarantoIcons.Underline, "Subrayado")
            CommandButton(session, revision, "format.strikethrough", AmarantoIcons.Strikethrough, "Tachado")
        }
        FormatGroup("Alineación") {
            CommandButton(session, revision, "para.alignLeft", AmarantoIcons.AlignStart, "Alinear a la izquierda")
            CommandButton(session, revision, "para.alignCenter", AmarantoIcons.AlignCenter, "Centrar")
            CommandButton(session, revision, "para.alignRight", AmarantoIcons.AlignEnd, "Alinear a la derecha")
            CommandButton(session, revision, "para.justify", AmarantoIcons.Justify, "Justificar")
        }
        FormatGroup("Listas") {
            CommandButton(session, revision, "para.bullets", AmarantoIcons.BulletList, "Viñetas")
            CommandButton(session, revision, "para.numbering", AmarantoIcons.NumberedList, "Numeración")
        }
    }
}

/** Un grupo de botones con su nombre. */
@Composable
private fun FormatGroup(label: String, buttons: @Composable () -> Unit) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = LocalGlassPalette.current.contentSecondary,
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(GlassTokens.Space.M),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        buttons()
    }
}
