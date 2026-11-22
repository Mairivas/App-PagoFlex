package com.example.pagoflex.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pagoflex.data.repository.AuthRepository
import com.example.pagoflex.data.remote.dto.LoginResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.Result

sealed interface LoginUiState {
    data class Loading(val isLoading: Boolean) : LoginUiState
    data class Success(val response: LoginResponse) : LoginUiState
    data class Error(val message: String) : LoginUiState
    object Idle : LoginUiState
}

sealed interface LoginFieldError {
    data class Email(val message: String?) : LoginFieldError
    data class Password(val message: String?) : LoginFieldError
    object None : LoginFieldError
}

class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private companion object {
        val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState = _uiState.asStateFlow()

    private val _emailError = MutableStateFlow<String?>(null)
    val emailError = _emailError.asStateFlow()

    private val _passwordError = MutableStateFlow<String?>(null)
    val passwordError = _passwordError.asStateFlow()

    fun validateEmail(email: String): Boolean {
        return if (email.isBlank()) {
            _emailError.value = "Ingrese su correo"
            false
        } else if (!EMAIL_REGEX.matches(email.trim())) {
            _emailError.value = "Correo inválido"
            false
        } else {
            _emailError.value = null
            true
        }
    }

    fun validatePassword(password: String): Boolean {
        return if (password.isBlank()) {
            _passwordError.value = "Ingrese su clave"
            false
        } else if (password.length < 6) {
            _passwordError.value = "La clave debe tener al menos 6 caracteres"
            false
        } else {
            _passwordError.value = null
            true
        }
    }

    fun login(email: String, password: String) {
        val emailValid = validateEmail(email)
        val passwordValid = validatePassword(password)

        if (!emailValid || !passwordValid) {
            return
        }

        _uiState.value = LoginUiState.Loading(true)

        viewModelScope.launch {
            val result = authRepository.login(email.trim(), password)
            _uiState.value = LoginUiState.Loading(false)

            result.onSuccess { response ->
                authRepository.saveToken(response.token)
                _uiState.value = LoginUiState.Success(response)
            }.onFailure { exception ->
                _uiState.value = LoginUiState.Error(exception.message ?: "Error de conexión")
            }
        }
    }

    fun clearErrors() {
        _emailError.value = null
        _passwordError.value = null
    }
}