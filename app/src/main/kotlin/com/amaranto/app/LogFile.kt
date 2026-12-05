package com.amaranto.app

import com.amaranto.core.model.log.AppLog
import com.amaranto.core.model.log.LogEntry
import com.amaranto.core.model.log.LogSink
import java.io.File

/**
 * Guarda el registro en un archivo del teléfono, una anotación por línea. Cuando pasa del
 * límite se queda con la mitad más reciente. Escribe en el mismo hilo que anota: son pocas
 * líneas y así un cierre inesperado no pierde la última.
 */
internal class LogFile(private val file: File) : LogSink {
    private var writes = 0

    @Synchronized
    override fun write(entry: LogEntry) {
        file.appendText(AppLog.encode(entry) + "\n")
        if (++writes % RotateCheckEvery == 0 && file.length() > MaxBytes) shrink()
    }

    @Synchronized
    override fun clear() {
        file.delete()
    }

    /** Las anotaciones de sesiones anteriores guardadas en el archivo. */
    @Synchronized
    fun read(): List<LogEntry> =
        if (file.exists()) file.readLines().mapNotNull(AppLog::decode) else emptyList()

    private fun shrink() {
        val lines = file.readLines()
        file.writeText(lines.drop(lines.size / 2).joinToString("\n", postfix = "\n"))
    }

    private companion object {
        const val MaxBytes = 256 * 1024L
        const val RotateCheckEvery = 25
    }
}
