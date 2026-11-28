package com.amaranto.core.model.position

/** Ubicación dentro de una tabla: fila, celda de la fila y bloque dentro de la celda. */
data class CellAddress(val row: Int, val cell: Int, val block: Int = 0) : Comparable<CellAddress> {
    override fun compareTo(other: CellAddress): Int =
        compareValuesBy(this, other, CellAddress::row, CellAddress::cell, CellAddress::block)
}

/**
 * Posición en el documento. [offset] se mide en puntos de código. [cell] extiende la posición
 * cuando está dentro de la tabla situada en [blockIndex].
 */
data class DocPosition(val blockIndex: Int, val offset: Int, val cell: CellAddress? = null) : Comparable<DocPosition> {
    /** Índice del bloque dentro de su contenedor (cuerpo o celda). */
    val localIndex: Int get() = cell?.block ?: blockIndex

    fun inSameContainer(other: DocPosition): Boolean {
        val mine = cell
        val theirs = other.cell
        if (mine == null || theirs == null) return mine == null && theirs == null
        return blockIndex == other.blockIndex && mine.row == theirs.row && mine.cell == theirs.cell
    }

    /** Otra posición del mismo contenedor. */
    fun at(localIndex: Int, offset: Int): DocPosition =
        if (cell == null) DocPosition(localIndex, offset)
        else DocPosition(blockIndex, offset, cell.copy(block = localIndex))

    override fun compareTo(other: DocPosition): Int {
        if (blockIndex != other.blockIndex) return blockIndex.compareTo(other.blockIndex)
        val mine = cell
        val theirs = other.cell
        return when {
            mine == null && theirs == null -> offset.compareTo(other.offset)
            // Fuera de la tabla, el offset 0 queda antes de las celdas y el 1 después.
            mine == null -> if (offset == 0) -1 else 1
            theirs == null -> if (other.offset == 0) 1 else -1
            mine != theirs -> mine.compareTo(theirs)
            else -> offset.compareTo(other.offset)
        }
    }
}

data class DocRange(val start: DocPosition, val end: DocPosition) {
    init {
        require(start <= end) { "El inicio del rango va después del final" }
    }

    val isEmpty: Boolean get() = start == end
}

/** Selección con ancla y foco. */
data class Selection(val anchor: DocPosition, val focus: DocPosition = anchor) {
    val isCollapsed: Boolean get() = anchor == focus
    val start: DocPosition get() = minOf(anchor, focus)
    val end: DocPosition get() = maxOf(anchor, focus)
    val range: DocRange get() = DocRange(start, end)

    companion object {
        fun caret(blockIndex: Int, offset: Int) = Selection(DocPosition(blockIndex, offset))

        fun of(range: DocRange) = Selection(range.start, range.end)
    }
}
