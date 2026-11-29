package com.amaranto.data.preferences

enum class SpellLanguage(val label: String) {
    SpanishMexico("Español (México)"),
    SpanishSpain("Español (España)"),
    English("Inglés"),
}

/**
 * Opciones de escritura. El editor ya usa [autocorrect] y [zoomIndicator]; el corrector y el
 * idioma se guardan para una etapa posterior.
 */
data class EditingPreferences(
    val autocorrect: Boolean = true,
    val offlineSpellCheck: Boolean = true,
    val language: SpellLanguage = SpellLanguage.SpanishMexico,
    /** Mostrar el porcentaje al cambiar el zoom de la hoja. */
    val zoomIndicator: Boolean = true,
)
