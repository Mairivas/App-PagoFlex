package com.example.pagoflex.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RutValidatorTest {

    @Test
    fun `RUT válido con puntos y guión`() {
        assertTrue(RutValidator.isValid("11.111.111-1"))
    }

    @Test
    fun `RUT válido sin formato`() {
        assertTrue(RutValidator.isValid("111111111"))
    }

    @Test
    fun `RUT válido con K mayúscula`() {
        assertTrue(RutValidator.isValid("15.345.678-K"))
    }

    @Test
    fun `RUT válido con k minúscula`() {
        assertTrue(RutValidator.isValid("15.345.678-k"))
    }

    @Test
    fun `RUT inválido dígito verificador incorrecto`() {
        assertFalse(RutValidator.isValid("15.345.678-4"))
    }

    @Test
    fun `RUT inválido solo números`() {
        assertFalse(RutValidator.isValid("12345678"))
    }

    @Test
    fun `RUT inválido muy corto`() {
        assertFalse(RutValidator.isValid("5"))
    }

    @Test
    fun `RUT inválido vacío`() {
        assertFalse(RutValidator.isValid(""))
    }

    @Test
    fun `RUT inválido solo letras`() {
        assertFalse(RutValidator.isValid("abc-def"))
    }

    @Test
    fun `RUT DV 0`() {
        assertTrue(RutValidator.isValid("10.000.004-0"))
    }

    @Test
    fun `RUT DV K`() {
        assertTrue(RutValidator.isValid("15.345.678-K"))
    }

    @Test
    fun `Normalize elimina puntos y guión`() {
        assertEquals("153456783", RutValidator.normalize("15.345.678-3"))
    }

    @Test
    fun `Normalize pasa a mayúsculas`() {
        assertEquals("15345678K", RutValidator.normalize("15.345.678-k"))
    }

    @Test
    fun `Format agrega puntos y guión`() {
        assertEquals("15.345.678-3", RutValidator.format("153456783"))
    }

    @Test
    fun `FormatMasked oculta dígitos medios`() {
        assertEquals("15.*.*-3", RutValidator.formatMasked("15.345.678-3"))
    }

    @Test
    fun `FormatMasked RUT corto`() {
        assertEquals("1*-3", RutValidator.formatMasked("123-3"))
    }
}