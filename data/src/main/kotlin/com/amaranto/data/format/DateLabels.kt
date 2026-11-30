package com.amaranto.data.format

import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/** Fechas breves en español para las listas. Función pura y fija: no depende del idioma del sistema. */
object DateLabels {

    private val Weekdays = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")
    private val Months = listOf(
        "ene", "feb", "mar", "abr", "may", "jun",
        "jul", "ago", "sep", "oct", "nov", "dic",
    )
    private const val DaysWithWeekdayName = 6L

    /** "Hoy", "Ayer", "Lun" (hasta 6 días), "21 nov" o "21 nov 2025". */
    fun day(moment: Instant, now: Instant, zone: ZoneId): String {
        val date = moment.atZone(zone).toLocalDate()
        val today = now.atZone(zone).toLocalDate()
        val days = ChronoUnit.DAYS.between(date, today)
        return when {
            days <= 0L -> "Hoy"
            days == 1L -> "Ayer"
            days <= DaysWithWeekdayName -> Weekdays[date.dayOfWeek.value - 1]
            else -> {
                val short = "${date.dayOfMonth} ${Months[date.monthValue - 1]}"
                if (date.year == today.year) short else "$short ${date.year}"
            }
        }
    }

    /** Como [day], pero precisa lo ocurrido en las últimas horas: "Hace 5 min". */
    fun relative(moment: Instant, now: Instant, zone: ZoneId): String {
        val elapsed = Duration.between(moment, now)
        val sameDay = moment.atZone(zone).toLocalDate() == now.atZone(zone).toLocalDate()
        return when {
            elapsed.toMinutes() < 1 -> "Ahora"
            elapsed.toMinutes() < 60 -> "Hace ${elapsed.toMinutes()} min"
            sameDay -> "Hace ${elapsed.toHours()} h"
            else -> day(moment, now, zone)
        }
    }

    fun pages(count: Int): String = if (count == 1) "1 página" else "$count páginas"

    fun daysUntilDeletion(days: Long): String =
        if (days == 1L) "Se borra en 1 día" else "Se borra en $days días"
}
