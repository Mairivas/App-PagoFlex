package com.example.pagoflex.ui.registro

import com.example.pagoflex.data.repository.AuthRepository
import com.example.pagoflex.data.remote.dto.RegistroResponse
import com.example.pagoflex.data.remote.dto.CrearCuentaRequest
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.slot
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.Result

@OptIn(ExperimentalCoroutinesApi::class)
class RegistroViewModelTest {

    private val authRepository = mockk<AuthRepository>(relaxed = true)
    private lateinit var viewModel: RegistroViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = RegistroViewModel(authRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `validateRut vacío retorna false y setea error`() = runTest {
        val result = viewModel.validateRut("")
        assertFalse(result)
        assertEquals("Ingrese su RUT", viewModel.rutError.first())
    }

    @Test
    fun `validateRut inválido retorna false y setea error`() = runTest {
        val result = viewModel.validateRut("12345678-9")
        assertFalse(result)
        assertEquals("RUT inválido", viewModel.rutError.first())
    }

    @Test
    fun `validateRut válido retorna true y limpia error`() = runTest {
        val result = viewModel.validateRut("15.345.678-K")
        assertTrue(result)
        assertNull(viewModel.rutError.first())
    }

    @Test
    fun `validateNombres vacío retorna false`() = runTest {
        val result = viewModel.validateNombres("")
        assertFalse(result)
        assertEquals("Ingrese sus nombres", viewModel.nombresError.first())
    }

    @Test
    fun `validateNombres muy corto retorna false`() = runTest {
        val result = viewModel.validateNombres("A")
        assertFalse(result)
        assertEquals("Nombres muy cortos", viewModel.nombresError.first())
    }

    @Test
    fun `validateNombres válido retorna true`() = runTest {
        val result = viewModel.validateNombres("Camila")
        assertTrue(result)
        assertNull(viewModel.nombresError.first())
    }

    @Test
    fun `validateCorreo inválido retorna false`() = runTest {
        val result = viewModel.validateCorreo("correo-invalido")
        assertFalse(result)
        assertEquals("Correo inválido", viewModel.correoError.first())
    }

    @Test
    fun `validateTelefono inválido retorna false`() = runTest {
        val result = viewModel.validateTelefono("1234567")
        assertFalse(result)
        assertEquals("Teléfono inválido (9 dígitos)", viewModel.telefonoError.first())
    }

    @Test
    fun `validateClave sin mayúscula retorna false`() = runTest {
        val result = viewModel.validateClave("clave123!")
        assertFalse(result)
        assertEquals("Debe tener una mayúscula", viewModel.claveError.first())
    }

    @Test
    fun `validateClave sin minúscula retorna false`() = runTest {
        val result = viewModel.validateClave("CLAVE123!")
        assertFalse(result)
        assertEquals("Debe tener una minúscula", viewModel.claveError.first())
    }

    @Test
    fun `validateClave sin número retorna false`() = runTest {
        val result = viewModel.validateClave("Clave!!!")
        assertFalse(result)
        assertEquals("Debe tener un número", viewModel.claveError.first())
    }

    @Test
    fun `validateClave sin símbolo retorna false`() = runTest {
        val result = viewModel.validateClave("Clave123")
        assertFalse(result)
        assertEquals("Debe tener un símbolo (!@#$%^&*)", viewModel.claveError.first())
    }

    @Test
    fun `validateClave válida retorna true`() = runTest {
        val result = viewModel.validateClave("Clave123!")
        assertTrue(result)
        assertNull(viewModel.claveError.first())
    }

    @Test
    fun `validateConfirmarClave no coincide retorna false`() = runTest {
        val result = viewModel.validateConfirmarClave("Clave123!", "Clave123?")
        assertFalse(result)
        assertEquals("Las claves no coinciden", viewModel.confirmarClaveError.first())
    }

    @Test
    fun `registro exitoso envia el telefono con formato y emite Success`() = runTest {
        val respuesta = RegistroResponse(1L, "15.345.678-K", "Camila", "Rojas", "camila@correo.cl", "+56 9 1234 5678", "Santiago", "USUARIO_FINAL")

        coEvery { authRepository.registro(
            "15345678K", "Camila", "Rojas", "camila@correo.cl", "+56 9 1234 5678", 1L, "Clave123!", "Clave123!"
        ) } returns kotlin.Result.success(respuesta)

        viewModel.registro(
            rut = "15.345.678-K",
            nombres = "Camila",
            apellidos = "Rojas",
            correo = "camila@correo.cl",
            telefono = "912345678",
            comunaId = 1L,
            clave = "Clave123!",
            confirmarClave = "Clave123!"
        )

        val estado = viewModel.uiState.value
        assertTrue(estado is RegistroUiState.Success)
        assertEquals("Camila", (estado as RegistroUiState.Success).response.nombres)
    }

    @Test
    fun `registro sin comuna no llama al repositorio`() = runTest {
        viewModel.registro("15.345.678-K", "Camila", "Rojas", "camila@correo.cl", "912345678", null, "Clave123!", "Clave123!")

        assertEquals(RegistroUiState.Idle, viewModel.uiState.value)
        assertEquals("Seleccione su comuna", viewModel.comunaError.value)
    }

    @Test
    fun `validateTelefono que no empieza con 9 retorna false`() = runTest {
        assertFalse(viewModel.validateTelefono("812345678"))
    }

    @Test
    fun `crearCuenta de ejecutivo sin empresa no llama al repositorio`() = runTest {
        viewModel.crearCuenta("15.345.678-K", "Paula", "Saavedra", "paula@correo.cl", "912345678", 1L, "Clave123!", "Clave123!", "EJECUTIVO", null)

        assertEquals(RegistroUiState.Idle, viewModel.uiState.value)
        assertEquals("Seleccione la empresa del ejecutivo", viewModel.empresaError.value)
        coVerify(exactly = 0) { authRepository.crearCuenta(any()) }
    }

    @Test
    fun `crearCuenta de ejecutivo envia el rol y la empresa`() = runTest {
        val respuesta = RegistroResponse(2L, "15.345.678-K", "Paula", "Saavedra", "paula@correo.cl", null, "Santiago", "EJECUTIVO")
        val enviado = slot<CrearCuentaRequest>()
        coEvery { authRepository.crearCuenta(capture(enviado)) } returns kotlin.Result.success(respuesta)

        viewModel.crearCuenta("15.345.678-K", "Paula", "Saavedra", "paula@correo.cl", "912345678", 1L, "Clave123!", "Clave123!", "EJECUTIVO", 3L)

        assertTrue(viewModel.uiState.value is RegistroUiState.Success)
        assertEquals("EJECUTIVO", enviado.captured.rol)
        assertEquals(3L, enviado.captured.empresaId)
    }

    @Test
    fun `crearCuenta de cliente no envia empresa`() = runTest {
        val respuesta = RegistroResponse(3L, "15.345.678-K", "Luis", "Muñoz", "luis@correo.cl", null, "Santiago", "USUARIO")
        val enviado = slot<CrearCuentaRequest>()
        coEvery { authRepository.crearCuenta(capture(enviado)) } returns kotlin.Result.success(respuesta)

        viewModel.crearCuenta("15.345.678-K", "Luis", "Muñoz", "luis@correo.cl", "912345678", 1L, "Clave123!", "Clave123!", "USUARIO", 3L)

        assertEquals("USUARIO", enviado.captured.rol)
        assertNull(enviado.captured.empresaId)
    }

    @Test
    fun `crearCuenta con error del servidor muestra el mensaje`() = runTest {
        coEvery { authRepository.crearCuenta(any()) } returns kotlin.Result.failure(Exception("Ya existe un usuario con ese correo"))

        viewModel.crearCuenta("15.345.678-K", "Luis", "Muñoz", "luis@correo.cl", "912345678", 1L, "Clave123!", "Clave123!", "USUARIO", null)

        assertEquals(RegistroUiState.Error("Ya existe un usuario con ese correo"), viewModel.uiState.value)
    }

    @Test
    fun `validateEmpresa de cliente no exige empresa`() = runTest {
        assertTrue(viewModel.validateEmpresa("USUARIO", null))
        assertNull(viewModel.empresaError.value)
    }
}
