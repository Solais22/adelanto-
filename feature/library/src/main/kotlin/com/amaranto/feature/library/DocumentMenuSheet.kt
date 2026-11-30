package com.amaranto.feature.library

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import com.amaranto.core.designsystem.components.GlassSheet
import com.amaranto.core.designsystem.components.GlassTextField
import com.amaranto.core.designsystem.components.SheetAction
import com.amaranto.core.designsystem.icons.AmarantoIcons
import com.amaranto.data.model.DocumentSummary

private enum class MenuStep { Actions, Rename, ShareNotice, ConfirmDelete }

/** Memoria simple (no observable) del último documento mostrado. */
private class LastDocument {
    var value: DocumentSummary? = null
}

/**
 * Menú contextual de un documento: cambiar nombre, duplicar, favorito, guardar como Word,
 * compartir y papelera.
 * Para los de la papelera: restaurar y eliminar, esto último con confirmación.
 */
@Composable
internal fun DocumentMenuSheet(
    document: DocumentSummary?,
    onDismiss: () -> Unit,
    onRename: (id: String, title: String) -> Unit,
    onDuplicate: (id: String) -> Unit,
    onFavorite: (id: String, favorite: Boolean) -> Unit,
    onTrash: (id: String) -> Unit,
    onRestore: (id: String) -> Unit,
    onDelete: (id: String) -> Unit,
    onSaveAsWord: (id: String, title: String) -> Unit,
) {
    // Conserva el último documento para que la hoja no se vacíe mientras se cierra.
    val memory = remember { LastDocument() }
    if (document != null) memory.value = document
    val shown = memory.value
    var step by rememberSaveable(shown?.id) { mutableStateOf(MenuStep.Actions) }
    val name = rememberTextFieldState()

    fun close() {
        step = MenuStep.Actions
        onDismiss()
    }

    GlassSheet(
        visible = document != null,
        title = if (step == MenuStep.Rename) "Cambiar nombre" else shown?.title.orEmpty(),
        onDismiss = ::close,
    ) {
        val target = shown ?: return@GlassSheet
        when (step) {
            MenuStep.Actions -> if (target.trashedAt != null) {
                SheetAction(AmarantoIcons.Undo, "Restaurar", onClick = {
                    onRestore(target.id)
                    close()
                })
                SheetAction(AmarantoIcons.Trash, "Eliminar para siempre", onClick = {
                    step = MenuStep.ConfirmDelete
                })
            } else {
                SheetAction(AmarantoIcons.Edit, "Cambiar nombre", onClick = {
                    name.setTextAndPlaceCursorAtEnd(target.title)
                    step = MenuStep.Rename
                })
                SheetAction(AmarantoIcons.Copy, "Duplicar", onClick = {
                    onDuplicate(target.id)
                    close()
                })
                SheetAction(
                    icon = if (target.favorite) AmarantoIcons.StarFilled else AmarantoIcons.Star,
                    label = if (target.favorite) "Quitar de favoritos" else "Añadir a favoritos",
                    onClick = {
                        onFavorite(target.id, !target.favorite)
                        close()
                    },
                )
                SheetAction(AmarantoIcons.Save, "Guardar como Word (.docx)", onClick = {
                    onSaveAsWord(target.id, target.title)
                    close()
                })
                SheetAction(AmarantoIcons.Share, "Compartir", onClick = { step = MenuStep.ShareNotice })
                SheetAction(AmarantoIcons.Trash, "Mover a la papelera", onClick = {
                    onTrash(target.id)
                    close()
                })
            }

            MenuStep.Rename -> {
                val save: () -> Unit = {
                    val title = name.text.toString().trim()
                    if (title.isNotEmpty()) {
                        onRename(target.id, title)
                        close()
                    }
                }
                GlassTextField(
                    state = name,
                    placeholder = "Nombre del documento",
                    imeAction = ImeAction.Done,
                    onImeAction = save,
                    modifier = Modifier.fillMaxWidth(),
                )
                SheetAction(AmarantoIcons.Check, "Guardar", onClick = save)
            }

            MenuStep.ConfirmDelete -> {
                Text(
                    text = "«${target.title}» se borrará de este teléfono. No se puede deshacer.",
                    style = MaterialTheme.typography.bodyLarge,
                )
                SheetAction(AmarantoIcons.Trash, "Sí, eliminar", onClick = {
                    onDelete(target.id)
                    close()
                })
                SheetAction(AmarantoIcons.Close, "Cancelar", onClick = ::close)
            }

            MenuStep.ShareNotice -> {
                Text(
                    text = "Compartir directamente llegará en una etapa posterior. Por ahora usa " +
                        "«Guardar como Word» y envía ese archivo.",
                    style = MaterialTheme.typography.bodyLarge,
                )
                SheetAction(AmarantoIcons.Check, "Entendido", onClick = ::close)
            }
        }
    }
}
