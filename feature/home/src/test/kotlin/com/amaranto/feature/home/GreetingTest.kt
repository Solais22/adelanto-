package com.amaranto.feature.home

import kotlin.test.Test
import kotlin.test.assertEquals

class GreetingTest {

    @Test
    fun saludoSegunLaHora() {
        assertEquals("Buenas noches", greetingFor(4))
        assertEquals("Buenos días", greetingFor(5))
        assertEquals("Buenos días", greetingFor(11))
        assertEquals("Buenas tardes", greetingFor(12))
        assertEquals("Buenas tardes", greetingFor(18))
        assertEquals("Buenas noches", greetingFor(19))
        assertEquals("Buenas noches", greetingFor(0))
    }

    @Test
    fun conNombreElSaludoVaEncima() {
        assertEquals(HomeHeading("Buenos días", "Ana"), headingFor(8, "  Ana "))
    }

    @Test
    fun sinNombreNoQuedaUnHuecoNiUnNombreDeRelleno() {
        assertEquals(HomeHeading(null, "Buenas noches"), headingFor(22, ""))
        assertEquals(HomeHeading(null, "Buenas tardes"), headingFor(13, "   "))
    }
}
