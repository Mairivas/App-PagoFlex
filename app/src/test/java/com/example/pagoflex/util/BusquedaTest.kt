package com.example.pagoflex.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BusquedaTest {

    @Test
    fun consultaVaciaCoincideConTodo() {
        assertTrue(Busqueda.coincide(listOf("Altos del Maipo"), ""))
    }

    @Test
    fun ignoraMayusculasYTildes() {
        assertTrue(Busqueda.coincide(listOf("Crédito de consumo"), "CREDITO"))
    }

    @Test
    fun buscaEnCualquierCampoIgnorandoNulos() {
        assertTrue(Busqueda.coincide(listOf(null, "CP-2026-0104"), "0104"))
        assertFalse(Busqueda.coincide(listOf(null, "CP-2026-0104"), "arriendo"))
    }

    @Test
    fun imagenPequenaNoSeReduce() {
        assertEquals(800 to 600, Imagen.escala(800, 600))
    }

    @Test
    fun imagenGrandeSeReduceManteniendoProporcion() {
        assertEquals(1024 to 768, Imagen.escala(4000, 3000))
        assertEquals(576 to 1024, Imagen.escala(1080, 1920))
    }
}
