package com.amaranto.core.engine.references

import com.amaranto.core.engine.EditorState
import com.amaranto.core.model.position.Selection
import com.amaranto.core.engine.command.Command
import com.amaranto.core.engine.command.CommandArgs
import com.amaranto.core.engine.command.CommandResult
import com.amaranto.core.engine.command.command
import com.amaranto.core.engine.command.expect
import com.amaranto.core.model.block.Paragraph
import com.amaranto.core.model.block.Table
import com.amaranto.core.model.position.DocPosition
import com.amaranto.core.model.references.References

private fun EditorState.hasToc(): Boolean = References.tocRange(document) != null

internal fun referenceCommands(): List<Command> = listOf(
    command("references.insertToc", "Índice") { state, _ ->
        val (document, at) = References.insertToc(state.document, state.selection.end.blockIndex)
        CommandResult(state.copy(document = document, selection = Selection(DocPosition(at, 0)), typingFormat = null))
    },
    command("references.updateToc", "Actualizar índice", enabled = { it.hasToc() }) { state, _ ->
        References.updateToc(state.document)?.let { CommandResult(state.copy(document = it, typingFormat = null)) }
    },
    command("references.caption", "Insertar leyenda") { state, args ->
        val label = args.expect<CommandArgs.Text>().value
        if (label !in References.CaptionLabels) return@command null
        val top = state.selection.end.blockIndex
        val before = label == "Tabla" && state.document.block(top) is Table
        val (document, at) = References.insertCaption(state.document, top, label, before)
        val caption = document.block(at) as Paragraph
        CommandResult(
            state.copy(document = document, selection = Selection(DocPosition(at, caption.length)), typingFormat = null),
        )
    },
)
