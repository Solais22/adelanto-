package com.amaranto.core.model.search

import com.amaranto.core.model.Document
import com.amaranto.core.model.edit.paragraphSpans
import com.amaranto.core.model.position.DocPosition
import com.amaranto.core.model.position.DocRange

data class SearchOptions(val regex: Boolean = false, val ignoreCase: Boolean = true, val wholeWord: Boolean = false)

/** Coincidencia dentro de un párrafo. [groups] contiene el grupo 0 y los capturados. */
data class SearchMatch(val range: DocRange, val groups: List<String>)

object TextSearch {
    private const val WORD = "[\\p{L}\\p{M}\\p{N}_]"

    /** Devuelve null si la consulta está vacía o la expresión regular no es válida. */
    fun compile(query: String, options: SearchOptions): Regex? {
        if (query.isEmpty()) return null
        var pattern = if (options.regex) query else Regex.escape(query)
        if (options.wholeWord) pattern = "(?<!$WORD)(?:$pattern)(?!$WORD)"
        val flags = if (options.ignoreCase) setOf(RegexOption.IGNORE_CASE) else emptySet()
        return try {
            Regex(pattern, flags)
        } catch (e: IllegalArgumentException) {
            null
        }
    }

    /** Busca en el cuerpo y en las celdas. Las coincidencias vacías se omiten. */
    fun find(document: Document, regex: Regex): List<SearchMatch> {
        val all = DocRange(document.startPosition.copy(cell = null), DocPosition(
            document.blockCount - 1,
            document.block(document.blockCount - 1).positionLength,
        ))
        return document.paragraphSpans(all).flatMap { span ->
            val text = span.paragraph.text
            regex.findAll(text).filter { it.value.isNotEmpty() }.map { match ->
                val start = text.codePointCount(0, match.range.first)
                val end = start + match.value.codePointCount(0, match.value.length)
                SearchMatch(
                    DocRange(span.position.copy(offset = start), span.position.copy(offset = end)),
                    match.groupValues,
                )
            }.toList()
        }
    }

    /** Texto de reemplazo: en modo regex admite `$1`…`$9`, y `\` escapa el carácter siguiente. */
    fun expand(replacement: String, match: SearchMatch, options: SearchOptions): String {
        if (!options.regex) return replacement
        val result = StringBuilder()
        var i = 0
        while (i < replacement.length) {
            val c = replacement[i]
            val next = replacement.getOrNull(i + 1)
            when {
                c == '\\' && next != null -> { result.append(next); i += 2 }
                c == '$' && next != null && next in '0'..'9' -> {
                    result.append(match.groups.getOrElse(next - '0') { "" })
                    i += 2
                }
                else -> { result.append(c); i++ }
            }
        }
        return result.toString()
    }
}
