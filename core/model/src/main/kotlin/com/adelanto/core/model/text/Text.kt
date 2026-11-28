package com.adelanto.core.model.text

/** Longitud en puntos de código: un emoji fuera del plano básico cuenta como 1. */
val String.codePointLength: Int get() = codePointCount(0, length)

/** Subcadena delimitada por offsets en puntos de código. */
fun String.substringByCodePoints(start: Int, end: Int = codePointLength): String {
    val from = offsetByCodePoints(0, start)
    val to = offsetByCodePoints(from, end - start)
    return substring(from, to)
}

/** Tramo [start, end) en puntos de código. */
data class TextSpan(val start: Int, val end: Int)

/**
 * Límites de grafema (lo que la persona percibe como un carácter): marcas combinantes,
 * selectores de variación, tonos de piel, secuencias ZWJ y banderas.
 * No cubre reglas de sílabas hangul ni índicas.
 */
object Graphemes {
    private const val ZWJ = 0x200D

    fun previousBoundary(text: String, offset: Int): Int {
        val cps = text.codePoints().toArray()
        var start = 0
        while (start < cps.size) {
            val end = clusterEnd(cps, start)
            if (end >= offset) return start
            start = end
        }
        return start
    }

    fun nextBoundary(text: String, offset: Int): Int {
        val cps = text.codePoints().toArray()
        var start = 0
        while (start < cps.size) {
            val end = clusterEnd(cps, start)
            if (end > offset) return end
            start = end
        }
        return cps.size
    }

    private fun clusterEnd(cps: IntArray, start: Int): Int {
        var i = start + 1
        if (cps[start] == '\r'.code && i < cps.size && cps[i] == '\n'.code) return i + 1
        if (isRegionalIndicator(cps[start]) && i < cps.size && isRegionalIndicator(cps[i])) i++
        while (i < cps.size) {
            i += when {
                cps[i] == ZWJ -> if (i + 1 < cps.size) 2 else 1
                isExtender(cps[i]) -> 1
                else -> break
            }
        }
        return i
    }

    private fun isRegionalIndicator(cp: Int) = cp in 0x1F1E6..0x1F1FF

    private fun isExtender(cp: Int): Boolean {
        val type = Character.getType(cp)
        return type == Character.NON_SPACING_MARK.toInt() ||
            type == Character.ENCLOSING_MARK.toInt() ||
            type == Character.COMBINING_SPACING_MARK.toInt() ||
            cp == 0x200C ||
            cp in 0xFE00..0xFE0F ||
            cp in 0x1F3FB..0x1F3FF ||
            cp in 0xE0020..0xE007F ||
            cp in 0xE0100..0xE01EF
    }
}

/** Cálculo de palabra y oración alrededor de un offset. */
object Boundaries {
    fun isWordCodePoint(cp: Int): Boolean =
        Character.isLetterOrDigit(cp) || cp == '_'.code ||
            Character.getType(cp) == Character.NON_SPACING_MARK.toInt()

    fun word(text: String, offset: Int): TextSpan {
        val cps = text.codePoints().toArray()
        if (cps.isEmpty()) return TextSpan(0, 0)
        var index = offset.coerceIn(0, cps.size - 1)
        // Con el cursor justo después de una palabra se selecciona esa palabra.
        if (!isWordCodePoint(cps[index]) && index > 0 && isWordCodePoint(cps[index - 1])) index--
        val kind = kindOf(cps[index])
        var start = index
        while (start > 0 && kindOf(cps[start - 1]) == kind) start--
        var end = index + 1
        while (end < cps.size && kindOf(cps[end]) == kind) end++
        return TextSpan(start, end)
    }

    fun sentence(text: String, offset: Int): TextSpan {
        val cps = text.codePoints().toArray()
        var start = 0
        var i = 0
        while (i < cps.size) {
            if (isTerminator(cps[i])) {
                var end = i + 1
                while (end < cps.size && (isTerminator(cps[end]) || isCloser(cps[end]))) end++
                if (end == cps.size || Character.isWhitespace(cps[end])) {
                    if (offset <= end) return TextSpan(start, end)
                    while (end < cps.size && Character.isWhitespace(cps[end])) end++
                    start = end
                }
                i = end
            } else {
                i++
            }
        }
        return TextSpan(start, cps.size)
    }

    private fun kindOf(cp: Int): Int = when {
        isWordCodePoint(cp) -> 0
        Character.isWhitespace(cp) -> 1
        else -> 2
    }

    private fun isTerminator(cp: Int) = cp == '.'.code || cp == '!'.code || cp == '?'.code || cp == '…'.code

    private fun isCloser(cp: Int) = cp == '"'.code || cp == '\''.code || cp == ')'.code || cp == '»'.code || cp == '”'.code
}
