package com.example.pagoflex.ui.login

import com.example.pagoflex.data.remote.dto.LoginResponse
import com.example.pagoflex.data.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.coVerify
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val authRepository = mockk<AuthRepository>(relaxed = true)
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = LoginViewModel(authRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `correo vacio es invalido y muestra mensaje`() {
        assertFalse(viewModel.validateEmail(""))
        assertEquals("Ingrese su correo", viewModel.emailError.value)
    }

    @Test
    fun `correo sin arroba es invalido`() {
        assertFalse(viewModel.validateEmail("correo-invalido"))
        assertEquals("Correo inválido", viewModel.emailError.value)
    }

    @Test
    fun `correo de la semilla es valido y limpia el error`() {
        assertTrue(viewModel.validateEmail("crojas@correo.ejemplo"))
        assertNull(viewModel.emailError.value)
    }

    @Test
    fun `clave vacia es invalida`() {
        assertFalse(viewModel.validatePassword(""))
        assertEquals("Ingrese su clave", viewModel.passwordError.value)
    }

    @Test
    fun `clave de cinco caracteres es invalida`() {
        assertFalse(viewModel.validatePassword("12345"))
        assertEquals("La clave debe tener al menos 6 caracteres", viewModel.passwordError.value)
    }

    @Test
    fun `clave de seis caracteres es valida`() {
        assertTrue(viewModel.validatePassword("123456"))
        assertNull(viewModel.passwordError.value)
    }

    @Test
    fun `login con correo invalido no llama al repositorio`() = runTest {
        viewModel.login("correo-invalido", "PagoFlex2026!")

        assertEquals(LoginUiState.Idle, viewModel.uiState.value)
        coVerify(exactly = 0) { authRepository.login(any(), any()) }
    }

    @Test
    fun `login exitoso guarda el token y emite Success con el rol`() = runTest {
        val respuesta = LoginResponse("token-jwt", 1L, "Camila Rojas", "crojas@correo.ejemplo", "USUARIO_FINAL", null)
        coEvery { authRepository.login("crojas@correo.ejemplo", "PagoFlex2026!") } returns Result.success(respuesta)

        viewModel.login("crojas@correo.ejemplo", "PagoFlex2026!")

        val estado = viewModel.uiState.value
        assertTrue(estado is LoginUiState.Success)
        assertEquals("USUARIO_FINAL", (estado as LoginUiState.Success).response.rol)
        coVerify { authRepository.saveToken("token-jwt") }
    }

    @Test
    fun `login fallido emite Error con el mensaje del repositorio`() = runTest {
        coEvery { authRepository.login("crojas@correo.ejemplo", "ClaveMala1!") } returns
            Result.failure(Exception("Correo o clave incorrectos."))

        viewModel.login("crojas@correo.ejemplo", "ClaveMala1!")

        val estado = viewModel.uiState.value
        assertTrue(estado is LoginUiState.Error)
        assertEquals("Correo o clave incorrectos.", (estado as LoginUiState.Error).message)
    }
}
