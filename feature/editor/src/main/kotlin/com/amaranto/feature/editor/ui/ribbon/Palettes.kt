package com.amaranto.feature.editor.ui.ribbon

/**
 * Colores que se pueden poner en un documento. Son contenido, no parte del aspecto de la
 * aplicación: por eso no están en los tokens.
 */
internal data class NamedColor(val argb: Int, val name: String)

private fun color(rgb: Long, name: String) = NamedColor((0xFF000000 or rgb).toInt(), name)

internal object Palettes {
    val text: List<NamedColor> = listOf(
        color(0x000000, "Negro"),
        color(0x434343, "Gris oscuro"),
        color(0x7F7F7F, "Gris"),
        color(0xC00000, "Rojo oscuro"),
        color(0xE53935, "Rojo"),
        color(0xE67E22, "Naranja"),
        color(0xB8860B, "Dorado"),
        color(0x2E7D32, "Verde"),
        color(0x1F6F6B, "Verde azulado"),
        color(0x1E88E5, "Azul claro"),
        color(0x2F4F9E, "Azul"),
        color(0x1A237E, "Azul marino"),
        color(0x6A1B9A, "Morado"),
        color(0x9F2B68, "Amaranto"),
        color(0xD81B60, "Rosa"),
        color(0x6D4C41, "Café"),
    )

    val highlight: List<NamedColor> = listOf(
        color(0xFFF176, "Amarillo"),
        color(0xB9F6CA, "Verde"),
        color(0x80DEEA, "Turquesa"),
        color(0xB3D4FF, "Azul"),
        color(0xE1BEE7, "Lila"),
        color(0xF8BBD0, "Rosa"),
        color(0xFFCC80, "Naranja"),
        color(0xD7D7E0, "Gris"),
    )

    /** Claros, para que el texto siga leyéndose. */
    val page: List<NamedColor> = listOf(
        color(0xFFF8E7, "Crema"),
        color(0xFFF1F4, "Rosa pálido"),
        color(0xF5EEFB, "Lavanda"),
        color(0xEAF3FF, "Cielo"),
        color(0xECF8F0, "Menta"),
        color(0xF1EEE6, "Arena"),
        color(0xEEEEF2, "Gris claro"),
    )

    val symbols: List<String> = listOf(
        "©", "®", "™", "€", "£", "¥", "¢", "°",
        "±", "×", "÷", "≤", "≥", "≠", "≈", "∞",
        "√", "µ", "π", "Σ", "Δ", "½", "¼", "¾",
        "²", "³", "→", "←", "↑", "↓", "↔", "•",
        "·", "…", "—", "–", "«", "»", "“", "”",
        "‘", "’", "¿", "¡", "§", "¶", "†", "‡",
        "✓", "✗", "★", "☆",
    )
}
