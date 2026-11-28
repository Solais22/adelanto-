package com.adelanto.feature.library

import com.adelanto.data.model.DocumentSummary
import java.time.Instant

data class LibraryUiState(
    val filter: LibraryFilter = LibraryFilter.All,
    val query: String = "",
    val searching: Boolean = false,
    val documents: List<DocumentSummary> = emptyList(),
    val now: Instant = Instant.EPOCH,
    /** Documento cuyo menú contextual está abierto. */
    val selected: DocumentSummary? = null,
    /** Último documento enviado a la papelera, para poder deshacer. */
    val trashedId: String? = null,
    val documentToOpen: String? = null,
)
