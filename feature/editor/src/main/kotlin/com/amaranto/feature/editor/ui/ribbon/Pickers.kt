package com.amaranto.feature.editor.ui.ribbon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.amaranto.core.designsystem.components.SheetAction
import com.amaranto.core.designsystem.icons.AmarantoIcons
import com.amaranto.core.designsystem.theme.LocalGlassPalette
import com.amaranto.core.designsystem.tokens.GlassTokens
import com.amaranto.core.engine.command.CommandArgs
import com.amaranto.core.model.style.Fonts
import com.amaranto.core.model.text.DateTexts
import com.amaranto.feature.editor.ui.EditorHost
import java.time.LocalDateTime

/** Qué hacer tras elegir: la cinta vuelve a la pestaña; la bandeja de la píldora se cierra. */
@Composable
internal fun FontPage(host: EditorHost, onDone: () -> Unit) {
    val current = host.state("format.fontFamily").value
    Fonts.offered.forEach { font ->
        SheetAction(
            icon = AmarantoIcons.Text,
            label = font,
            selected = font == current,
            onClick = {
                host.run("format.fontFamily", CommandArgs.Text(font))
                onDone()
            },
        )
    }
    Text(
        text = "Todavía se ven con las letras del teléfono: sin remates, con remates o de " +
            "ancho fijo. El nombre elegido se guarda en el documento.",
        style = MaterialTheme.typography.bodySmall,
        color = LocalGlassPalette.current.contentSecondary,
    )
}

/**
 * Paleta para un comando de color. [automatic] nombra la opción sin color y [current] es el
 * color que tiene ahora lo seleccionado.
 */
@Composable
internal fun ColorGrid(
    colors: List<NamedColor>,
    current: String?,
    noneValue: String,
    automatic: String,
    onPick: (Int?) -> Unit,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(GlassTokens.Space.Xs),
        verticalArrangement = Arrangement.spacedBy(GlassTokens.Space.Xs),
    ) {
        Swatch(null, automatic, selected = current == noneValue) { onPick(null) }
        colors.forEach { color ->
            Swatch(color.argb, color.name, selected = current == color.argb.toString()) { onPick(color.argb) }
        }
    }
}

@Composable
internal fun TextColorPage(host: EditorHost, onDone: () -> Unit) {
    val current = host.state("format.color").value
    ColorGrid(Palettes.text, current, noneValue = "auto", automatic = "Color automático") {
        host.run("format.color", CommandArgs.Color(it))
        onDone()
    }
}

@Composable
internal fun HighlightPage(host: EditorHost, onDone: () -> Unit) {
    val current = host.state("format.highlight").value
    ColorGrid(Palettes.highlight, current, noneValue = "none", automatic = "Sin resaltado") {
        host.run("format.highlight", CommandArgs.Color(it))
        onDone()
    }
}

@Composable
internal fun CellShadingPage(host: EditorHost, onDone: () -> Unit) {
    ColorGrid(Palettes.highlight + Palettes.page, current = null, noneValue = "none", automatic = "Sin color") {
        host.run("table.shading", CommandArgs.Color(it))
        onDone()
    }
}

/** Escribe [text] donde está el cursor, como si se tecleara. */
private fun EditorHost.type(text: String) {
    run("edit.insertText", CommandArgs.Text(text))
}

@Composable
internal fun SymbolGrid(host: EditorHost) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(GlassTokens.Space.Xxs),
    ) {
        // El panel sigue abierto: es habitual poner varios símbolos seguidos.
        Palettes.symbols.forEach { symbol ->
            RibbonPill(symbol, onClick = { host.type(symbol) })
        }
    }
}

@Composable
internal fun DatePage(host: EditorHost, onDone: () -> Unit) {
    val options = remember { DateTexts.options(LocalDateTime.now()) }
    options.forEach { text ->
        SheetAction(
            icon = AmarantoIcons.Calendar,
            label = text,
            onClick = {
                host.type(text)
                onDone()
            },
        )
    }
}
