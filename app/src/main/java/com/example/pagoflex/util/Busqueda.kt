package com.example.pagoflex.util

import java.text.Normalizer

object Busqueda {
    const val TAMANO_PAGINA = 10

    fun normalizar(texto: String): String =
        Normalizer.normalize(texto, Normalizer.Form.NFD).replace(Regex("\\p{M}"), "").lowercase().trim()

    fun coincide(textos: List<String?>, consulta: String): Boolean {
        val buscada = normalizar(consulta)
        if (buscada.isEmpty()) return true
        return textos.any { it != null && normalizar(it).contains(buscada) }
    }
}

object Imagen {
    const val LADO_MAXIMO = 1024

    fun escala(ancho: Int, alto: Int, maximo: Int = LADO_MAXIMO): Pair<Int, Int> {
        val mayor = maxOf(ancho, alto)
        if (mayor <= maximo) return ancho to alto
        val factor = maximo.toDouble() / mayor
        return Math.round(ancho * factor).toInt() to Math.round(alto * factor).toInt()
    }
}
