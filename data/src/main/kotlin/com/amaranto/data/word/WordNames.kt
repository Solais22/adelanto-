package com.amaranto.data.word

/** Nombres de archivo y de documento al abrir y guardar archivos de Word. */
object WordNames {
    private const val Extension = ".docx"
    private const val MaxLength = 100

    /** Caracteres que algunos sistemas no admiten en un nombre de archivo. */
    private val Forbidden = Regex("""[\\/:*?"<>|\p{Cntrl}]""")

    /** El nombre que se propone al guardar el documento [title]. */
    fun fileName(title: String): String {
        val clean = Forbidden.replace(title, "-").trim().trimStart('.').take(MaxLength).trim()
        return clean.ifEmpty { "Documento" } + Extension
    }

    /** El nombre del documento que se abre desde el archivo [fileName]. */
    fun title(fileName: String?): String {
        val name = fileName.orEmpty().substringAfterLast('/').trim()
        val withoutExtension = if (name.endsWith(Extension, ignoreCase = true)) {
            name.dropLast(Extension.length)
        } else {
            name
        }
        return withoutExtension.trim().take(MaxLength).trim().ifEmpty { "Documento importado" }
    }
}
