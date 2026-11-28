package com.amaranto.data.preferences

enum class SpellLanguage(val label: String) {
    SpanishMexico("Español (México)"),
    SpanishSpain("Español (España)"),
    English("Inglés"),
}

/** Opciones de escritura. Se guardan ya; el editor las aplicará cuando exista. */
data class EditingPreferences(
    val autocorrect: Boolean = true,
    val offlineSpellCheck: Boolean = true,
    val language: SpellLanguage = SpellLanguage.SpanishMexico,
)
