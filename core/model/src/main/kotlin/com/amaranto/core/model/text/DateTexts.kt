package com.amaranto.core.model.text

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Formas de escribir la fecha y la hora que se pueden insertar en un documento. */
object DateTexts {
    private val Spanish = Locale.forLanguageTag("es-MX")

    private val formats: List<DateTimeFormatter> = listOf(
        "dd/MM/yyyy",
        "d 'de' MMMM 'de' yyyy",
        "EEEE, d 'de' MMMM 'de' yyyy",
        "MMMM 'de' yyyy",
        "yyyy-MM-dd",
        "HH:mm",
        "dd/MM/yyyy HH:mm",
    ).map { DateTimeFormatter.ofPattern(it, Spanish) }

    fun options(now: LocalDateTime): List<String> = formats.map { it.format(now) }
}
