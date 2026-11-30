package com.amaranto.app.word

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.amaranto.core.designsystem.components.GlassSheet
import com.amaranto.core.designsystem.components.SheetAction
import com.amaranto.core.designsystem.icons.AmarantoIcons

/** Memoria simple (no observable) de lo último que se mostró. */
private class LastShown {
    var value: WordNotice? = null
}

/** El avance y el resultado de abrir o guardar un archivo. */
@Composable
internal fun WordSheet(state: WordUiState, onClose: () -> Unit) {
    val current = state.busy?.let { WordNotice("Un momento", listOf(it)) } ?: state.notice
    // Conserva el texto mientras la hoja se cierra.
    val memory = remember { LastShown() }
    if (current != null) memory.value = current
    val shown = memory.value
    val busy = state.busy != null

    GlassSheet(
        visible = current != null,
        title = shown?.title.orEmpty(),
        // Mientras trabaja no se puede cerrar.
        onDismiss = { if (!busy) onClose() },
    ) {
        shown?.lines?.forEach { line ->
            Text(
                text = line,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
        if (!busy) SheetAction(AmarantoIcons.Check, "Entendido", onClick = onClose)
    }
}
