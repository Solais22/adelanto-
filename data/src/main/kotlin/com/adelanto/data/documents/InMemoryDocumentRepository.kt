package com.adelanto.data.documents

import com.adelanto.data.model.DocumentSummary
import com.adelanto.data.model.TemplateKind
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** Repositorio de ejemplo: todo se pierde al cerrar la app. */
class InMemoryDocumentRepository(
    private val clock: () -> Instant = Instant::now,
    initial: List<DocumentSummary> = sampleDocuments(clock()),
) : DocumentRepository {

    private data class Entry(val summary: DocumentSummary, val trashed: Boolean = false)

    private val entries = MutableStateFlow(initial.map { Entry(it) })
    private var nextNumber = 1

    override val documents: Flow<List<DocumentSummary>> = entries.map { all ->
        all.filterNot { it.trashed }
            .map { it.summary }
            .sortedByDescending { it.updatedAt }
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
        val original = entries.value.firstOrNull { it.summary.id == id }?.summary ?: return
        val copy = original.copy(
            id = newId(),
            title = uniqueTitle("${original.title} (copia)"),
            updatedAt = clock(),
            favorite = false,
            shared = false,
        )
        entries.update { it + Entry(copy) }
    }

    override suspend fun setFavorite(id: String, favorite: Boolean) =
        change(id) { it.copy(summary = it.summary.copy(favorite = favorite)) }

    override suspend fun moveToTrash(id: String) = change(id) { it.copy(trashed = true) }

    override suspend fun restore(id: String) = change(id) { it.copy(trashed = false) }

    private fun change(id: String, transform: (Entry) -> Entry) {
        entries.update { all -> all.map { if (it.summary.id == id) transform(it) else it } }
    }

    private fun newId(): String = "documento-${nextNumber++}"

    /** Añade un número cuando ya hay un documento visible con ese nombre. */
    private fun uniqueTitle(base: String): String {
        val used = entries.value.filterNot { it.trashed }.map { it.summary.title }.toSet()
        if (base !in used) return base
        return generateSequence(2) { it + 1 }.map { "$base $it" }.first { it !in used }
    }
}
