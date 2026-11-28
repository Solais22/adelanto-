package com.adelanto.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.adelanto.core.designsystem.components.DocumentRow
import com.adelanto.core.designsystem.motion.documentSharedKey
import com.adelanto.core.designsystem.motion.sharedDocument
import com.adelanto.data.model.DocumentSummary

/**
 * Fila de un documento con transición compartida hacia el editor. [origin] distingue
 * la lista de partida para que no haya dos elementos con la misma clave.
 */
@Composable
fun DocumentListRow(
    document: DocumentSummary,
    subtitle: String,
    origin: String,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    onMenu: (() -> Unit)? = null,
) {
    DocumentRow(
        title = document.title,
        subtitle = subtitle,
        tint = document.color.tint,
        onOpen = onOpen,
        onMenu = onMenu,
        modifier = modifier.sharedDocument(documentSharedKey(origin, document.id)),
    )
}
