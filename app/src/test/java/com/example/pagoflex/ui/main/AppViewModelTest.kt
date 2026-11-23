package com.example.pagoflex.ui.main

import com.example.pagoflex.data.Session
import com.example.pagoflex.data.remote.dto.CompromisoDto
import com.example.pagoflex.data.remote.dto.PerfilDto
import com.example.pagoflex.data.remote.dto.ResumenDto
import com.example.pagoflex.data.repository.PagoFlexRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModelTest {

    private val repo = mockk<PagoFlexRepository>()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun compromiso(id: Long) = CompromisoDto(
        id, "CP-2026-%04d".format(id), 1, 1, "Altos del Maipo", "Cuota pie", 8, 36,
        310000, 0, 310000, "2026-12-01", "PENDIENTE", 0, null, null
    )

    @Test
    fun cargarCompromisosPublicaLaLista() = runTest {
        coEvery { repo.compromisos(any()) } returns Result.success(listOf(compromiso(1), compromiso(2)))
        val vm = AppViewModel(repo)

        vm.cargarCompromisos()

        assertEquals(2, vm.compromisos.value.datos?.size)
        assertFalse(vm.compromisos.value.cargando)
        assertNull(vm.compromisos.value.error)
    }

    @Test
    fun unErrorDeRedGuardaElMensaje() = runTest {
        coEvery { repo.compromisos(any()) } returns Result.failure(Exception("No se pudo conectar con el servidor."))
        val vm = AppViewModel(repo)

        vm.cargarCompromisos()

        assertEquals("No se pudo conectar con el servidor.", vm.compromisos.value.error)
        assertNull(vm.compromisos.value.datos)
    }

    @Test
    fun unErrorConservaLosDatosYaCargados() = runTest {
        coEvery { repo.compromisos(any()) } returns Result.success(listOf(compromiso(1)))
        val vm = AppViewModel(repo)
        vm.cargarCompromisos()
        coEvery { repo.compromisos(any()) } returns Result.failure(Exception("Sin conexión"))

        vm.cargarCompromisos()

        assertEquals(1, vm.compromisos.value.datos?.size)
        assertEquals("Sin conexión", vm.compromisos.value.error)
    }

    @Test
    fun cargarResumenPublicaElTotalDelMes() = runTest {
        coEvery { repo.resumen() } returns Result.success(ResumenDto(325400, "2026-11-25", 2, "2026-11-22T10:00:00"))
        val vm = AppViewModel(repo)

        vm.cargarResumen()

        assertEquals(325400, vm.resumen.value.datos?.totalPorPagarMes)
        assertEquals(2L, vm.resumen.value.datos?.vencidos)
    }

    @Test
    fun cargarPerfilGuardaElRutEnLaSesion() = runTest {
        coEvery { repo.perfil() } returns Result.success(PerfilDto(1, "11111111-1", "Camila", "Rojas"))
        val vm = AppViewModel(repo)

        vm.cargarPerfil()

        assertEquals("11111111-1", Session.rut)
    }
}
