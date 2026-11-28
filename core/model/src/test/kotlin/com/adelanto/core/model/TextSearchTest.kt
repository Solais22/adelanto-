package com.adelanto.core.model

import com.adelanto.core.model.search.SearchOptions
import com.adelanto.core.model.search.TextSearch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TextSearchTest {
    private val document = document("Árbol árbol arbolito", "😀 árbol")

    private fun find(query: String, options: SearchOptions = SearchOptions()) =
        TextSearch.find(document, TextSearch.compile(query, options)!!)

    @Test
    fun `sin distinguir mayusculas incluso con acentos`() {
        assertEquals(3, find("árbol").size)
        assertEquals(2, find("árbol", SearchOptions(ignoreCase = false)).size)
    }

    @Test
    fun `palabra completa`() {
        assertEquals(0, find("arbol", SearchOptions(wholeWord = true)).size)
        assertEquals(1, find("arbolito", SearchOptions(wholeWord = true)).size)
        assertEquals(3, find("árbol", SearchOptions(wholeWord = true)).size)
    }

    @Test
    fun `los offsets cuentan puntos de codigo`() {
        val last = find("árbol").last()
        assertEquals(at(1, 2), last.range.start)
        assertEquals(at(1, 7), last.range.end)
    }

    @Test
    fun `expresiones regulares y reemplazo con grupos`() {
        val options = SearchOptions(regex = true)
        val match = find("(ár)(bol)", options).first()
        assertEquals("bolÁr \$1 ", TextSearch.expand("\$2Ár \\\$1 \$9", match, options))
        assertEquals("\$1", TextSearch.expand("\$1", match, SearchOptions()))
        assertEquals("a\$", TextSearch.expand("a\$", match, options))
    }

    @Test
    fun `consultas no validas y coincidencias vacias`() {
        assertNull(TextSearch.compile("", SearchOptions()))
        assertNull(TextSearch.compile("(", SearchOptions(regex = true)))
        assertEquals(0, find("x*", SearchOptions(regex = true)).size)
        assertEquals(0, find("(", SearchOptions()).size)
    }
}
