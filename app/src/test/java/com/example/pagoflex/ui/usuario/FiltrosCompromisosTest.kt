package com.example.pagoflex.ui.usuario

import com.example.pagoflex.data.remote.dto.CompromisoDto
import org.junit.Assert.assertEquals
import org.junit.Test

class FiltrosCompromisosTest {

    private fun c(id: Long, estado: String) = CompromisoDto(
        id, "CP-$id", 1, 1, "Empresa", "Concepto", null, null, 1000, 0, 1000, "2026-12-01", estado, 0, null, null
    )

    private val lista = listOf(c(1, "PENDIENTE"), c(2, "VENCIDO"), c(3, "PAGADO"), c(4, "ANULADO"), c(5, "EN_REVISION"))

    @Test
    fun vigentesExcluyePagadosYAnulados() {
        assertEquals(listOf(1L, 2L, 5L), filtrarCompromisos(lista, "VIGENTES").map { it.id })
    }

    @Test
    fun todosMuestraLaListaCompleta() {
        assertEquals(5, filtrarCompromisos(lista, "TODOS").size)
    }

    @Test
    fun porEstadoEspecifico() {
        assertEquals(listOf(3L), filtrarCompromisos(lista, "PAGADO").map { it.id })
    }
}
