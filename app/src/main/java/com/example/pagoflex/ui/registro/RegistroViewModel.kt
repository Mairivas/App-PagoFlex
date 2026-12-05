package com.example.pagoflex.ui.registro

import com.example.pagoflex.data.remote.dto.CrearCuentaRequest
import com.example.pagoflex.data.remote.dto.EmpresaDto
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pagoflex.data.remote.dto.ComunaDto
import com.example.pagoflex.data.repository.AuthRepository
import com.example.pagoflex.data.remote.dto.RegistroResponse
import com.example.pagoflex.util.RutValidator
import com.example.pagoflex.util.TelefonoFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.Result

sealed interface RegistroUiState {
    data class Loading(val isLoading: Boolean) : RegistroUiState
    data class Success(val response: RegistroResponse) : RegistroUiState
    data class Error(val message: String) : RegistroUiState
    object Idle : RegistroUiState
}

sealed interface RegistroFieldError {
    data class Rut(val message: String?) : RegistroFieldError
    data class Nombres(val message: String?) : RegistroFieldError
    data class Apellidos(val message: String?) : RegistroFieldError
    data class Correo(val message: String?) : RegistroFieldError
    data class Telefono(val message: String?) : RegistroFieldError
    data class Comuna(val message: String?) : RegistroFieldError
    data class Clave(val message: String?) : RegistroFieldError
    data class ConfirmarClave(val message: String?) : RegistroFieldError
    object None : RegistroFieldError
}

class RegistroViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private companion object {
        val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }

    private val _comunas = MutableStateFlow<List<ComunaDto>>(emptyList())
    val comunas = _comunas.asStateFlow()

    private val _uiState = MutableStateFlow<RegistroUiState>(RegistroUiState.Idle)
    val uiState = _uiState.asStateFlow()

    private val _rutError = MutableStateFlow<String?>(null)
    val rutError = _rutError.asStateFlow()

    private val _nombresError = MutableStateFlow<String?>(null)
    val nombresError = _nombresError.asStateFlow()

    private val _apellidosError = MutableStateFlow<String?>(null)
    val apellidosError = _apellidosError.asStateFlow()

    private val _correoError = MutableStateFlow<String?>(null)
    val correoError = _correoError.asStateFlow()

    private val _telefonoError = MutableStateFlow<String?>(null)
    val telefonoError = _telefonoError.asStateFlow()

    private val _comunaError = MutableStateFlow<String?>(null)
    val comunaError = _comunaError.asStateFlow()

    private val _claveError = MutableStateFlow<String?>(null)
    val claveError = _claveError.asStateFlow()

    private val _confirmarClaveError = MutableStateFlow<String?>(null)
    val confirmarClaveError = _confirmarClaveError.asStateFlow()

    private val _empresas = MutableStateFlow<List<EmpresaDto>>(emptyList())
    val empresas = _empresas.asStateFlow()

    private val _empresaError = MutableStateFlow<String?>(null)
    val empresaError = _empresaError.asStateFlow()

    fun cargarEmpresas() {
        viewModelScope.launch {
            authRepository.empresas()
                .onSuccess { _empresas.value = it }
                .onFailure { _uiState.value = RegistroUiState.Error(it.message ?: "No pudimos cargar las empresas.") }
        }
    }

    fun validateEmpresa(rol: String, empresaId: Long?): Boolean {
        return if (rol == "EJECUTIVO" && empresaId == null) {
            _empresaError.value = "Seleccione la empresa del ejecutivo"
            false
        } else {
            _empresaError.value = null
            true
        }
    }

    fun crearCuenta(
        rut: String,
        nombres: String,
        apellidos: String,
        correo: String,
        telefono: String,
        comunaId: Long?,
        clave: String,
        confirmarClave: String,
        rol: String,
        empresaId: Long?
    ) {
        val datosValidos = validateAll(rut, nombres, apellidos, correo, telefono, comunaId, clave, confirmarClave)
        val empresaValida = validateEmpresa(rol, empresaId)
        if (!datosValidos || !empresaValida) {
            return
        }
        val idComuna = comunaId ?: return

        _uiState.value = RegistroUiState.Loading(true)

        viewModelScope.launch {
            val result = authRepository.crearCuenta(
                CrearCuentaRequest(
                    rut = RutValidator.normalize(rut),
                    nombres = nombres.trim(),
                    apellidos = apellidos.trim(),
                    correo = correo.trim(),
                    telefono = TelefonoFormatter.paraServidor(telefono),
                    comunaId = idComuna,
                    clave = clave,
                    confirmacionClave = confirmarClave,
                    rol = rol,
                    empresaId = if (rol == "EJECUTIVO") empresaId else null
                )
            )
            _uiState.value = result.fold(
                onSuccess = { RegistroUiState.Success(it) },
                onFailure = { RegistroUiState.Error(it.message ?: "Error de conexión") }
            )
        }
    }

    fun nuevoIntento() {
        _uiState.value = RegistroUiState.Idle
    }

    fun validateRut(rut: String): Boolean {
        return if (rut.isBlank()) {
            _rutError.value = "Ingrese su RUT"
            false
        } else if (!RutValidator.isValid(rut)) {
            _rutError.value = "RUT inválido"
            false
        } else {
            _rutError.value = null
            true
        }
    }

    fun validateNombres(nombres: String): Boolean {
        return if (nombres.isBlank()) {
            _nombresError.value = "Ingrese sus nombres"
            false
        } else if (nombres.length < 2) {
            _nombresError.value = "Nombres muy cortos"
            false
        } else {
            _nombresError.value = null
            true
        }
    }

    fun validateApellidos(apellidos: String): Boolean {
        return if (apellidos.isBlank()) {
            _apellidosError.value = "Ingrese sus apellidos"
            false
        } else if (apellidos.length < 2) {
            _apellidosError.value = "Apellidos muy cortos"
            false
        } else {
            _apellidosError.value = null
            true
        }
    }

    fun validateCorreo(correo: String): Boolean {
        return if (correo.isBlank()) {
            _correoError.value = "Ingrese su correo"
            false
        } else if (!EMAIL_REGEX.matches(correo.trim())) {
            _correoError.value = "Correo inválido"
            false
        } else {
            _correoError.value = null
            true
        }
    }

    fun validateTelefono(telefono: String): Boolean {
        return if (telefono.isBlank()) {
            _telefonoError.value = "Ingrese su teléfono"
            false
        } else if (!telefono.all { it.isDigit() } || telefono.length != 9 || !telefono.startsWith("9")) {
            _telefonoError.value = "Teléfono inválido (9 dígitos)"
            false
        } else {
            _telefonoError.value = null
            true
        }
    }

    fun cargarComunas() {
        viewModelScope.launch {
            authRepository.comunas()
                .onSuccess { _comunas.value = it }
                .onFailure { _uiState.value = RegistroUiState.Error(it.message ?: "No pudimos cargar las comunas.") }
        }
    }

    fun validateComuna(comunaId: Long?): Boolean {
        return if (comunaId == null) {
            _comunaError.value = "Seleccione su comuna"
            false
        } else {
            _comunaError.value = null
            true
        }
    }

    fun validateClave(clave: String): Boolean {
        return if (clave.isBlank()) {
            _claveError.value = "Ingrese una clave"
            false
        } else if (clave.length < 8) {
            _claveError.value = "Mínimo 8 caracteres"
            false
        } else if (!clave.any { it.isUpperCase() }) {
            _claveError.value = "Debe tener una mayúscula"
            false
        } else if (!clave.any { it.isLowerCase() }) {
            _claveError.value = "Debe tener una minúscula"
            false
        } else if (!clave.any { it.isDigit() }) {
            _claveError.value = "Debe tener un número"
            false
        } else if (!clave.any { "!@#$%^&*".contains(it) }) {
            _claveError.value = "Debe tener un símbolo (!@#$%^&*)"
            false
        } else {
            _claveError.value = null
            true
        }
    }

    fun validateConfirmarClave(clave: String, confirmarClave: String): Boolean {
        return if (confirmarClave.isBlank()) {
            _confirmarClaveError.value = "Confirme su clave"
            false
        } else if (clave != confirmarClave) {
            _confirmarClaveError.value = "Las claves no coinciden"
            false
        } else {
            _confirmarClaveError.value = null
            true
        }
    }

    fun validateAll(
        rut: String,
        nombres: String,
        apellidos: String,
        correo: String,
        telefono: String,
        comunaId: Long?,
        clave: String,
        confirmarClave: String
    ): Boolean {
        val rutValid = validateRut(rut)
        val nombresValid = validateNombres(nombres)
        val apellidosValid = validateApellidos(apellidos)
        val correoValid = validateCorreo(correo)
        val telefonoValid = validateTelefono(telefono)
        val comunaValid = validateComuna(comunaId)
        val claveValid = validateClave(clave)
        val confirmarValid = validateConfirmarClave(clave, confirmarClave)

        return rutValid && nombresValid && apellidosValid && correoValid &&
               telefonoValid && comunaValid && claveValid && confirmarValid
    }

    fun registro(
        rut: String,
        nombres: String,
        apellidos: String,
        correo: String,
        telefono: String,
        comunaId: Long?,
        clave: String,
        confirmarClave: String
    ) {
        if (!validateAll(rut, nombres, apellidos, correo, telefono, comunaId, clave, confirmarClave)) {
            return
        }
        val idComuna = comunaId ?: return

        _uiState.value = RegistroUiState.Loading(true)

        viewModelScope.launch {
            val result = authRepository.registro(
                rut = RutValidator.normalize(rut),
                nombres = nombres.trim(),
                apellidos = apellidos.trim(),
                correo = correo.trim(),
                telefono = TelefonoFormatter.paraServidor(telefono),
                comunaId = idComuna,
                clave = clave,
                confirmacionClave = confirmarClave
            )
            _uiState.value = RegistroUiState.Loading(false)

            result.onSuccess { response ->
                _uiState.value = RegistroUiState.Success(response)
            }.onFailure { exception ->
                _uiState.value = RegistroUiState.Error(exception.message ?: "Error de conexión")
            }
        }
    }

    fun clearErrors() {
        _rutError.value = null
        _nombresError.value = null
        _apellidosError.value = null
        _correoError.value = null
        _telefonoError.value = null
        _comunaError.value = null
        _claveError.value = null
        _confirmarClaveError.value = null
        _empresaError.value = null
    }
}