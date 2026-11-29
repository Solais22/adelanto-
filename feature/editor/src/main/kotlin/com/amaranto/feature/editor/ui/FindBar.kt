package com.amaranto.feature.editor.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import com.amaranto.core.designsystem.components.GlassIconButton
import com.amaranto.core.designsystem.components.GlassTextField
import com.amaranto.core.designsystem.icons.AmarantoIcons
import com.amaranto.core.designsystem.theme.LocalGlassPalette
import com.amaranto.core.designsystem.tokens.GlassTokens
import com.amaranto.core.engine.command.CommandArgs
import com.amaranto.core.engine.input.EditorSession
import com.amaranto.core.model.search.SearchOptions
import com.amaranto.core.model.search.TextSearch

/** Selecciona la siguiente coincidencia y dice cuál es de cuántas. */
private fun findNext(session: EditorSession, query: String): String? {
    val pattern = TextSearch.compile(query, SearchOptions()) ?: return null
    val matches = TextSearch.find(session.state.document, pattern)
    if (matches.isEmpty()) return "Sin resultados"
    session.execute("edit.findNext", CommandArgs.Find(query))
    val selected = session.state.selection.range
    val number = matches.indexOfFirst { it.range == selected } + 1
    return "$number de ${matches.size}"
}

/** Campo de búsqueda bajo la barra superior. */
@Composable
fun FindBar(state: EditorUiState, session: EditorSession, onClose: () -> Unit) {
    val palette = LocalGlassPalette.current
    val focus = remember { FocusRequester() }
    LaunchedEffect(state.findRequest) { focus.requestFocus() }

    val search = {
        val query = state.findField.text.toString()
        state.findResult = findNext(session, query)?.let { FindResult(query, it) }
    }
    // El resultado solo vale mientras no cambie lo escrito.
    val status = state.findResult?.takeIf { it.query == state.findField.text.toString() }?.message
    val count: (@Composable () -> Unit)? = if (status == null) {
        null
    } else {
        {
            Text(
                text = status,
                style = MaterialTheme.typography.labelMedium,
                color = palette.contentSecondary,
                maxLines = 1,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
    }

    Row(
        modifier = Modifier
            .widthIn(max = GlassTokens.Size.MaxContentWidth)
            .fillMaxWidth()
            .padding(horizontal = GlassTokens.Space.S)
            .padding(bottom = GlassTokens.Space.S),
        horizontalArrangement = Arrangement.spacedBy(GlassTokens.Space.Xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GlassTextField(
            state = state.findField,
            placeholder = "Buscar en el documento",
            modifier = Modifier
                .weight(1f)
                .focusRequester(focus),
            imeAction = ImeAction.Search,
            onImeAction = search,
            leading = {
                Icon(
                    AmarantoIcons.Search,
                    contentDescription = null,
                    modifier = Modifier.size(GlassTokens.Size.IconSmall),
                    tint = palette.contentSecondary,
                )
            },
            trailing = count,
        )
        GlassIconButton(
            AmarantoIcons.ChevronDown,
            "Buscar siguiente",
            onClick = search,
            size = GlassTokens.Size.RoundButtonSmall,
        )
        GlassIconButton(
            AmarantoIcons.Close,
            "Cerrar búsqueda",
            onClick = onClose,
            size = GlassTokens.Size.RoundButtonSmall,
        )
    }
}
