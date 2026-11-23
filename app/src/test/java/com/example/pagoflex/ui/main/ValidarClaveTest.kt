package com.example.pagoflex.ui.main

import com.example.pagoflex.ui.perfil.validarClaveNueva
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidarClaveTest {

    @Test
    fun claveCorrectaNoTieneProblemas() {
        assertNull(validarClaveNueva("PagoFlex2026!", "NuevaClave1", "NuevaClave1"))
    }

    @Test
    fun claveCortaSeRechaza() {
        assertEquals("La nueva clave debe tener al menos 8 caracteres.", validarClaveNueva("PagoFlex2026!", "corta", "corta"))
    }

    @Test
    fun clavesQueNoCoincidenSeRechazan() {
        assertEquals("Las claves nuevas no coinciden.", validarClaveNueva("PagoFlex2026!", "NuevaClave1", "NuevaClave2"))
    }

    @Test
    fun claveActualVaciaSeRechaza() {
        assertEquals("Escribe tu clave actual.", validarClaveNueva("", "NuevaClave1", "NuevaClave1"))
    }
}
