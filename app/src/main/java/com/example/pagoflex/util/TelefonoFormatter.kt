package com.example.pagoflex.util

object TelefonoFormatter {
    fun paraServidor(telefono: String): String {
        val digitos = telefono.filter { it.isDigit() }
        if (digitos.length != 9) return telefono
        return "+56 ${digitos[0]} ${digitos.substring(1, 5)} ${digitos.substring(5)}"
    }
}
