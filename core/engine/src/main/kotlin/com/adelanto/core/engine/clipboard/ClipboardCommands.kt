package com.adelanto.core.engine.clipboard

import com.adelanto.core.engine.EditorState
import com.adelanto.core.engine.command.Command
import com.adelanto.core.engine.command.CommandArgs
import com.adelanto.core.engine.command.CommandResult
import com.adelanto.core.engine.command.command
import com.adelanto.core.engine.text.type
import com.adelanto.core.model.edit.extract
import com.adelanto.core.model.edit.insertFragment

private fun EditorState.copied(): EditorState = copy(clipboard = document.extract(selection.range))

/**
 * Pega con formato ([CommandArgs.Fragment] o el portapapeles interno) o como texto sin
 * formato ([CommandArgs.Text]).
 */
private fun paste(state: EditorState, args: CommandArgs): CommandResult? {
    val blocks = when (args) {
        is CommandArgs.Text -> return if (args.value.isEmpty()) null else CommandResult(state.type(args.value))
        is CommandArgs.Fragment -> args.blocks
        else -> state.clipboard
    }
    if (blocks.isEmpty()) return null
    val base = state.deleteSelection()
    return CommandResult(base.after(base.document.insertFragment(base.selection.start, blocks)))
}

internal fun clipboardCommands(): List<Command> = listOf(
    command("edit.copy", "Copiar", "Ctrl+C", enabled = { !it.selection.isCollapsed }) { state, _ ->
        CommandResult(state.copied())
    },
    command("edit.cut", "Cortar", "Ctrl+X", enabled = { !it.selection.isCollapsed }) { state, _ ->
        CommandResult(state.copied().deleteSelection())
    },
    command("edit.paste", "Pegar", "Ctrl+V", execute = ::paste),
)
