package com.adelanto.core.engine.paragraph

import com.adelanto.core.engine.EditorState
import com.adelanto.core.engine.command.Command
import com.adelanto.core.engine.command.CommandArgs
import com.adelanto.core.engine.command.CommandResult
import com.adelanto.core.engine.command.command
import com.adelanto.core.engine.command.expect
import com.adelanto.core.engine.command.toggleOf
import com.adelanto.core.model.block.Paragraph
import com.adelanto.core.model.edit.replaceParagraph
import com.adelanto.core.model.style.Alignment
import com.adelanto.core.model.style.ParagraphProperties

internal fun EditorState.effective(paragraph: Paragraph): ParagraphProperties =
    document.styles.resolveParagraphProperties(paragraph.properties, paragraph.styleId)

/** Aplica [transform] a los párrafos seleccionados. */
internal fun EditorState.updateParagraphs(transform: (Paragraph) -> Paragraph): CommandResult {
    var updated = document
    for (span in paragraphTargets()) {
        val paragraph = transform(span.paragraph)
        if (paragraph != span.paragraph) updated = updated.replaceParagraph(span.position, paragraph)
    }
    return CommandResult(copy(document = updated))
}

private fun alignment(id: String, title: String, shortcut: String, value: Alignment): Command = command(
    id,
    title,
    shortcut,
    toggle = { state ->
        state.paragraphTargets().toggleOf { state.effective(it.paragraph).alignment == value }
    },
) { state, _ ->
    state.updateParagraphs { it.copy(properties = it.properties.copy(alignment = value)) }
}

private fun measure(
    id: String,
    title: String,
    allowed: IntRange,
    read: (ParagraphProperties) -> Int?,
    write: ParagraphProperties.(Int) -> ParagraphProperties,
): Command = command(
    id,
    title,
    values = { state -> state.paragraphTargets().map { read(state.effective(it.paragraph)).toString() }.toSet() },
) { state, args ->
    val value = args.expect<CommandArgs.Number>().value
    require(value in allowed) { "Valor fuera de rango para $id: $value" }
    state.updateParagraphs { it.copy(properties = it.properties.write(value)) }
}

/** En listas cambia de nivel; en el resto mueve la sangría de media pulgada en media pulgada. */
private fun indent(state: EditorState, direction: Int): CommandResult = state.updateParagraphs { paragraph ->
    val ref = state.listRef(paragraph)
    val properties = if (ref != null) {
        paragraph.properties.copy(numbering = ref.copy(level = (ref.level + direction).coerceIn(0, 8)))
    } else {
        val current = state.effective(paragraph).indentStart ?: 0
        val next = (current + direction * 720).coerceIn(0, 31680)
        if (next == current) paragraph.properties else paragraph.properties.copy(indentStart = next)
    }
    paragraph.copy(properties = properties)
}

private val MEASURE = -31680..31680

internal fun paragraphCommands(): List<Command> = listOf(
    alignment("para.alignLeft", "Alinear a la izquierda", "Ctrl+L", Alignment.START),
    alignment("para.alignCenter", "Centrar", "Ctrl+E", Alignment.CENTER),
    alignment("para.alignRight", "Alinear a la derecha", "Ctrl+R", Alignment.END),
    alignment("para.justify", "Justificar", "Ctrl+J", Alignment.JUSTIFY),
    command("para.indentIncrease", "Aumentar sangría o nivel", "Tab") { state, _ -> indent(state, 1) },
    command("para.indentDecrease", "Disminuir sangría o nivel", "Shift+Tab") { state, _ -> indent(state, -1) },
    measure("para.lineSpacing", "Interlineado (240 = sencillo)", 120..720, { it.lineSpacing }) {
        copy(lineSpacing = it)
    },
    measure("para.spaceBefore", "Espacio antes del párrafo", 0..31680, { it.spaceBefore }) {
        copy(spaceBefore = it)
    },
    measure("para.spaceAfter", "Espacio después del párrafo", 0..31680, { it.spaceAfter }) {
        copy(spaceAfter = it)
    },
    measure("para.indentStart", "Sangría izquierda", MEASURE, { it.indentStart }) { copy(indentStart = it) },
    measure("para.indentEnd", "Sangría derecha", MEASURE, { it.indentEnd }) { copy(indentEnd = it) },
    measure("para.firstLineIndent", "Sangría de primera línea", MEASURE, { it.firstLineIndent }) {
        copy(firstLineIndent = it)
    },
)
