package com.amaranto.core.ui

import androidx.compose.runtime.Composable
import com.amaranto.core.designsystem.components.GlassSheet
import com.amaranto.core.designsystem.components.SheetAction
import com.amaranto.core.designsystem.icons.AmarantoIcons
import com.amaranto.data.model.TemplateKind

/**
 * Hoja "Crear nuevo documento": en blanco, desde una plantilla o, si se da [onOpenFile], a
 * partir de un archivo de Word.
 */
@Composable
fun CreateDocumentSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    onCreate: (TemplateKind) -> Unit,
    onOpenFile: (() -> Unit)? = null,
) {
    GlassSheet(visible = visible, title = "Crear nuevo documento", onDismiss = onDismiss) {
        if (onOpenFile != null) {
            SheetAction(
                icon = AmarantoIcons.FolderOpen,
                label = "Abrir un archivo de Word",
                onClick = onOpenFile,
            )
        }
        TemplateKind.entries.forEach { template ->
            SheetAction(
                icon = template.icon,
                label = template.title,
                onClick = { onCreate(template) },
            )
        }
    }
}
