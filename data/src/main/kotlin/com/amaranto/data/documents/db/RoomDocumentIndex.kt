package com.amaranto.data.documents.db

import com.amaranto.data.documents.DocumentIndex
import com.amaranto.data.documents.DocumentRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** El índice de documentos sobre Room. */
class RoomDocumentIndex(private val dao: DocumentDao) : DocumentIndex {

    override val records: Flow<List<DocumentRecord>> =
        dao.observe().map { rows -> rows.map { it.record() } }

    override suspend fun all(): List<DocumentRecord> = dao.all().map { it.record() }

    override suspend fun find(id: String): DocumentRecord? = dao.find(id)?.record()

    override suspend fun put(record: DocumentRecord) = dao.put(
        DocumentEntity(
            id = record.id,
            title = record.title,
            pageCount = record.pageCount,
            updatedAtMillis = record.updatedAtMillis,
            color = record.color,
            favorite = record.favorite,
            trashedAtMillis = record.trashedAtMillis,
        ),
    )

    override suspend fun remove(id: String) = dao.remove(id)

    private fun DocumentEntity.record() = DocumentRecord(
        id, title, pageCount, updatedAtMillis, color, favorite, trashedAtMillis,
    )
}
