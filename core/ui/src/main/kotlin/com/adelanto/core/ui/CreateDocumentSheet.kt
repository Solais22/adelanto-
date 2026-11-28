package com.adelanto.core.ui

import androidx.compose.runtime.Composable
import com.adelanto.core.designsystem.components.GlassSheet
import com.adelanto.core.designsystem.components.SheetAction
import com.adelanto.data.model.TemplateKind

/** Hoja "Crear nuevo documento": en blanco o desde una plantilla. */
@Composable
fun CreateDocumentSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    onCreate: (TemplateKind) -> Unit,
) {
    GlassSheet(visible = visible, title = "Crear nuevo documento", onDismiss = onDismiss) {
        TemplateKind.entries.forEach { template ->
            SheetAction(
                icon = template.icon,
                label = template.title,
                onClick = { onCreate(template) },
            )
        }
    }
}
