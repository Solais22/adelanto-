package com.amaranto.core.model.review

import com.amaranto.core.model.Document
import com.amaranto.core.model.block.Block
import com.amaranto.core.model.block.Paragraph
import com.amaranto.core.model.block.Table
import com.amaranto.core.model.block.normalizeRuns
import com.amaranto.core.model.edit.paragraphSpans
import com.amaranto.core.model.edit.replaceParagraph
import com.amaranto.core.model.page.HeaderFooter
import com.amaranto.core.model.position.DocRange

/** Número para el siguiente cambio controlado: mayor que todos los que ya hay. */
fun Document.nextRevisionId(): Int = (revisions().maxOfOrNull { it.revision.id } ?: 0) + 1

/** Número para el siguiente comentario. */
fun Document.nextCommentId(): Int = (comments.keys.maxOrNull() ?: 0) + 1

/** Aplica [transform] a todos los párrafos: cuerpo, celdas, encabezados y pies. */
fun Document.mapParagraphs(transform: (Paragraph) -> Paragraph): Document {
    fun container(blocks: List<Block>): List<Block> = blocks.map { block ->
        when (block) {
            is Paragraph -> transform(block)
            is Table -> block.copy(
                rows = block.rows.map { row -> row.copy(cells = row.cells.map { it.copy(blocks = container(it.blocks)) }) },
            )
            else -> block
        }
    }
    fun side(value: HeaderFooter?) =
        value?.copy(paragraphs = value.paragraphs.map(transform))
    return copy(
        sections = sections.map { it.copy(blocks = container(it.blocks), header = side(it.header), footer = side(it.footer)) },
    )
}

/** Añade [comment] sobre el texto de [range]. Sin texto seleccionado no hace nada. */
fun Document.addComment(range: DocRange, comment: Comment): Document {
    var result = this
    var anchored = false
    for (span in paragraphSpans(range)) {
        if (span.start >= span.end) continue
        anchored = true
        val updated = span.paragraph.mapRuns(span.start, span.end) { run ->
            run.copy(annotations = run.annotations.copy(commentIds = run.annotations.commentIds + comment.id))
        }
        result = result.replaceParagraph(span.position, updated)
    }
    return if (anchored) result.copy(comments = result.comments + (comment.id to comment)) else this
}

/** Quita el comentario [id] y su marca en el texto. */
fun Document.removeComment(id: Int): Document {
    if (id !in comments) return this
    val cleaned = mapParagraphs { paragraph ->
        if (paragraph.runs.none { id in it.annotations.commentIds }) {
            paragraph
        } else {
            paragraph.copy(
                runs = normalizeRuns(
                    paragraph.runs.map { run ->
                        if (id in run.annotations.commentIds) {
                            run.copy(annotations = run.annotations.copy(commentIds = run.annotations.commentIds - id))
                        } else {
                            run
                        }
                    },
                ),
            )
        }
    }
    return cleaned.copy(comments = comments - id)
}

/** Cambia el comentario [id] con [change], si existe. */
fun Document.updateComment(id: Int, change: (Comment) -> Comment): Document {
    val comment = comments[id] ?: return this
    return copy(comments = comments + (id to change(comment)))
}
