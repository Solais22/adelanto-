package com.amaranto.data.documents

import com.amaranto.core.model.Document
import com.amaranto.core.model.block.PageBreak
import com.amaranto.core.model.block.Paragraph
import com.amaranto.core.model.block.Run
import com.amaranto.data.model.TemplateKind
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

private val Now: Instant = Instant.parse("2026-11-28T18:00:00Z")

class InMemoryDocumentRepositoryTest {

    private var time = Now
    private val repository = InMemoryDocumentRepository(clock = { time })

    private suspend fun all() = repository.documents.first()
    private suspend fun byId(id: String) = all().first { it.id == id }

    @Test
    fun empiezaOrdenadoDelMasRecienteAlMasAntiguo() = runBlocking {
        val dates = all().map { it.updatedAt }
        assertEquals(dates.sortedDescending(), dates)
        assertEquals("informe-final", all().first().id)
    }

    @Test
    fun crearPoneElDocumentoPrimeroSinRepetirNombre() = runBlocking {
        time = Now.plusSeconds(60)
        val first = repository.create(TemplateKind.Blank)
        time = Now.plusSeconds(120)
        val second = repository.create(TemplateKind.Blank)
        assertEquals(second, all().first().id)
        assertEquals("Documento sin título", byId(first).title)
        assertEquals("Documento sin título 2", byId(second).title)
    }

    @Test
    fun crearDesdePlantillaCopiaSusDatos() = runBlocking {
        val id = repository.create(TemplateKind.Report)
        assertEquals("Informe", byId(id).title)
        assertEquals(TemplateKind.Report.pageCount, byId(id).pageCount)
        assertEquals(TemplateKind.Report.color, byId(id).color)
    }

    @Test
    fun cambiarNombreRecortaEIgnoraVacios() = runBlocking {
        time = Now.plusSeconds(60)
        repository.rename("curriculum", "  Mi CV  ")
        assertEquals("Mi CV", byId("curriculum").title)
        assertEquals(time, byId("curriculum").updatedAt)
        repository.rename("curriculum", "   ")
        assertEquals("Mi CV", byId("curriculum").title)
    }

    @Test
    fun guardarElMismoNombreNoCambiaLaFecha() = runBlocking {
        val before = byId("curriculum").updatedAt
        time = Now.plusSeconds(60)
        repository.rename("curriculum", "Currículum")
        assertEquals(before, byId("curriculum").updatedAt)
    }

    @Test
    fun duplicarNoHeredaFavoritoNiCompartido() = runBlocking {
        val before = all().map { it.id }.toSet()
        repository.duplicate("informe-final")
        val copy = all().single { it.id !in before }
        assertEquals("Informe final (copia)", copy.title)
        assertFalse(copy.favorite)
        assertFalse(copy.shared)
    }

    @Test
    fun duplicarAlgoQueNoExisteNoHaceNada() = runBlocking {
        val before = all()
        repository.duplicate("no-existe")
        assertEquals(before, all())
    }

    @Test
    fun papeleraYDeshacer() = runBlocking {
        repository.moveToTrash("carta-formal")
        assertTrue(all().none { it.id == "carta-formal" })
        repository.restore("carta-formal")
        assertTrue(all().any { it.id == "carta-formal" })
    }

    @Test
    fun marcarFavorito() = runBlocking {
        repository.setFavorite("carta-formal", true)
        assertTrue(byId("carta-formal").favorite)
    }

    @Test
    fun losEjemplosTienenElContenidoDeSuNumeroDePaginas() = runBlocking {
        for (summary in all()) {
            val content = checkNotNull(repository.content(summary.id))
            assertEquals(summary.pageCount - 1, content.blocks.count { it is PageBreak }, summary.id)
        }
        assertEquals(50, byId("notas-lectura").pageCount)
    }

    @Test
    fun unDocumentoNuevoEmpiezaEnBlanco() = runBlocking {
        val id = repository.create(TemplateKind.Blank)
        assertEquals(Document(), repository.content(id))
        assertNull(repository.content("no-existe"))
    }

    @Test
    fun guardarContenidoNuevoCambiaLaFechaYLasPaginas() = runBlocking {
        val original = checkNotNull(repository.content("curriculum"))
        val before = byId("curriculum").updatedAt
        time = Now.plusSeconds(60)
        repository.saveContent("curriculum", original, 3)
        assertEquals(before, byId("curriculum").updatedAt)
        assertEquals(3, byId("curriculum").pageCount)
        val edited = original.replaceBlock(0, Paragraph(listOf(Run("Otro texto"))))
        repository.saveContent("curriculum", edited, 2)
        assertEquals(time, byId("curriculum").updatedAt)
        assertEquals(edited, repository.content("curriculum"))
    }

    @Test
    fun duplicarCopiaElContenido() = runBlocking {
        val edited = Document().replaceBlock(0, Paragraph(listOf(Run("Mío"))))
        repository.content("curriculum")
        repository.saveContent("curriculum", edited, 1)
        val before = all().map { it.id }.toSet()
        repository.duplicate("curriculum")
        assertEquals(edited, repository.content(all().single { it.id !in before }.id))
    }

    @Test
    fun `cada plantilla trae contenido propio que se guarda y se vuelve a leer`() = runBlocking {
        for (template in TemplateKind.entries.filter { it != TemplateKind.Blank }) {
            val content = templateContent(template)
            assertTrue(content.blocks.size > 5, "${template.title} trae contenido")
            // Todos los estilos que usa existen en la hoja de estilos del documento.
            content.blocks.filterIsInstance<com.amaranto.core.model.block.Paragraph>().forEach {
                assertTrue(it.styleId in content.styles.styles, "${template.title}: estilo ${it.styleId}")
            }
            assertEquals(content, com.amaranto.core.model.io.DocumentCodec.decode(com.amaranto.core.model.io.DocumentCodec.encode(content)))
            val id = repository.create(template)
            assertEquals(content, repository.content(id))
        }
        val blank = repository.create(TemplateKind.Blank)
        assertEquals(1, repository.content(blank)?.blocks?.size)
    }
}
