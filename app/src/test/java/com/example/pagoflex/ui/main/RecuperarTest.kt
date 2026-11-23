package com.example.pagoflex.ui.main

import com.example.pagoflex.ui.recuperar.validarConfirmacionRecuperacion
import com.example.pagoflex.ui.recuperar.validarCorreoRecuperacion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RecuperarTest {

    @Test
    fun correoValidoNoTieneProblemas() {
        assertNull(validarCorreoRecuperacion("crojas@correo.ejemplo"))
    }

    @Test
    fun correoSinArrobaSeRechaza() {
        assertEquals("Escribe un correo válido.", validarCorreoRecuperacion("crojas.correo"))
    }

    @Test
    fun codigoDeSeisDigitosYClavesIgualesEsValido() {
        assertNull(validarConfirmacionRecuperacion("123456", "ClaveNueva1", "ClaveNueva1"))
    }

    @Test
    fun codigoIncompletoSeRechaza() {
        assertEquals("El código tiene 6 dígitos.", validarConfirmacionRecuperacion("123", "ClaveNueva1", "ClaveNueva1"))
    }

    @Test
    fun clavesDistintasSeRechazan() {
        assertEquals("Las claves no coinciden.", validarConfirmacionRecuperacion("123456", "ClaveNueva1", "ClaveNueva2"))
    }
}
