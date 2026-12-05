package com.example.pagoflex.data.remote

import com.example.pagoflex.data.remote.dto.ComunaDto
import com.example.pagoflex.data.remote.dto.CrearCuentaRequest
import com.example.pagoflex.data.remote.dto.EmpresaDto
import com.example.pagoflex.data.remote.dto.LoginRequest
import com.example.pagoflex.data.remote.dto.LoginResponse
import com.example.pagoflex.data.remote.dto.RegistroRequest
import com.example.pagoflex.data.remote.dto.RegistroResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("api/auth/registro")
    suspend fun registro(@Body request: RegistroRequest): Response<RegistroResponse>

    @GET("api/comunas")
    suspend fun comunas(): Response<List<ComunaDto>>

    @POST("api/usuarios/cuentas")
    suspend fun crearCuenta(@Body request: CrearCuentaRequest): Response<RegistroResponse>

    @GET("api/compromisos/empresas")
    suspend fun empresas(): Response<List<EmpresaDto>>
}