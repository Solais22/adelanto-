package com.amaranto.data.model

import java.time.Instant

/** Color de etiqueta con el que se distingue un documento en las listas. */
enum class DocumentColor { Blue, Orange, Green, Violet, Pink }

/** Lo que las listas necesitan saber de un documento, sin cargar su contenido. */
data class DocumentSummary(
    val id: String,
    val title: String,
    val pageCount: Int,
    val updatedAt: Instant,
    val color: DocumentColor,
    val favorite: Boolean = false,
    val shared: Boolean = false,
    val isTemplate: Boolean = false,
    /** Cuándo llegó a la papelera; null si no está en ella. */
    val trashedAt: Instant? = null,
)
