package com.amaranto.data.documents

import com.amaranto.data.word.WordNames
import kotlin.test.Test
import kotlin.test.assertEquals

class WordNamesTest {

    @Test
    fun elNombreDeArchivoSeLimpia() {
        assertEquals("Informe 2026.docx", WordNames.fileName("Informe 2026"))
        assertEquals("a-b-c- d.docx", WordNames.fileName("a/b\\c: d"))
        assertEquals("oculto.docx", WordNames.fileName("..oculto"))
        assertEquals("Documento.docx", WordNames.fileName("   "))
        assertEquals(105, WordNames.fileName("x".repeat(500)).length)
    }

    @Test
    fun elNombreDelDocumentoSaleDelArchivo() {
        assertEquals("Carta", WordNames.title("Carta.DOCX"))
        assertEquals("notas.txt", WordNames.title("notas.txt"))
        assertEquals("Documento importado", WordNames.title(".docx"))
        assertEquals("Documento importado", WordNames.title(null))
    }
}
