package com.amaranto.feature.library

import com.amaranto.data.model.DocumentSummary
import java.time.Instant

data class LibraryUiState(
    /** Falso hasta que se ha leído el índice: así no se anuncia una lista vacía antes de tiempo. */
    val loaded: Boolean = false,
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
