package com.example.pagoflex.data

import com.example.pagoflex.data.remote.dto.LoginResponse

object Session {
    var token: String? = null
        private set
    var id: Long = 0
        private set
    var nombre: String = ""
        private set
    var rol: String = ""
        private set
    var empresaId: Long? = null
        private set
    var rut: String? = null

    fun iniciar(respuesta: LoginResponse) {
        token = respuesta.token
        id = respuesta.id
        nombre = respuesta.nombre
        rol = respuesta.rol
        empresaId = respuesta.empresaId
        rut = null
    }

    fun actualizarNombre(nuevo: String) {
        nombre = nuevo
    }

    fun cerrar() {
        token = null
        id = 0
        nombre = ""
        rol = ""
        empresaId = null
        rut = null
    }
}
