package com.amaranto.feature.editor.ui

import androidx.compose.runtime.Composable
import com.amaranto.core.designsystem.components.GlassSheet
import com.amaranto.core.designsystem.components.SheetAction
import com.amaranto.core.designsystem.icons.AmarantoIcons

/** Las ventanas del editor: opciones del documento y las que necesitan escribir o elegir. */
@Composable
fun EditorSheets(host: EditorHost) {
    OptionsSheet(host)
    HeaderFooterSheet(host)
    MarginsSheet(host)
    PaperSheet(host)
    OutlineSheet(host)
}

/** Lo que no cambia el formato: lo que se hace pocas veces. */
@Composable
private fun OptionsSheet(host: EditorHost) {
    val ui = host.ui
    val session = host.session
    val dismiss = { ui.dialog = null }
    fun closing(action: () -> Unit): () -> Unit = {
        dismiss()
        action()
    }

    GlassSheet(visible = ui.dialog == EditorDialog.OPTIONS, title = "Opciones", onDismiss = dismiss) {
        // Solo se ofrece cuando hay algo que rehacer.
        if (host.state("edit.redo").enabled) {
            SheetAction(AmarantoIcons.Redo, "Rehacer", closing { session.execute("edit.redo") })
        }
        SheetAction(AmarantoIcons.Search, "Buscar y reemplazar", closing { ui.openFind(replace = true) })
        SheetAction(
            AmarantoIcons.SelectAll,
            "Seleccionar todo",
            closing {
                session.execute("select.all")
                host.context.ui.menuVisible = true
            },
        )
        SheetAction(AmarantoIcons.Paste, "Pegar", closing { session.paste(host.clipboard) })
        SheetAction(AmarantoIcons.Logs, "Panel de navegación", { ui.dialog = EditorDialog.OUTLINE })
        SheetAction(AmarantoIcons.ActualSize, "Tamaño real (100 %)", closing(host.context.viewport::actualSize))
    }
}
