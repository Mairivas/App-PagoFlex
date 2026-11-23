package com.example.pagoflex.avisos

import android.content.Context
import java.time.LocalDate

object AvisosPrefs {
    private const val ARCHIVO = "avisos"
    private const val CLAVE_DIAS = "dias"

    fun dias(contexto: Context): Int =
        contexto.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE).getInt(CLAVE_DIAS, 3)

    fun guardarDias(contexto: Context, dias: Int) {
        contexto.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE).edit().putInt(CLAVE_DIAS, dias).apply()
    }

    fun marcarAvisado(contexto: Context, compromisoId: Long, dia: LocalDate): Boolean {
        val prefs = contexto.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
        val clave = "aviso_$compromisoId"
        val valor = dia.toString()
        if (prefs.getString(clave, null) == valor) return false
        prefs.edit().putString(clave, valor).apply()
        return true
    }
}
