package com.example.pagoflex.util

import org.junit.Assert.assertEquals
import org.junit.Test

class TelefonoFormatterTest {

    @Test
    fun `telefono de nueve digitos se envia con formato del servidor`() {
        assertEquals("+56 9 1234 5678", TelefonoFormatter.paraServidor("912345678"))
    }

    @Test
    fun `telefono con espacios se normaliza`() {
        assertEquals("+56 9 8765 4321", TelefonoFormatter.paraServidor("9 8765 4321"))
    }

    @Test
    fun `telefono incompleto se deja igual`() {
        assertEquals("12345", TelefonoFormatter.paraServidor("12345"))
    }
}
