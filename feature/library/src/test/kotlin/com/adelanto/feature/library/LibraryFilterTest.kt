package com.adelanto.feature.library

import com.adelanto.data.documents.sampleDocuments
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
}
