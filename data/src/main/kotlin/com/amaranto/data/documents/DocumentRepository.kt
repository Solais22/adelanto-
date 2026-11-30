package com.amaranto.data.documents

import com.amaranto.core.model.Document
import com.amaranto.data.model.DocumentSummary
import com.amaranto.data.model.TemplateKind
import kotlinx.coroutines.flow.Flow

/** Documentos del usuario. */
interface DocumentRepository {
    /** Documentos fuera de la papelera, del más reciente al más antiguo. */
    val documents: Flow<List<DocumentSummary>>

    /** Documentos de la papelera, del último en llegar al primero. */
    val trash: Flow<List<DocumentSummary>>

    /** Crea un documento a partir de una plantilla y devuelve su identificador. */
    suspend fun create(template: TemplateKind): String

    suspend fun rename(id: String, title: String)

    suspend fun duplicate(id: String)

    suspend fun setFavorite(id: String, favorite: Boolean)

    suspend fun moveToTrash(id: String)

    suspend fun restore(id: String)

    /** Borra sin vuelta atrás un documento que está en la papelera. */
    suspend fun deleteForever(id: String)

    /** Borra lo que lleva en la papelera más tiempo del permitido. */
    suspend fun purgeExpired()

    /**
     * Contenido de un documento, o null si no existe.
     *
     * @throws java.io.IOException si existe pero no se puede leer.
     */
    suspend fun content(id: String): Document?

    /**
     * Guarda el contenido y las páginas que ocupa. La fecha de modificación solo cambia si el
     * contenido es distinto del guardado.
     */
    suspend fun saveContent(id: String, content: Document, pageCount: Int)
}
