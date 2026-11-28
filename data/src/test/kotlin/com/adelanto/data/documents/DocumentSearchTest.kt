package com.adelanto.data.documents

import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DocumentSearchTest {

    private val documents = sampleDocuments(Instant.parse("2026-11-28T18:00:00Z"))

    @Test
    fun ignoraAcentosYMayusculas() {
        assertEquals(listOf("curriculum"), documents.matching("CURRICULUM").map { it.id })
        assertEquals(listOf("planeacion-semanal"), documents.matching(" planeación ").map { it.id })
    }

    @Test
    fun busquedaVaciaDevuelveTodo() {
        assertEquals(documents, documents.matching("   "))
    }

    @Test
    fun sinCoincidencias() {
        assertTrue(documents.matching("zzz").isEmpty())
    }
}
