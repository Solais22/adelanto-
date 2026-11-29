package com.amaranto.data.documents

import com.amaranto.data.model.DocumentColor
import com.amaranto.data.model.DocumentSummary
import java.time.Duration
import java.time.Instant

/** Datos de ejemplo de las pantallas de referencia, con fechas relativas a [now]. */
fun sampleDocuments(now: Instant): List<DocumentSummary> {
    fun daysAgo(days: Long) = now.minus(Duration.ofDays(days))
    return listOf(
        DocumentSummary(
            id = "informe-final",
            title = "Informe final",
            pageCount = 12,
            updatedAt = now.minus(Duration.ofMinutes(5)),
            color = DocumentColor.Blue,
            favorite = true,
        ),
        DocumentSummary("curriculum", "Currículum", 2, daysAgo(1), DocumentColor.Orange, favorite = true),
        DocumentSummary("ensayo-clase", "Ensayo de clase", 4, daysAgo(3), DocumentColor.Green),
        DocumentSummary("carta-formal", "Carta formal", 1, daysAgo(4), DocumentColor.Violet),
        DocumentSummary(
            id = "planeacion-semanal",
            title = "Planeación semanal",
            pageCount = 3,
            updatedAt = daysAgo(7),
            color = DocumentColor.Pink,
            shared = true,
            isTemplate = true,
        ),
        DocumentSummary("notas-lectura", "Notas de lectura", 50, daysAgo(9), DocumentColor.Blue),
        DocumentSummary("presupuesto", "Presupuesto", 2, daysAgo(13), DocumentColor.Orange, shared = true),
    )
}
