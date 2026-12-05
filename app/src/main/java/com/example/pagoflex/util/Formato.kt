package com.example.pagoflex.util

import com.google.gson.JsonParser

object Formato {

    fun uf(monto: Int, valorUf: Double?): String? {
        if (valorUf == null || valorUf <= 0) return null
        return String.format(java.util.Locale("es", "CL"), "%,.2f UF", monto / valorUf)
    }
    fun clp(monto: Int): String {
        val signo = if (monto < 0) "-" else ""
        val digitos = Math.abs(monto).toString().reversed().chunked(3).joinToString(".").reversed()
        return "$signo$ $digitos"
    }

    fun fecha(iso: String?): String {
        if (iso.isNullOrBlank()) return "-"
        val dia = iso.substringBefore("T").split("-")
        return if (dia.size == 3) "${dia[2]}-${dia[1]}-${dia[0]}" else iso
    }

    fun fechaHora(iso: String?): String {
        if (iso.isNullOrBlank()) return "-"
        val hora = if (iso.contains("T")) iso.substringAfter("T").take(5) else ""
        return "${fecha(iso)} $hora".trim()
    }

    fun estado(codigo: String): String = when (codigo) {
        "PENDIENTE" -> "Pendiente"
        "VENCIDO" -> "Vencido"
        "PAGADO" -> "Pagado"
        "EN_REVISION" -> "En revisión"
        "ANULADO" -> "Anulado"
        "ABIERTO" -> "Abierto"
        "EN_GESTION" -> "En gestión"
        "RESUELTO" -> "Resuelto"
        else -> codigo
    }

    fun cuota(numero: Int?, total: Int?): String =
        if (numero == null || total == null) "Sin cuotas" else "Cuota $numero/$total"
}

object Errores {
    const val SIN_CONEXION = "No se pudo conectar con el servidor. Revisa tu conexión e intenta de nuevo."
    private const val GENERICO = "Algo salió mal. Intenta de nuevo en un momento."

    fun mensaje(codigo: Int, cuerpo: String?): String {
        val delServidor = extraer(cuerpo)
        if (delServidor != null) return delServidor
        return when (codigo) {
            401 -> "Tu sesión expiró. Vuelve a iniciar sesión."
            403 -> "Tu perfil no tiene acceso a esta opción."
            404 -> "No encontramos lo que buscabas."
            else -> GENERICO
        }
    }

    private fun extraer(cuerpo: String?): String? {
        if (cuerpo.isNullOrBlank()) return null
        return try {
            val json = JsonParser.parseString(cuerpo).asJsonObject
            when {
                json.has("mensaje") -> json.get("mensaje").asString
                json.has("errores") -> json.getAsJsonObject("errores").entrySet().first().value.asString
                else -> null
            }
        } catch (e: Exception) {
            null
        }
    }
}
