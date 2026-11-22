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
data class UsuarioDto(
    val id: Long,
    val rut: String,
    val nombres: String,
    val apellidos: String,
    val correo: String,
    val telefono: String,
    val comuna: String,
    val rol: String,
    val empresaId: Long?
)

@Serializable
data class RegistroRequest(
    val rut: String,
    val nombres: String,
    val apellidos: String,
    val correo: String,
    val telefono: String,
    val comuna: String,
    val clave: String,
    val confirmarClave: String
)

@Serializable
data class RegistroResponse(
    val mensaje: String,
    val usuario: UsuarioDto
)

@Serializable
data class ErrorResponse(
    val mensaje: String,
    val codigo: String?
)