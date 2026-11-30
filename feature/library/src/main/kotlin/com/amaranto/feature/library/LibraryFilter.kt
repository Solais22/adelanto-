package com.amaranto.feature.library

import com.amaranto.data.documents.StoredDocumentRepository
import com.amaranto.data.model.DocumentSummary
import java.time.Duration
import java.time.Instant

enum class LibraryFilter(val label: String) {
    All("Todos"),
    Favorites("Favoritos"),
    Shared("Compartidos"),
    Templates("Plantillas"),
    Trash("Papelera"),
}

/** Documentos que corresponden al chip [filter]. */
fun List<DocumentSummary>.filteredBy(filter: LibraryFilter): List<DocumentSummary> = when (filter) {
    LibraryFilter.All -> this
    LibraryFilter.Favorites -> filter { it.favorite }
    LibraryFilter.Shared -> filter { it.shared }
    LibraryFilter.Templates -> filter { it.isTemplate }
    LibraryFilter.Trash -> filter { it.trashedAt != null }
}

/** Días que le quedan en la papelera a lo que llegó en [trashedAt]; como poco, 1. */
fun daysLeftInTrash(trashedAt: Instant, now: Instant): Long {
    val left = Duration.between(now, trashedAt.plus(StoredDocumentRepository.TrashRetention))
    // Se redondea hacia arriba: recién llegado quedan 30.
    return ((left.seconds + SecondsPerDay - 1) / SecondsPerDay).coerceAtLeast(1)
}

private const val SecondsPerDay = 86_400L
