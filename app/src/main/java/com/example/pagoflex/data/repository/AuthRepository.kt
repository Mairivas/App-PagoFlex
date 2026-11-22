package com.example.pagoflex.data.repository

import com.example.pagoflex.data.remote.ApiModule
import com.example.pagoflex.data.remote.AuthApi
import com.example.pagoflex.data.remote.dto.LoginRequest
import com.example.pagoflex.data.remote.dto.LoginResponse
import com.example.pagoflex.data.remote.dto.RegistroRequest
import com.example.pagoflex.data.remote.dto.RegistroResponse
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import java.io.IOException

class AuthRepository(
    private val context: android.content.Context,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    private val tokenDataStore = TokenDataStore(context)

    private val authApi: AuthApi by lazy {
        ApiModule.provideRetrofit(
            context,
            { tokenDataStore.getTokenSync() },
            dispatcher
        ).create(AuthApi::class.java)
    }

    suspend fun login(correo: String, clave: String): Result<LoginResponse> = withContext(dispatcher) {
        try {
            val response = authApi.login(LoginRequest(correo, clave))
            if (response.isSuccessful) {
                response.body()?.let { Result.success(it) } ?: Result.failure(Exception("Respuesta vacía"))
            } else {
                Result.failure(Exception(mensajeLogin(response.code())))
            }
        } catch (e: IOException) {
            Result.failure(Exception("No se pudo conectar con el servidor. Revisa tu conexión e intenta de nuevo."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun mensajeLogin(codigo: Int): String = when (codigo) {
        400 -> "Revisa que el correo y la clave estén bien escritos."
        401 -> "Correo o clave incorrectos."
        else -> "No pudimos iniciar tu sesión. Intenta de nuevo en un momento."
    }

    suspend fun registro(
        rut: String,
        nombres: String,
        apellidos: String,
        correo: String,
        telefono: String,
        comuna: String,
        clave: String,
        confirmarClave: String
    ): Result<RegistroResponse> = withContext(dispatcher) {
        try {
            val response = authApi.registro(RegistroRequest(
                rut = rut,
                nombres = nombres,
                apellidos = apellidos,
                correo = correo,
                telefono = telefono,
                comuna = comuna,
                clave = clave,
                confirmarClave = confirmarClave
            ))
            if (response.isSuccessful) {
                response.body()?.let { Result.success(it) } ?: Result.failure(Exception("Respuesta vacía"))
            } else {
                Result.failure(Exception("Error ${response.code()}: ${response.errorBody()?.string()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveToken(token: String) {
        tokenDataStore.saveToken(token)
    }

    suspend fun clearToken() {
        tokenDataStore.clearToken()
    }
}