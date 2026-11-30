package com.amaranto.data.documents

import kotlinx.coroutines.flow.Flow

/** Ficha de un documento en el índice. [color] es el nombre de un `DocumentColor`. */
data class DocumentRecord(
    val id: String,
    val title: String,
    val pageCount: Int,
    val updatedAtMillis: Long,
    val color: String,
    val favorite: Boolean = false,
    /** Cuándo se envió a la papelera; null si no está en ella. */
    val trashedAtMillis: Long? = null,
)

/** Índice de los documentos guardados. En el teléfono es una base de datos Room. */
interface DocumentIndex {
    /** Todas las fichas, también las de la papelera, en cualquier orden. */
    val records: Flow<List<DocumentRecord>>

    suspend fun all(): List<DocumentRecord>

    suspend fun find(id: String): DocumentRecord?

    /** Añade la ficha o sustituye la del mismo identificador. */
    suspend fun put(record: DocumentRecord)

    suspend fun remove(id: String)
}
