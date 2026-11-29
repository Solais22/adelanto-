package com.amaranto.feature.editor.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.amaranto.core.designsystem.components.GlassSheet
import com.amaranto.core.designsystem.components.GlassTextField
import com.amaranto.core.designsystem.components.SheetAction
import com.amaranto.core.designsystem.icons.AmarantoIcons
import com.amaranto.core.designsystem.theme.LocalGlassPalette
import com.amaranto.core.designsystem.tokens.GlassTokens
import com.amaranto.core.engine.command.CommandArgs
import com.amaranto.core.engine.layout.footerText
import com.amaranto.core.engine.layout.headerText
import com.amaranto.core.engine.layout.pageSetup
import com.amaranto.core.model.Heading
import com.amaranto.core.model.Outline
import com.amaranto.core.model.page.Margins
import com.amaranto.core.model.page.Measures
import com.amaranto.core.model.position.Selection
import com.amaranto.feature.editor.ui.ribbon.NoRoomNotice

private const val BadNumber = "Escribe números en centímetros, por ejemplo 2,5"

/** Texto pequeño dentro de una ventana: rótulos y avisos. */
@Composable
private fun SheetNote(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = LocalGlassPalette.current.contentSecondary,
        modifier = modifier.padding(horizontal = GlassTokens.Space.S),
    )
}

/** El motivo por el que no se pudo aplicar; se anuncia al aparecer. */
@Composable
private fun SheetError(message: String?) {
    if (message != null) SheetNote(message, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
}

@Composable
fun HeaderFooterSheet(host: EditorHost) {
    val ui = host.ui
    val dismiss = { ui.dialog = null }
    GlassSheet(
        visible = ui.dialog == EditorDialog.HEADER_FOOTER,
        title = "Encabezado y pie",
        onDismiss = dismiss,
    ) {
        // Los campos empiezan con lo que hay cada vez que se abre la ventana.
        val state = host.session.state
        val header = remember { TextFieldState(state.headerText) }
        val footer = remember { TextFieldState(state.footerText) }
        fun submit() {
            val current = host.session.state
            val newHeader = header.text.toString()
            val newFooter = footer.text.toString()
            if (newHeader != current.headerText) host.run("layout.header", CommandArgs.Text(newHeader))
            if (newFooter != current.footerText) host.run("layout.footer", CommandArgs.Text(newFooter))
            dismiss()
        }
        SheetNote("Encabezado: arriba de cada página")
        GlassTextField(header, "Texto del encabezado", imeAction = ImeAction.Next)
        SheetNote("Pie: abajo de cada página")
        GlassTextField(footer, "Texto del pie de página", onImeAction = ::submit)
        SheetAction(AmarantoIcons.Check, "Aplicar", ::submit)
    }
}

/** Dos campos de medida, uno al lado del otro. */
@Composable
private fun MeasureRow(
    firstLabel: String,
    first: TextFieldState,
    secondLabel: String,
    second: TextFieldState,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(GlassTokens.Space.S),
    ) {
        listOf(firstLabel to first, secondLabel to second).forEach { (label, field) ->
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(GlassTokens.Space.Xxs),
            ) {
                SheetNote(label)
                GlassTextField(field, label, imeAction = ImeAction.Next, keyboardType = KeyboardType.Decimal)
            }
        }
    }
}

private fun field(twips: Int) = TextFieldState(Measures.cmText(twips))

private fun TextFieldState.twips(): Int? = Measures.parseCm(text.toString())

@Composable
fun MarginsSheet(host: EditorHost) {
    val ui = host.ui
    val dismiss = { ui.dialog = null }
    GlassSheet(
        visible = ui.dialog == EditorDialog.MARGINS,
        title = "Márgenes (cm)",
        onDismiss = dismiss,
    ) {
        val margins = remember { host.session.state.pageSetup.margins }
        val top = remember { field(margins.top) }
        val bottom = remember { field(margins.bottom) }
        val start = remember { field(margins.start) }
        val end = remember { field(margins.end) }
        var error by remember { mutableStateOf<String?>(null) }
        MeasureRow("Superior", top, "Inferior", bottom)
        MeasureRow("Izquierdo", start, "Derecho", end)
        SheetError(error)
        SheetAction(AmarantoIcons.Check, "Aplicar", {
            val values = listOf(top, bottom, start, end).map { it.twips() }
            if (values.any { it == null }) {
                error = BadNumber
            } else {
                val next = Margins(values[0]!!, values[1]!!, values[2]!!, values[3]!!)
                val changed = host.run("layout.margins", CommandArgs.PageMargins(next))
                if (!changed && host.session.state.pageSetup.margins != next) error = NoRoomNotice else dismiss()
            }
        })
    }
}

@Composable
fun PaperSheet(host: EditorHost) {
    val ui = host.ui
    val dismiss = { ui.dialog = null }
    GlassSheet(
        visible = ui.dialog == EditorDialog.PAPER,
        title = "Tamaño personalizado (cm)",
        onDismiss = dismiss,
    ) {
        val size = remember { host.session.state.pageSetup.size }
        val width = remember { field(size.width) }
        val height = remember { field(size.height) }
        var error by remember { mutableStateOf<String?>(null) }
        MeasureRow("Ancho", width, "Alto", height)
        SheetNote("Medidas de la hoja en vertical, hasta ${Measures.cmText(Measures.twipsFromCm(Measures.MaxCm))} cm")
        SheetError(error)
        SheetAction(AmarantoIcons.Check, "Aplicar", {
            val w = width.twips()
            val h = height.twips()
            if (w == null || h == null) {
                error = BadNumber
            } else {
                // Si no se tocó un campo, se conserva la medida exacta que había.
                val exact = CommandArgs.Size(
                    if (width.text.toString() == Measures.cmText(size.width)) size.width else w,
                    if (height.text.toString() == Measures.cmText(size.height)) size.height else h,
                )
                val changed = host.run("layout.pageSize", exact)
                val current = host.session.state.pageSetup.size
                if (!changed && (current.width != exact.width || current.height != exact.height)) {
                    error = NoRoomNotice
                } else {
                    dismiss()
                }
            }
        })
    }
}

/** Los títulos del documento: tocar uno lleva a él. */
@Composable
fun OutlineSheet(host: EditorHost) {
    val ui = host.ui
    val dismiss = { ui.dialog = null }
    GlassSheet(
        visible = ui.dialog == EditorDialog.OUTLINE,
        title = "Navegación",
        onDismiss = dismiss,
    ) {
        val headings = remember { Outline.of(host.session.state.document) }
        if (headings.isEmpty()) {
            SheetNote("Aplica los estilos Título 1, 2 o 3 y aquí aparecerán tus títulos.")
        }
        headings.forEach { heading ->
            SheetAction(
                icon = AmarantoIcons.ChevronRight,
                label = heading.text,
                onClick = {
                    dismiss()
                    host.goTo(heading)
                },
                // Cada nivel entra un poco más.
                modifier = Modifier.padding(start = GlassTokens.Space.L * heading.level),
            )
        }
    }
}

/** Pone el cursor al principio del título y lo deja arriba de la pantalla. */
private fun EditorHost.goTo(heading: Heading) {
    session.select(Selection(heading.position))
    context.layout()?.caret(heading.position)?.let(context.viewport::showAtTop)
}
