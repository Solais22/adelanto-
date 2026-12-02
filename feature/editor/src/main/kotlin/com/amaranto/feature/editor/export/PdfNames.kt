package com.amaranto.feature.editor.export

/** Nombres de archivo para los PDF. */
object PdfNames {
    private const val Extension = ".pdf"
    private const val MaxLength = 100

    /** Caracteres que algunos sistemas no admiten en un nombre de archivo. */
    private val Forbidden = Regex("""[\\/:*?"<>|\p{Cntrl}]""")

    /** El nombre que se propone para el PDF del documento [title]. */
    fun fileName(title: String): String {
        val clean = Forbidden.replace(title, "-").trim().trimStart('.').take(MaxLength).trim()
        return clean.ifEmpty { "Documento" } + Extension
    }
}
