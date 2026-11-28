package com.adelanto.data.documents

import com.adelanto.data.model.TemplateKind
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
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
}
