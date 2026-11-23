package com.example.pagoflex.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.YearMonth

class MedioPagoTest {

    private val hoy = YearMonth.of(2026, 11)

    @Test
    fun tarjetaValidaNoTieneProblemas() {
        assertNull(MedioPago.validarTarjeta("Camila Rojas", "4111111111111111", "0828", "123", hoy))
    }

    @Test
    fun tarjetaConNumeroCortoSeRechaza() {
        assertEquals("El número de tarjeta debe tener 16 dígitos.", MedioPago.validarTarjeta("Camila Rojas", "4111", "0828", "123", hoy))
    }

    @Test
    fun tarjetaVencidaSeRechaza() {
        assertEquals("La tarjeta está vencida.", MedioPago.validarTarjeta("Camila Rojas", "4111111111111111", "0126", "123", hoy))
    }

    @Test
    fun tarjetaConMesInvalidoSeRechaza() {
        assertEquals("El mes del vencimiento no es válido.", MedioPago.validarTarjeta("Camila Rojas", "4111111111111111", "1328", "123", hoy))
    }

    @Test
    fun transferenciaValidaNoTieneProblemas() {
        assertNull(MedioPago.validarTransferencia("BCI", "Cuenta vista", "123456789", "11.111.111-1"))
    }

    @Test
    fun transferenciaSinBancoOConRutInvalidoSeRechaza() {
        assertEquals("Elige el banco desde el que transferirás.", MedioPago.validarTransferencia(null, "Cuenta vista", "123456789", "11.111.111-1"))
        assertEquals(
            "Revisa el RUT del titular: el dígito verificador no corresponde.",
            MedioPago.validarTransferencia("BCI", "Cuenta vista", "123456789", "11.111.111-2")
        )
    }

    @Test
    fun soloSeGuardaElNombreDelMedio() {
        assertNull(MedioPago.nombreParaGuardar(MedioPago.DIRECTO, null))
        assertEquals("Transferencia · BCI", MedioPago.nombreParaGuardar(MedioPago.TRANSFERENCIA, "BCI"))
        assertEquals("Tarjeta de débito o crédito", MedioPago.nombreParaGuardar(MedioPago.TARJETA, null))
    }
}
