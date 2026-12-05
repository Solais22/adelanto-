package com.amaranto.core.model.log

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.concurrent.CopyOnWriteArrayList

/** Gravedad de una anotación del registro. */
enum class LogLevel(val letter: Char, val label: String) {
    DEBUG('D', "Detalle"),
    INFO('I', "Info"),
    WARN('W', "Aviso"),
    ERROR('E', "Error"),
}

/** Una anotación: cuándo (milisegundos), qué gravedad, de qué parte de la app y qué pasó. */
data class LogEntry(val time: Long, val level: LogLevel, val tag: String, val message: String)

/** Dónde se guardan las anotaciones para que sobrevivan al cierre de la app. */
interface LogSink {
    fun write(entry: LogEntry)
    fun clear()
}

/**
 * Registro de actividad de la app, en memoria y con un destino opcional ([sink]) para guardarlo.
 * Sirve para dar retroalimentación: errores, cierres inesperados y pasos importantes. Nunca debe
 * recibir el contenido de los documentos.
 */
object AppLog {
    /** Cuántas anotaciones se conservan en memoria; las más viejas se descartan. */
    const val Capacity = 800

    /** Largo máximo de un mensaje y de las líneas de traza de un error. */
    private const val MaxMessage = 600
    private const val MaxTraceLines = 14

    private val lock = Any()
    private val entries = ArrayDeque<LogEntry>()
    private val listeners = CopyOnWriteArrayList<() -> Unit>()

    @Volatile
    var sink: LogSink? = null

    /** Reloj reemplazable para las pruebas. */
    @Volatile
    var clock: () -> Long = System::currentTimeMillis

    fun d(tag: String, message: String) = log(LogLevel.DEBUG, tag, message)
    fun i(tag: String, message: String) = log(LogLevel.INFO, tag, message)
    fun w(tag: String, message: String, error: Throwable? = null) = log(LogLevel.WARN, tag, message, error)
    fun e(tag: String, message: String, error: Throwable? = null) = log(LogLevel.ERROR, tag, message, error)

    fun log(level: LogLevel, tag: String, message: String, error: Throwable? = null) {
        val entry = LogEntry(clock(), level, cleanTag(tag), compose(message, error))
        synchronized(lock) {
            entries.addLast(entry)
            while (entries.size > Capacity) entries.removeFirst()
        }
        runCatching { sink?.write(entry) }
        notifyChanged()
    }

    /** Las anotaciones de ahora, de la más vieja a la más nueva. */
    fun snapshot(): List<LogEntry> = synchronized(lock) { entries.toList() }

    /** Añade anotaciones de una sesión anterior, antes de las actuales y en orden de tiempo. */
    fun restore(previous: List<LogEntry>) {
        synchronized(lock) {
            val merged = (previous + entries).sortedBy { it.time }.takeLast(Capacity)
            entries.clear()
            entries.addAll(merged)
        }
        notifyChanged()
    }

    fun clear() {
        synchronized(lock) { entries.clear() }
        runCatching { sink?.clear() }
        notifyChanged()
    }

    /** Avisa cuando cambia el registro. Devuelve la función que quita el aviso. */
    fun listen(listener: () -> Unit): () -> Unit {
        listeners.add(listener)
        return { listeners.remove(listener) }
    }

    private fun notifyChanged() = listeners.forEach { runCatching(it) }

    // --- Texto ---

    private val display = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS").withZone(ZoneId.systemDefault())

    /** Una anotación en una línea legible: `2026-12-04 22:31:05.123 E Archivo: mensaje`. */
    fun format(entry: LogEntry): String =
        "${display.format(Instant.ofEpochMilli(entry.time))} ${entry.level.letter} ${entry.tag}: ${entry.message}"

    /** Texto de varias anotaciones, una por línea. */
    fun render(list: List<LogEntry>): String = list.joinToString("\n") { format(it) }

    /** Una anotación en una sola línea de archivo, sin saltos de línea. */
    fun encode(entry: LogEntry): String =
        "${entry.time}|${entry.level.letter}|${entry.tag}|${escape(entry.message)}"

    /** Lo contrario de [encode]; null si la línea está dañada. */
    fun decode(line: String): LogEntry? {
        val parts = line.split('|', limit = 4)
        if (parts.size != 4) return null
        val time = parts[0].toLongOrNull() ?: return null
        val level = LogLevel.entries.firstOrNull { it.letter.toString() == parts[1] } ?: return null
        return LogEntry(time, level, parts[2], unescape(parts[3]))
    }

    private fun cleanTag(tag: String) = tag.replace('|', '/').replace('\n', ' ').take(24).ifBlank { "App" }

    private fun compose(message: String, error: Throwable?): String {
        val base = message.take(MaxMessage)
        if (error == null) return base
        val trace = error.stackTraceToString().lineSequence().take(MaxTraceLines).joinToString("\n")
        return "$base\n$trace"
    }

    private fun escape(text: String) = buildString {
        for (c in text) when (c) {
            '\\' -> append("\\\\")
            '\n' -> append("\\n")
            '\r' -> Unit
            else -> append(c)
        }
    }

    private fun unescape(text: String) = buildString {
        var i = 0
        while (i < text.length) {
            val c = text[i]
            if (c == '\\' && i + 1 < text.length) {
                append(if (text[i + 1] == 'n') '\n' else text[i + 1])
                i += 2
            } else {
                append(c)
                i++
            }
        }
    }
}
