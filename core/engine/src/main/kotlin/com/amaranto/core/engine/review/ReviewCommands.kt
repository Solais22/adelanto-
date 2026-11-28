package com.amaranto.core.engine.review

import com.amaranto.core.engine.EditorState
import com.amaranto.core.engine.command.Command
import com.amaranto.core.engine.command.CommandArgs
import com.amaranto.core.engine.command.CommandResult
import com.amaranto.core.engine.command.command
import com.amaranto.core.engine.command.expect
import com.amaranto.core.model.review.hasRevisions
import com.amaranto.core.model.review.resolveRevisions

private fun EditorState.resolve(accept: Boolean, ids: Set<Int>?): CommandResult =
    CommandResult(copy(document = document.resolveRevisions(accept, ids), typingFormat = null))

private fun reviewCommand(id: String, title: String, run: (EditorState, CommandArgs) -> CommandResult): Command =
    command(id, title, enabled = { it.document.hasRevisions() }, execute = run)

internal fun reviewCommands(): List<Command> = listOf(
    reviewCommand("review.acceptAll", "Aceptar todos los cambios") { state, _ -> state.resolve(true, null) },
    reviewCommand("review.rejectAll", "Rechazar todos los cambios") { state, _ -> state.resolve(false, null) },
    reviewCommand("review.accept", "Aceptar cambio") { state, args ->
        state.resolve(true, args.expect<CommandArgs.Revisions>().ids)
    },
    reviewCommand("review.reject", "Rechazar cambio") { state, args ->
        state.resolve(false, args.expect<CommandArgs.Revisions>().ids)
    },
)
