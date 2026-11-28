package com.adelanto.feature.home

/** Saludo según la hora del día (0–23). */
fun greetingFor(hour: Int): String = when (hour) {
    in 5..11 -> "Buenos días"
    in 12..18 -> "Buenas tardes"
    else -> "Buenas noches"
}
