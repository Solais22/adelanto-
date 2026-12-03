package com.amaranto.core.engine

import com.amaranto.core.model.Document
import com.amaranto.core.model.block.Block
import com.amaranto.core.model.edit.EditResult
import com.amaranto.core.model.edit.ParagraphSpan
import com.amaranto.core.model.edit.deleteRange
import com.amaranto.core.model.edit.paragraphSpans
import com.amaranto.core.model.position.Selection
import com.amaranto.core.model.style.CharFormat
import com.amaranto.core.model.style.ParagraphProperties

/** Formato copiado con "copiar formato". */
data class FormatClipboard(
    val charFormat: CharFormat,
    val characterStyleId: String?,
    val paragraphStyleId: String,
    val paragraphProperties: ParagraphProperties,
)

/** Formato directo y estilo de carácter que llevará el próximo texto. */
data class TypingFormat(val format: CharFormat = CharFormat(), val styleId: String? = null)

/** Todo lo que necesita un comando para ejecutarse. */
data class EditorState(
    val document: Document = Document(),
    val selection: Selection = Selection(document.startPosition),
    /** Formato directo para el próximo texto, elegido sin selección. */
    val typingFormat: TypingFormat? = null,
    val clipboard: List<Block> = emptyList(),
    val formatClipboard: FormatClipboard? = null,
    /** Si está activo, escribir y borrar quedan como cambios controlados. */
    val trackChanges: Boolean = false,
    /** Nombre con el que se firman los cambios y comentarios nuevos. */
    val reviewer: String = "Autor",
) {
    /** Estado tras una edición, con el cursor donde indique el resultado. */
    fun after(result: EditResult): EditorState =
        copy(document = result.document, selection = Selection(result.position), typingFormat = null)

    /** Formato del cursor: el elegido a mano o el del texto que lo precede. */
    fun caretFormat(): TypingFormat? {
        typingFormat?.let { return it }
        val paragraph = document.paragraphAt(selection.start) ?: return null
        val run = paragraph.runAt(selection.start.offset)
        return TypingFormat(run?.format ?: paragraph.markFormat, run?.styleId)
    }

    /** Borra la selección si la hay. */
    fun deleteSelection(): EditorState =
        if (selection.isCollapsed) this else after(document.deleteRange(selection.range))

    /**
     * Párrafos a los que afecta un cambio de párrafo. Una selección que termina justo al
     * principio de un párrafo no lo incluye.
     */
    fun paragraphTargets(): List<ParagraphSpan> {
        val spans = document.paragraphSpans(selection.range)
        val last = spans.lastOrNull()
        return if (spans.size > 1 && !selection.isCollapsed && last != null && last.end == 0 &&
            last.paragraph.length > 0
        ) {
            spans.dropLast(1)
        } else {
            spans
        }
    }
}
