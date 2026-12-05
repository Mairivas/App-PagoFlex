package com.example.pagoflex.data.repository

import com.example.pagoflex.data.remote.ApiModule
import com.example.pagoflex.data.remote.AuthApi
import com.example.pagoflex.data.remote.dto.CrearCuentaRequest
import com.example.pagoflex.data.remote.dto.EmpresaDto
import com.example.pagoflex.data.remote.dto.ComunaDto
import com.example.pagoflex.data.remote.dto.LoginRequest
import com.example.pagoflex.data.remote.dto.LoginResponse
import com.example.pagoflex.data.remote.dto.RegistroRequest
import com.example.pagoflex.data.remote.dto.RegistroResponse
import com.google.gson.JsonParser
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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
            Result.failure(Exception(MENSAJE_SIN_CONEXION))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun registro(
        rut: String,
        nombres: String,
        apellidos: String,
        correo: String,
        telefono: String,
        comunaId: Long,
        clave: String,
        confirmacionClave: String
    ): Result<RegistroResponse> = withContext(dispatcher) {
        try {
            val response = authApi.registro(
                RegistroRequest(rut, nombres, apellidos, correo, telefono, comunaId, clave, confirmacionClave)
            )
            if (response.isSuccessful) {
                response.body()?.let { Result.success(it) } ?: Result.failure(Exception("Respuesta vacía"))
            } else {
                Result.failure(Exception(mensajeServidor(response.errorBody()?.string())))
            }
        } catch (e: IOException) {
            Result.failure(Exception(MENSAJE_SIN_CONEXION))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun crearCuenta(request: CrearCuentaRequest): Result<RegistroResponse> = withContext(dispatcher) {
        try {
            val response = authApi.crearCuenta(request)
            if (response.isSuccessful) {
                response.body()?.let { Result.success(it) } ?: Result.failure(Exception("Respuesta vacía"))
            } else {
                Result.failure(Exception(mensajeServidor(response.errorBody()?.string())))
            }
        } catch (e: IOException) {
            Result.failure(Exception(MENSAJE_SIN_CONEXION))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun empresas(): Result<List<EmpresaDto>> = withContext(dispatcher) {
        try {
            val response = authApi.empresas()
            if (response.isSuccessful) {
                Result.success(response.body().orEmpty())
            } else {
                Result.failure(Exception("No pudimos cargar las empresas. Intenta de nuevo."))
            }
        } catch (e: IOException) {
            Result.failure(Exception(MENSAJE_SIN_CONEXION))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun comunas(): Result<List<ComunaDto>> = withContext(dispatcher) {
        try {
            val response = authApi.comunas()
            if (response.isSuccessful) {
                Result.success(response.body().orEmpty().sortedBy { it.nombre })
            } else {
                Result.failure(Exception("No pudimos cargar las comunas. Intenta de nuevo."))
            }
        } catch (e: IOException) {
            Result.failure(Exception(MENSAJE_SIN_CONEXION))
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

    private fun mensajeLogin(codigo: Int): String = when (codigo) {
        400 -> "Revisa que el correo y la clave estén bien escritos."
        401 -> "Correo o clave incorrectos."
        else -> "No pudimos iniciar tu sesión. Intenta de nuevo en un momento."
    }

    private fun mensajeServidor(cuerpo: String?): String {
        val porDefecto = "No pudimos crear tu cuenta. Revisa los datos e intenta de nuevo."
        if (cuerpo.isNullOrBlank()) return porDefecto
        return try {
            val json = JsonParser.parseString(cuerpo).asJsonObject
            when {
                json.has("mensaje") -> json.get("mensaje").asString
                json.has("errores") -> json.getAsJsonObject("errores").entrySet().first().value.asString
                else -> porDefecto
            }
        } catch (e: Exception) {
            porDefecto
        }
    }

    private companion object {
        const val MENSAJE_SIN_CONEXION = "No se pudo conectar con el servidor. Revisa tu conexión e intenta de nuevo."
    }
}
