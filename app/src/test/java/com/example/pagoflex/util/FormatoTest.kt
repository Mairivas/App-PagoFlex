package com.example.pagoflex.util

import org.junit.Assert.assertEquals
import org.junit.Test

class FormatoTest {

    @Test
    fun clpAgrupaMilesConPunto() {
        assertEquals("$ 520.000", Formato.clp(520000))
        assertEquals("$ 15.000", Formato.clp(15000))
        assertEquals("$ 1.234.567", Formato.clp(1234567))
    }

    @Test
    fun ufConvierteElMontoConElValorDelDia() {
        assertEquals("13,33 UF", Formato.uf(520000, 39000.0))
        assertEquals("1.000,00 UF", Formato.uf(39000000, 39000.0))
    }

    @Test
    fun ufSinValorDelDiaNoSeMuestra() {
        assertEquals(null, Formato.uf(520000, null))
        assertEquals(null, Formato.uf(520000, 0.0))
    }

    @Test
    fun clpConCeroYMontosPequenos() {
        assertEquals("$ 0", Formato.clp(0))
        assertEquals("$ 999", Formato.clp(999))
    }

    @Test
    fun fechaSeMuestraDiaMesAnio() {
        assertEquals("22-11-2026", Formato.fecha("2026-11-22"))
        assertEquals("22-11-2026", Formato.fecha("2026-11-22T10:00:00"))
        assertEquals("-", Formato.fecha(null))
    }

    @Test
    fun fechaHoraIncluyeLaHora() {
        assertEquals("22-11-2026 09:05", Formato.fechaHora("2026-11-22T09:05:30"))
    }

    @Test
    fun estadosSeTraducenAPalabrasAmigables() {
        assertEquals("En revisión", Formato.estado("EN_REVISION"))
        assertEquals("Pendiente", Formato.estado("PENDIENTE"))
        assertEquals("En gestión", Formato.estado("EN_GESTION"))
    }

    @Test
    fun cuotaSinNumeroEsSinCuotas() {
        assertEquals("Sin cuotas", Formato.cuota(null, null))
        assertEquals("Cuota 8/24", Formato.cuota(8, 24))
    }

    @Test
    fun erroresUsaElMensajeDelServidor() {
        assertEquals("Ya existe el reporte REP-0011.", Errores.mensaje(409, "{\"mensaje\":\"Ya existe el reporte REP-0011.\"}"))
    }

    @Test
    fun erroresUsaElPrimerErrorDeValidacion() {
        assertEquals("Elige un motivo", Errores.mensaje(400, "{\"errores\":{\"motivo\":\"Elige un motivo\"}}"))
    }

    @Test
    fun erroresSinCuerpoUsaMensajePorCodigo() {
        assertEquals("Tu sesión expiró. Vuelve a iniciar sesión.", Errores.mensaje(401, null))
        assertEquals("Tu perfil no tiene acceso a esta opción.", Errores.mensaje(403, ""))
        assertEquals("Algo salió mal. Intenta de nuevo en un momento.", Errores.mensaje(500, "no es json"))
    }
}
