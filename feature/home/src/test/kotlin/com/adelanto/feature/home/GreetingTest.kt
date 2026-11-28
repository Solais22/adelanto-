package com.adelanto.feature.home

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
}
