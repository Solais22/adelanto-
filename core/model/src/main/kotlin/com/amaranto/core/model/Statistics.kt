package com.amaranto.core.model

import com.amaranto.core.model.edit.paragraphSpans
import com.amaranto.core.model.position.DocPosition
import com.amaranto.core.model.position.DocRange
import com.amaranto.core.model.text.substringByCodePoints

/** Cuentas de un texto. Los encabezados y pies de página no entran. */
data class TextStatistics(
    val words: Int = 0,
    val characters: Int = 0,
    val charactersWithoutSpaces: Int = 0,
    val paragraphs: Int = 0,
) {
    companion object {
        /** Las cuentas de todo el cuerpo, celdas de tabla incluidas. */
        fun of(document: Document): TextStatistics = of(
            document,
            DocRange(
                DocPosition(0, 0),
                DocPosition(document.blockCount - 1, document.block(document.blockCount - 1).positionLength),
            ),
        )

        /** Las cuentas de lo que hay dentro de [range]. */
        fun of(document: Document, range: DocRange): TextStatistics {
            var words = 0
            var characters = 0
            var visible = 0
            var paragraphs = 0
            for (span in document.paragraphSpans(range)) {
                if (span.start >= span.end) continue
                val text = span.paragraph.text.substringByCodePoints(span.start, span.end)
                var inWord = false
                var counted = false
                text.codePoints().forEach { point ->
                    characters++
                    val space = Character.isWhitespace(point) || Character.isSpaceChar(point)
                    if (!space) visible++
                    if (space) {
                        inWord = false
                        counted = false
                    } else {
                        inWord = true
                    }
                    // Un guion o un signo sueltos no son una palabra.
                    if (inWord && !counted && Character.isLetterOrDigit(point)) {
                        words++
                        counted = true
                    }
                }
                if (text.isNotBlank()) paragraphs++
            }
            return TextStatistics(words, characters, visible, paragraphs)
        }
    }
}
