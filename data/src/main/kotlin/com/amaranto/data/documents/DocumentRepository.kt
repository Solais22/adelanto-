package com.amaranto.data.documents

import com.amaranto.core.model.Document
import com.amaranto.data.model.DocumentSummary
import com.amaranto.data.model.TemplateKind
import kotlinx.coroutines.flow.Flow

/**
 * Documentos del usuario. En la Entrega 1 los datos son de ejemplo y viven en memoria;
 * la base de datos llega con el guardado automático sin que cambie esta interfaz.
 */
interface DocumentRepository {
    /** Documentos fuera de la papelera, del más reciente al más antiguo. */
    val documents: Flow<List<DocumentSummary>>

    /** Crea un documento a partir de una plantilla y devuelve su identificador. */
    suspend fun create(template: TemplateKind): String

    suspend fun rename(id: String, title: String)

    suspend fun duplicate(id: String)

    suspend fun setFavorite(id: String, favorite: Boolean)

    suspend fun moveToTrash(id: String)

    suspend fun restore(id: String)

    /** Contenido de un documento, o null si no existe. */
    suspend fun content(id: String): Document?

    /**
     * Guarda el contenido y las páginas que ocupa. La fecha de modificación solo cambia si el
     * contenido es distinto del guardado.
     */
    suspend fun saveContent(id: String, content: Document, pageCount: Int)
}
