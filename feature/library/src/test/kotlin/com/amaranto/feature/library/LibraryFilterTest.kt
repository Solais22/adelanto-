package com.amaranto.feature.library

import com.amaranto.data.documents.sampleDocuments
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LibraryFilterTest {

    private val documents = sampleDocuments(Instant.parse("2026-11-28T18:00:00Z"))

    @Test
    fun cadaChipFiltraPorSuMarca() {
        assertEquals(documents, documents.filteredBy(LibraryFilter.All))
        assertTrue(documents.filteredBy(LibraryFilter.Favorites).all { it.favorite })
        assertEquals(2, documents.filteredBy(LibraryFilter.Favorites).size)
        assertEquals(2, documents.filteredBy(LibraryFilter.Shared).size)
        assertEquals(
            listOf("planeacion-semanal"),
            documents.filteredBy(LibraryFilter.Templates).map { it.id },
        )
    }

    @Test
    fun laPapeleraSoloMuestraLoDesechado() {
        val trashed = documents.first().copy(trashedAt = Instant.parse("2026-11-28T00:00:00Z"))
        assertEquals(listOf(trashed), (documents + trashed).filteredBy(LibraryFilter.Trash))
    }

    @Test
    fun losDiasEnLaPapeleraSeCuentanHaciaArriba() {
        val arrived = Instant.parse("2026-11-01T10:00:00Z")
        assertEquals(30, daysLeftInTrash(arrived, arrived))
        assertEquals(30, daysLeftInTrash(arrived, arrived.plusSeconds(3_600)))
        assertEquals(29, daysLeftInTrash(arrived, arrived.plusSeconds(86_400)))
        assertEquals(1, daysLeftInTrash(arrived, arrived.plusSeconds(86_400L * 29 + 1)))
        assertEquals(1, daysLeftInTrash(arrived, arrived.plusSeconds(86_400L * 40)))
    }
}
