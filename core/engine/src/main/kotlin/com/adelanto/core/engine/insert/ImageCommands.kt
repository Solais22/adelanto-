package com.adelanto.core.engine.insert

import com.adelanto.core.engine.EditorState
import com.adelanto.core.engine.command.Command
import com.adelanto.core.engine.command.CommandArgs
import com.adelanto.core.engine.command.CommandResult
import com.adelanto.core.engine.command.command
import com.adelanto.core.engine.command.expect
import com.adelanto.core.model.block.Image
import com.adelanto.core.model.block.PageBreak
import com.adelanto.core.model.block.Table
import com.adelanto.core.model.edit.placeBlock
import com.adelanto.core.model.position.DocPosition
import com.adelanto.core.model.position.Selection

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
