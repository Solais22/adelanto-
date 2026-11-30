package com.amaranto.data.documents

import com.amaranto.core.model.Document
import com.amaranto.data.model.DocumentSummary
import com.amaranto.data.model.TemplateKind
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** Repositorio de ejemplo para las pruebas: todo vive en memoria. */
class InMemoryDocumentRepository(
    private val clock: () -> Instant = Instant::now,
    initial: List<DocumentSummary> = sampleDocuments(clock()),
    private val contentFor: (DocumentSummary) -> Document = ::sampleContent,
) : DocumentRepository {

    /** [content] es null mientras nadie haya abierto ni guardado el documento. */
    private data class Entry(
        val summary: DocumentSummary,
        val trashedAt: Instant? = null,
        val content: Document? = null,
    )

    private val entries = MutableStateFlow(initial.map { Entry(it) })
    private var nextNumber = 1

    override val documents: Flow<List<DocumentSummary>> = entries.map { all ->
        all.filter { it.trashedAt == null }
            .map { it.summary }
            .sortedByDescending { it.updatedAt }
    }

    override val trash: Flow<List<DocumentSummary>> = entries.map { all ->
        all.filter { it.trashedAt != null }
            .sortedByDescending { it.trashedAt }
            .map { it.summary.copy(trashedAt = it.trashedAt) }
    }

    override suspend fun create(template: TemplateKind): String {
        val base = if (template == TemplateKind.Blank) "Documento sin título" else template.title
        val summary = DocumentSummary(
            id = newId(),
            title = uniqueTitle(base),
            pageCount = template.pageCount,
            updatedAt = clock(),
            color = template.color,
        )
        entries.update { it + Entry(summary) }
        return summary.id
    }

    override suspend fun rename(id: String, title: String) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        change(id) { entry ->
            if (entry.summary.title == clean) {
                entry
            } else {
                entry.copy(summary = entry.summary.copy(title = clean, updatedAt = clock()))
            }
        }
    }

    override suspend fun duplicate(id: String) {
        val source = entry(id) ?: return
        val original = source.summary
        val copy = original.copy(
            id = newId(),
            title = uniqueTitle("${original.title} (copia)"),
            updatedAt = clock(),
            favorite = false,
            shared = false,
        )
        entries.update { it + Entry(copy, content = source.content ?: contentFor(original)) }
    }

    override suspend fun setFavorite(id: String, favorite: Boolean) =
        change(id) { it.copy(summary = it.summary.copy(favorite = favorite)) }

    override suspend fun moveToTrash(id: String) =
        change(id) { it.copy(trashedAt = it.trashedAt ?: clock()) }

    override suspend fun restore(id: String) = change(id) { it.copy(trashedAt = null) }

    override suspend fun deleteForever(id: String) =
        entries.update { all -> all.filterNot { it.summary.id == id && it.trashedAt != null } }

    override suspend fun purgeExpired() {
        val limit = clock().minus(StoredDocumentRepository.TrashRetention)
        entries.update { all -> all.filterNot { it.trashedAt?.isAfter(limit) == false } }
    }

    override suspend fun content(id: String): Document? {
        val current = entry(id) ?: return null
        current.content?.let { return it }
        val created = contentFor(current.summary)
        change(id) { it.copy(content = it.content ?: created) }
        return entry(id)?.content
    }

    override suspend fun saveContent(id: String, content: Document, pageCount: Int) = change(id) { entry ->
        val modified = entry.content != null && entry.content != content
        entry.copy(
            content = content,
            summary = entry.summary.copy(
                pageCount = pageCount,
                updatedAt = if (modified) clock() else entry.summary.updatedAt,
            ),
        )
    }

    private fun entry(id: String): Entry? = entries.value.firstOrNull { it.summary.id == id }

    private fun change(id: String, transform: (Entry) -> Entry) {
        entries.update { all -> all.map { if (it.summary.id == id) transform(it) else it } }
    }

    private fun newId(): String = "documento-${nextNumber++}"

    /** Añade un número cuando ya hay un documento visible con ese nombre. */
    private fun uniqueTitle(base: String): String {
        val used = entries.value.filter { it.trashedAt == null }.map { it.summary.title }.toSet()
        if (base !in used) return base
        return generateSequence(2) { it + 1 }.map { "$base $it" }.first { it !in used }
    }
}
