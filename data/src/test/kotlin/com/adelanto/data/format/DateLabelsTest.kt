package com.adelanto.data.format

import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals

class DateLabelsTest {

    private val zone = ZoneId.of("America/Mexico_City")
    private val now = Instant.parse("2026-11-28T18:00:00Z") // sábado, 12:00 local

    private fun ago(duration: Duration) = now.minus(duration)
    private fun day(days: Long) = DateLabels.day(ago(Duration.ofDays(days)), now, zone)

    @Test
    fun diasRecientes() {
        assertEquals("Hoy", day(0))
        assertEquals("Ayer", day(1))
        assertEquals("Mié", day(3))
        assertEquals("Dom", day(6))
    }

    @Test
    fun fechasAntiguas() {
        assertEquals("21 nov", day(7))
        assertEquals("28 nov 2025", day(365))
    }

    @Test
    fun ayerDependeDelCalendarioLocalNoDeLasHoras() {
        // Trece horas antes de mediodía ya es el día anterior.
        assertEquals("Ayer", DateLabels.day(ago(Duration.ofHours(13)), now, zone))
    }

    @Test
    fun relativo() {
        fun relative(duration: Duration) = DateLabels.relative(ago(duration), now, zone)
        assertEquals("Ahora", relative(Duration.ofSeconds(20)))
        assertEquals("Hace 5 min", relative(Duration.ofMinutes(5)))
        assertEquals("Hace 3 h", relative(Duration.ofHours(3)))
        assertEquals("Ayer", relative(Duration.ofDays(1)))
    }

    @Test
    fun paginas() {
        assertEquals("1 página", DateLabels.pages(1))
        assertEquals("12 páginas", DateLabels.pages(12))
    }
}
