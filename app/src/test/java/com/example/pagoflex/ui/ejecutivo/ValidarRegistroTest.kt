package com.example.pagoflex.ui.ejecutivo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class ValidarRegistroTest {

    private val manana = LocalDate.now().plusDays(1)

    @Test
    fun datosCorrectosNoTienenProblemas() {
        assertNull(validarRegistro("11.111.111-1", "Cuota social", "15000", manana, "", ""))
        assertNull(validarRegistro("11.111.111-1", "Cuota", "15000", manana, "3", "12"))
    }

    @Test
    fun rutConDigitoInvalidoSeRechaza() {
        assertEquals(
            "Revisa el RUT: el dígito verificador no corresponde.",
            validarRegistro("11.111.111-2", "Cuota", "15000", manana, "", "")
        )
    }

    @Test
    fun montoCeroOVacioSeRechaza() {
        assertEquals("El monto debe ser un número mayor a cero.", validarRegistro("11.111.111-1", "Cuota", "0", manana, "", ""))
        assertEquals("El monto debe ser un número mayor a cero.", validarRegistro("11.111.111-1", "Cuota", "", manana, "", ""))
    }

    @Test
    fun vencimientoPasadoSeRechaza() {
        assertEquals(
            "El vencimiento no puede ser anterior a hoy.",
            validarRegistro("11.111.111-1", "Cuota", "15000", LocalDate.now().minusDays(1), "", "")
        )
    }

    @Test
    fun cuotaMayorAlTotalSeRechaza() {
        assertEquals(
            "La cuota debe ser un número entre 1 y el total de cuotas.",
            validarRegistro("11.111.111-1", "Cuota", "15000", manana, "13", "12")
        )
    }
}
