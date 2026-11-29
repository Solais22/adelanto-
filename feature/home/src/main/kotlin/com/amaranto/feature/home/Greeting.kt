package com.amaranto.feature.home

/** Saludo según la hora del día (0–23). */
fun greetingFor(hour: Int): String = when (hour) {
    in 5..11 -> "Buenos días"
    in 12..18 -> "Buenas tardes"
    else -> "Buenas noches"
}

/** Encabezado de Inicio: [title] en grande y, encima, [overline] si hay algo que añadir. */
data class HomeHeading(val overline: String?, val title: String)

/** Con nombre de perfil se saluda por él; sin nombre, el saludo es el propio título. */
fun headingFor(hour: Int, name: String): HomeHeading {
    val greeting = greetingFor(hour)
    return if (name.isBlank()) HomeHeading(null, greeting) else HomeHeading(greeting, name.trim())
}
