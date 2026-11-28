package com.adelanto.core.engine.layout

import com.adelanto.core.engine.EditorState
import com.adelanto.core.engine.command.Command
import com.adelanto.core.engine.command.CommandArgs
import com.adelanto.core.engine.command.CommandResult
import com.adelanto.core.engine.command.ToggleState
import com.adelanto.core.engine.command.command
import com.adelanto.core.engine.command.expect
import com.adelanto.core.model.block.FieldType
import com.adelanto.core.model.block.Paragraph
import com.adelanto.core.model.block.Run
import com.adelanto.core.model.page.HeaderFooter
import com.adelanto.core.model.page.Orientation
import com.adelanto.core.model.page.Section
import com.adelanto.core.model.style.Alignment
import com.adelanto.core.model.style.ParagraphProperties

/** Sección donde está el cursor. */
private fun EditorState.section(): Section =
    document.sections[document.sectionIndexOf(selection.focus.blockIndex)]

private fun EditorState.updateSection(transform: (Section) -> Section): CommandResult {
    val index = document.sectionIndexOf(selection.focus.blockIndex)
    val sections = document.sections.toMutableList()
    sections[index] = transform(sections[index])
    return CommandResult(copy(document = document.copy(sections = sections)))
}

private fun orientation(id: String, title: String, value: Orientation): Command = command(
    id,
    title,
    toggle = { if (it.section().pageSetup.orientation == value) ToggleState.ON else ToggleState.OFF },
) { state, _ ->
    state.updateSection { it.copy(pageSetup = it.pageSetup.copy(orientation = value)) }
}

private fun Paragraph.isPageNumber() = runs.any { it.field == FieldType.PAGE_NUMBER }

/** Sustituye el texto del encabezado o pie y conserva el número de página. */
private fun rewrite(current: HeaderFooter?, text: String): HeaderFooter? {
    val numbers = current?.paragraphs.orEmpty().filter { it.isPageNumber() }
    val lines = if (text.isEmpty()) emptyList() else text.split('\n').map { Paragraph(listOfNotNull(
        it.takeIf(String::isNotEmpty)?.let(::Run),
    )) }
    val paragraphs = lines + numbers
    return if (paragraphs.isEmpty()) null else HeaderFooter(paragraphs)
}

private fun togglePageNumbers(footer: HeaderFooter?): HeaderFooter? {
    val paragraphs = footer?.paragraphs.orEmpty()
    val updated = if (paragraphs.any { it.isPageNumber() }) {
        paragraphs.filterNot { it.isPageNumber() }
    } else {
        paragraphs + Paragraph(
            runs = listOf(Run("1", field = FieldType.PAGE_NUMBER)),
            properties = ParagraphProperties(alignment = Alignment.CENTER),
        )
    }
    return if (updated.isEmpty()) null else HeaderFooter(updated)
}

internal fun layoutCommands(): List<Command> = listOf(
    command("layout.pageSetup", "Configurar página") { state, args ->
        val setup = args.expect<CommandArgs.Page>().setup
        state.updateSection { it.copy(pageSetup = setup) }
    },
    orientation("layout.portrait", "Orientación vertical", Orientation.PORTRAIT),
    orientation("layout.landscape", "Orientación horizontal", Orientation.LANDSCAPE),
    command("layout.header", "Editar encabezado") { state, args ->
        val text = args.expect<CommandArgs.Text>().value
        state.updateSection { it.copy(header = rewrite(it.header, text)) }
    },
    command("layout.footer", "Editar pie de página") { state, args ->
        val text = args.expect<CommandArgs.Text>().value
        state.updateSection { it.copy(footer = rewrite(it.footer, text)) }
    },
    command(
        "layout.pageNumbers",
        "Números de página",
        toggle = { state ->
            val on = state.section().footer?.paragraphs?.any { it.isPageNumber() } == true
            if (on) ToggleState.ON else ToggleState.OFF
        },
    ) { state, _ ->
        state.updateSection { it.copy(footer = togglePageNumbers(it.footer)) }
    },
)
