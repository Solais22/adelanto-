package com.adelanto.feature.library

import com.adelanto.data.model.DocumentSummary

enum class LibraryFilter(val label: String) {
    All("Todos"),
    Favorites("Favoritos"),
    Shared("Compartidos"),
    Templates("Plantillas"),
}

/** Documentos que corresponden al chip [filter]. */
fun List<DocumentSummary>.filteredBy(filter: LibraryFilter): List<DocumentSummary> = when (filter) {
    LibraryFilter.All -> this
    LibraryFilter.Favorites -> filter { it.favorite }
    LibraryFilter.Shared -> filter { it.shared }
    LibraryFilter.Templates -> filter { it.isTemplate }
}
