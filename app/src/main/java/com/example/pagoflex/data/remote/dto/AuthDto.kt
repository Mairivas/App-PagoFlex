package com.example.pagoflex.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val correo: String,
    val clave: String
)

@Serializable
data class LoginResponse(
    val token: String,
    val id: Long,
    val nombre: String,
    val correo: String,
    val rol: String,
    val empresaId: Long?
)

@Serializable
data class ComunaDto(
    val id: Long,
    val nombre: String
)

@Serializable
data class RegistroRequest(
    val rut: String,
    val nombres: String,
    val apellidos: String,
    val correo: String,
    val telefono: String,
    val comunaId: Long,
    val clave: String,
    val confirmacionClave: String
)

@Serializable
data class CrearCuentaRequest(
    val rut: String,
    val nombres: String,
    val apellidos: String,
    val correo: String,
    val telefono: String,
    val comunaId: Long,
    val clave: String,
    val confirmacionClave: String,
    val rol: String,
    val empresaId: Long?
)

@Serializable
data class EmpresaDto(
    val id: Long,
    val nombre: String
)

@Serializable
data class RegistroResponse(
    val id: Long,
    val rut: String,
    val nombres: String,
    val apellidos: String,
    val correo: String,
    val telefono: String?,
    val comunaNombre: String?,
    val rol: String
)
