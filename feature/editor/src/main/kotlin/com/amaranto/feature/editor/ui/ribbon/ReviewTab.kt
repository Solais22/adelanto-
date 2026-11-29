package com.amaranto.feature.editor.ui.ribbon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import com.amaranto.core.designsystem.theme.LocalGlassPalette
import com.amaranto.core.designsystem.tokens.GlassTokens
import com.amaranto.core.model.TextStatistics
import com.amaranto.feature.editor.ui.EditorHost

@Composable
internal fun ReviewTab(host: EditorHost) {
    // Contar recorre todo el texto: el documento y la selección se cuentan por separado,
    // para que mover el cursor no vuelva a contar el documento entero.
    val document = host.observe("documento") { state.document }
    val total = remember(document) { TextStatistics.of(document) }
    val selected = host.observe("seleccion") {
        val selection = state.selection
        if (selection.isCollapsed) null else TextStatistics.of(state.document, selection.range)
    }
    val pages = host.context.viewport.stack.count

    if (selected != null) {
        RibbonSection("En la selección") {
            Count("Palabras", selected.words)
            Count("Caracteres", selected.characters)
        }
    }
    RibbonSection("En el documento") {
        Count("Páginas", pages)
        Count("Palabras", total.words)
        Count("Caracteres (con espacios)", total.characters)
        Count("Caracteres (sin espacios)", total.charactersWithoutSpaces)
        Count("Párrafos", total.paragraphs)
    }
}

@Composable
private fun Count(label: String, value: Int) {
    val palette = LocalGlassPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = GlassTokens.Space.S, vertical = GlassTokens.Space.Xxs),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = palette.content)
        Text("$value", style = MaterialTheme.typography.titleMedium, color = palette.content)
    }
}
