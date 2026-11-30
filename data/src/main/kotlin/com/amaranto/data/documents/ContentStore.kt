package com.amaranto.data.documents

import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/**
 * Contenido de cada documento, un archivo por documento. Va fuera de la base de datos porque
 * Android no puede leer filas de más de unos 2 MB y un documento largo puede pasarlos.
 *
 * Las llamadas bloquean: se hacen fuera del hilo principal.
 */
class ContentStore(private val directory: File) {

    /** El contenido guardado, o null si no hay ninguno. */
    @Throws(IOException::class)
    fun read(id: String): ByteArray? {
        val file = file(id)
        return if (file.exists()) file.readBytes() else null
    }

    /**
     * Sustituye el contenido de una vez: se escribe en un archivo aparte, se fuerza a disco y
     * se cambia por el anterior. Si la app se cierra a medias, queda el anterior entero.
     */
    @Throws(IOException::class)
    fun write(id: String, content: ByteArray) {
        val target = file(id)
        if (!directory.isDirectory && !directory.mkdirs()) {
            throw IOException("No se pudo crear la carpeta de documentos")
        }
        val draft = File(directory, "$id.tmp")
        try {
            FileOutputStream(draft).use { stream ->
                stream.write(content)
                stream.fd.sync()
            }
            Files.move(
                draft.toPath(),
                target.toPath(),
                StandardCopyOption.ATOMIC_MOVE,
                StandardCopyOption.REPLACE_EXISTING,
            )
        } finally {
            if (draft.exists()) draft.delete()
        }
    }

    @Throws(IOException::class)
    fun delete(id: String) {
        Files.deleteIfExists(file(id).toPath())
    }

    private fun file(id: String): File {
        require(id.isNotEmpty() && id.all { it.isLetterOrDigit() || it == '-' }) {
            "Identificador no válido: $id"
        }
        return File(directory, "$id.amd")
    }
}
