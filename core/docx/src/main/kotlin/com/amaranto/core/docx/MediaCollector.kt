package com.amaranto.core.docx

/** Reúne las imágenes que usa el documento y les da un identificador seguro como nombre de archivo. */
internal class MediaCollector(private val pkg: DocxPackage) {
    private val ids = HashMap<String, String>()
    private val taken = HashSet<String>()
    val files = LinkedHashMap<String, ByteArray>()

    /** El identificador de la imagen guardada en [path], o null si no está en el archivo. */
    fun add(path: String): String? {
        ids[path]?.let { return it }
        val bytes = pkg.bytes(path) ?: return null
        val name = path.substringAfterLast('/')
            .replace(Unsafe, "_")
            .trimStart('.')
            .takeLast(MaxName)
            .ifEmpty { "imagen" }
        var id = name
        var number = 2
        while (!taken.add(id.lowercase())) id = "${number++}-$name"
        ids[path] = id
        files[id] = bytes
        return id
    }

    private companion object {
        val Unsafe = Regex("[^A-Za-z0-9._-]")
        const val MaxName = 80
    }
}
