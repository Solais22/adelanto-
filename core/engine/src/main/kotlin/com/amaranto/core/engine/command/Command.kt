package com.amaranto.core.engine.command

import com.amaranto.core.engine.EditorState

/** Estado de un control derivado de la selección. */
enum class ToggleState { OFF, ON, MIXED }

data class CommandState(
    val enabled: Boolean,
    val toggle: ToggleState = ToggleState.OFF,
    /** Valor actual (fuente, tamaño, estilo…) cuando toda la selección comparte uno. */
    val value: String? = null,
    val mixed: Boolean = false,
)

/** Indica cómo puede agruparse un cambio en el historial. */
sealed interface Grouping {
    data object None : Grouping
    data class Typing(val text: String) : Grouping
    data object Deleting : Grouping
}

data class CommandResult(
    val state: EditorState,
    val grouping: Grouping = Grouping.None,
    /** Segundo cambio que se deshace por separado (p. ej. el autoformato de listas). */
    val followUp: EditorState? = null,
    /** Solo deshacer y rehacer lo ponen en false. */
    val recordsHistory: Boolean = true,
)

/**
 * Acción con identificador único, reutilizable desde botones, atajos, menús, buscador y macros.
 * [execute] no modifica nada: devuelve un estado nuevo, o null si no hay nada que hacer.
 */
abstract class Command(val id: String, val title: String, val shortcut: String? = null) {
    open fun isEnabled(state: EditorState): Boolean = true

    open fun toggleState(state: EditorState): ToggleState = ToggleState.OFF

    /** Valores presentes en la selección; más de uno significa "mixto". */
    open fun values(state: EditorState): Set<String> = emptySet()

    abstract fun execute(state: EditorState, args: CommandArgs): CommandResult?

    fun state(state: EditorState): CommandState {
        val enabled = isEnabled(state)
        if (!enabled) return CommandState(false)
        val values = values(state)
        return CommandState(true, toggleState(state), values.singleOrNull(), values.size > 1)
    }
}

/** Crea un comando a partir de funciones. */
fun command(
    id: String,
    title: String,
    shortcut: String? = null,
    enabled: (EditorState) -> Boolean = { true },
    toggle: (EditorState) -> ToggleState = { ToggleState.OFF },
    values: (EditorState) -> Set<String> = { emptySet() },
    execute: (EditorState, CommandArgs) -> CommandResult?,
): Command = object : Command(id, title, shortcut) {
    override fun isEnabled(state: EditorState) = enabled(state)
    override fun toggleState(state: EditorState) = toggle(state)
    override fun values(state: EditorState) = values(state)
    override fun execute(state: EditorState, args: CommandArgs) = execute(state, args)
}

/** ON si todos cumplen, OFF si ninguno y MIXED en otro caso. */
fun <T> Collection<T>.toggleOf(predicate: (T) -> Boolean): ToggleState {
    val matches = count(predicate)
    return when {
        matches == 0 -> ToggleState.OFF
        matches == size -> ToggleState.ON
        else -> ToggleState.MIXED
    }
}
