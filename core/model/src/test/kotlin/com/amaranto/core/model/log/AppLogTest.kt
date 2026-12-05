package com.amaranto.core.model.log

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AppLogTest {
    private var now = 1_000L
    private val written = ArrayList<LogEntry>()
    private var cleared = false

    @BeforeTest
    fun prepare() {
        AppLog.clear()
        AppLog.clock = { now++ }
        AppLog.sink = object : LogSink {
            override fun write(entry: LogEntry) { written.add(entry) }
            override fun clear() { cleared = true }
        }
    }

    @AfterTest
    fun restore() {
        AppLog.sink = null
        AppLog.clock = System::currentTimeMillis
        AppLog.clear()
    }

    @Test
    fun `una anotacion queda en memoria y se manda al destino`() {
        AppLog.i("Archivo", "Guardado")
        assertEquals(listOf("Guardado"), AppLog.snapshot().map { it.message })
        assertEquals(1, written.size)
        assertEquals(LogLevel.INFO, written.single().level)
    }

    @Test
    fun `un error trae su traza recortada`() {
        AppLog.e("Archivo", "No se pudo", IllegalStateException("roto"))
        val message = AppLog.snapshot().single().message
        assertTrue(message.startsWith("No se pudo\n"))
        assertTrue("IllegalStateException" in message)
        assertTrue(message.lines().size <= 15)
    }

    @Test
    fun `solo se conservan las ultimas anotaciones`() {
        repeat(AppLog.Capacity + 25) { AppLog.d("T", "n$it") }
        val all = AppLog.snapshot()
        assertEquals(AppLog.Capacity, all.size)
        assertEquals("n25", all.first().message)
    }

    @Test
    fun `codificar y decodificar conserva saltos de linea y barras`() {
        val entry = LogEntry(5, LogLevel.WARN, "Tag", "a|b\\c\nsegunda")
        assertEquals(entry, AppLog.decode(AppLog.encode(entry)))
        assertTrue('\n' !in AppLog.encode(entry))
    }

    @Test
    fun `una linea danada se ignora`() {
        assertNull(AppLog.decode("basura"))
        assertNull(AppLog.decode("x|E|T|m"))
        assertNull(AppLog.decode("5|Z|T|m"))
    }

    @Test
    fun `restaurar pone lo anterior antes y en orden`() {
        AppLog.i("T", "actual")
        AppLog.restore(listOf(LogEntry(1, LogLevel.INFO, "T", "viejo")))
        assertEquals(listOf("viejo", "actual"), AppLog.snapshot().map { it.message })
    }

    @Test
    fun `borrar vacia la memoria y el destino y avisa`() {
        var notices = 0
        val stop = AppLog.listen { notices++ }
        AppLog.i("T", "x")
        AppLog.clear()
        stop()
        AppLog.i("T", "y")
        assertTrue(cleared)
        assertEquals(2, notices)
        assertEquals(listOf("y"), AppLog.snapshot().map { it.message })
    }

    @Test
    fun `la etiqueta no puede romper el formato`() {
        AppLog.i("a|b\nc", "m")
        assertEquals("a/b c", AppLog.snapshot().single().tag)
    }
}
