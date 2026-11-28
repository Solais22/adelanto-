package com.adelanto.core.engine.command

import java.text.Normalizer

/** Catálogo de comandos con búsqueda por id y por nombre. */
class CommandRegistry(commands: List<Command>) {
    private val byId: Map<String, Command> = LinkedHashMap<String, Command>().apply {
        for (command in commands) {
            require(put(command.id, command) == null) { "Id de comando repetido: ${command.id}" }
        }
    }

    val all: Collection<Command> get() = byId.values

    operator fun get(id: String): Command? = byId[id]

    fun require(id: String): Command = requireNotNull(byId[id]) { "No existe el comando $id" }

    fun byShortcut(shortcut: String): Command? = all.firstOrNull { it.shortcut.equals(shortcut, ignoreCase = true) }

    /** Busca todas las palabras de [query] sin distinguir mayúsculas ni acentos. */
    fun search(query: String): List<Command> {
        val words = fold(query).split(' ').filter { it.isNotEmpty() }
        if (words.isEmpty()) return all.toList()
        val first = words.first()
        return all.filter { command ->
            val haystack = fold(command.title) + " " + fold(command.id)
            words.all { it in haystack }
        }.sortedWith(compareBy({ !fold(it.title).startsWith(first) }, { it.title }))
    }

    private fun fold(text: String): String =
        Normalizer.normalize(text, Normalizer.Form.NFD).replace(MARKS, "").lowercase()

    private companion object {
        val MARKS = Regex("\\p{Mn}+")
    }
}
