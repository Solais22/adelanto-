package com.amaranto.core.engine.insert

import com.amaranto.core.engine.EditorState
import com.amaranto.core.engine.command.Command
import com.amaranto.core.engine.command.CommandArgs
import com.amaranto.core.engine.command.CommandResult
import com.amaranto.core.engine.command.command
import com.amaranto.core.engine.command.expect
import com.amaranto.core.model.block.Image
import com.amaranto.core.model.block.PageBreak
import com.amaranto.core.model.block.Paragraph
import com.amaranto.core.model.block.Table
import com.amaranto.core.model.edit.placeBlock
import com.amaranto.core.model.position.DocPosition
import com.amaranto.core.model.position.Selection

/** Imagen seleccionada (o junto a la que está el cursor). */
private fun EditorState.selectedImage(): Image? {
    val start = selection.start
    val end = selection.end
    if (!start.inSameContainer(end) || start.localIndex != end.localIndex) return null
    return document.blockAt(start) as? Image
}

/** Ancho útil en twips: el de la celda si el cursor está en una tabla, o el de la página. */
private fun EditorState.availableWidth(position: DocPosition): Int {
    val address = position.cell
        ?: return document.sections[document.sectionIndexOf(position.blockIndex)].pageSetup.contentWidth
    val table = document.block(position.blockIndex) as Table
    val first = table.rows[address.row].gridStart(address.cell)
    val span = table.cell(address.row, address.cell).gridSpan
    return table.columnWidths.subList(first, first + span).sum()
}

/** Inserta la imagen, la ajusta al ancho disponible y la deja seleccionada. */
private fun insertImage(state: EditorState, args: CommandArgs): CommandResult {
    val source = args.expect<CommandArgs.Picture>().image
    val base = state.deleteSelection()
    val position = base.selection.start
    val maximum = base.availableWidth(position)
    val image = if (source.width <= maximum) {
        source
    } else {
        val height = (source.height.toLong() * maximum / source.width).toInt()
        source.copy(width = maximum, height = maxOf(1, height))
    }
    val placed = base.document.placeBlock(position, image)
    val index = placed.position.localIndex - 1
    val selection = Selection(placed.position.at(index, 0), placed.position.at(index, 1))
    return CommandResult(base.copy(document = placed.document, selection = selection, typingFormat = null))
}

/**
 * Deja una página vacía donde está el cursor, con el cursor en ella: lo que había después
 * pasa a la página siguiente.
 */
private fun insertBlankPage(state: EditorState): CommandResult? {
    val base = state.deleteSelection()
    val position = base.selection.start
    if (position.cell != null) return null
    val index = position.localIndex
    // Al principio de una página basta con la hoja en blanco y su salto.
    val atTop = position.offset == 0 && (index == 0 || base.document.block(index - 1) == PageBreak)
    val (document, blank) = if (atTop) {
        base.document.replaceBlocks(index, index, listOf(Paragraph(), PageBreak)) to index
    } else {
        val placed = base.document.placeBlock(position, PageBreak)
        val after = placed.position.localIndex
        placed.document.replaceBlocks(after, after, listOf(Paragraph(), PageBreak)) to after
    }
    val cursor = Selection(DocPosition(blank, 0))
    return CommandResult(base.copy(document = document, selection = cursor, typingFormat = null))
}

private fun imageCommand(id: String, title: String, change: (Image, CommandArgs) -> Image): Command =
    command(id, title, enabled = { it.selectedImage() != null }) { state, args ->
        state.selectedImage()?.let { image ->
            val at = state.selection.start
            val updated = state.document.replaceInContainer(
                at, at.localIndex, at.localIndex + 1, listOf(change(image, args)),
            )
            CommandResult(state.copy(document = updated))
        }
    }

internal fun imageCommands(): List<Command> = listOf(
    command("insert.image", "Insertar imagen", execute = ::insertImage),
    command(
        "insert.pageBreak",
        "Salto de página",
        "Ctrl+Enter",
        enabled = { it.selection.start.cell == null && it.selection.end.cell == null },
    ) { state, _ ->
        val base = state.deleteSelection()
        val position = base.selection.start
        if (position.cell != null) null else CommandResult(base.after(base.document.placeBlock(position, PageBreak)))
    },
    command(
        "insert.blankPage",
        "Página en blanco",
        enabled = { it.selection.start.cell == null && it.selection.end.cell == null },
    ) { state, _ -> insertBlankPage(state) },
    imageCommand("image.resize", "Cambiar tamaño de imagen") { image, args ->
        val size = args.expect<CommandArgs.Size>()
        image.copy(width = size.width, height = size.height)
    },
    imageCommand("image.rotate", "Girar imagen") { image, args ->
        val degrees = (args as? CommandArgs.Number)?.value ?: 90
        image.copy(rotationDegrees = Math.floorMod(image.rotationDegrees + degrees, 360))
    },
    imageCommand("image.crop", "Recortar imagen") { image, args ->
        image.copy(crop = args.expect<CommandArgs.Cropping>().crop)
    },
    imageCommand("image.wrap", "Ajuste de texto") { image, args ->
        image.copy(wrap = args.expect<CommandArgs.Wrapping>().wrap)
    },
    imageCommand("image.altText", "Texto alternativo") { image, args ->
        image.copy(altText = args.expect<CommandArgs.Text>().value)
    },
)
