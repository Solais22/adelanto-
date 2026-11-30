package com.amaranto.data.documents

import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.yield

private const val Short = 20L
private const val Never = 60_000L

class AutoSaverTest {

    private suspend fun AutoSaver<*>.awaitSaved() = withTimeout(5_000) { status.first { it == SaveStatus.SAVED } }

    @Test
    fun juntaLosCambiosSeguidosYGuardaElUltimo() = runBlocking {
        val written = mutableListOf<String>()
        val saver = AutoSaver<String>(this, Short) { written.add(it) }
        saver.changed("a")
        saver.changed("ab")
        assertEquals(SaveStatus.UNSAVED, saver.status.value)
        saver.awaitSaved()
        assertEquals(listOf("ab"), written)
    }

    @Test
    fun alSalirGuardaSinEsperar() = runBlocking {
        val written = mutableListOf<String>()
        val saver = AutoSaver<String>(this, Never) { written.add(it) }
        saver.changed("a")
        saver.flush().join()
        assertEquals(listOf("a"), written)
        assertEquals(SaveStatus.SAVED, saver.status.value)
        saver.flush().join()
        assertEquals(listOf("a"), written, "sin cambios no escribe")
    }

    @Test
    fun siFallaQuedaPendienteYReintenta() = runBlocking {
        var failures = 2
        val written = mutableListOf<String>()
        val saver = AutoSaver<String>(this, Short) {
            if (failures-- > 0) throw IOException("sin sitio")
            written.add(it)
        }
        saver.changed("a")
        saver.flush().join()
        assertEquals(SaveStatus.UNSAVED, saver.status.value)
        saver.awaitSaved()
        assertEquals(listOf("a"), written)
    }

    @Test
    fun loEscritoDuranteUnGuardadoSeGuardaDespues() = runBlocking {
        val gate = CompletableDeferred<Unit>()
        val written = mutableListOf<String>()
        val saver = AutoSaver<String>(this, Short) {
            if (it == "a") gate.await()
            written.add(it)
        }
        saver.changed("a")
        val first = saver.flush()
        yield()
        assertEquals(SaveStatus.SAVING, saver.status.value)
        saver.changed("b")
        delay(Short * 3)
        gate.complete(Unit)
        first.join()
        saver.awaitSaved()
        assertEquals(listOf("a", "b"), written)
    }
}
