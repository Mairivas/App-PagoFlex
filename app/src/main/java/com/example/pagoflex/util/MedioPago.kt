package com.example.pagoflex.util

import java.time.YearMonth

object MedioPago {
    const val DIRECTO = "Pago directo"
    const val TARJETA = "Tarjeta de débito o crédito"
    const val TRANSFERENCIA = "Transferencia bancaria"

    val MEDIOS = listOf(DIRECTO, TARJETA, TRANSFERENCIA)
    val BANCOS = listOf("Banco Estado", "Banco de Chile", "Santander", "BCI", "Itaú", "Scotiabank")
    val TIPOS_CUENTA = listOf("Cuenta corriente", "Cuenta vista", "Cuenta RUT")

    fun validarTarjeta(titular: String, numero: String, vencimiento: String, cvv: String, hoy: YearMonth = YearMonth.now()): String? {
        if (titular.isBlank()) return "Escribe el nombre que aparece en la tarjeta."
        if (numero.length != 16 || !numero.all { it.isDigit() }) return "El número de tarjeta debe tener 16 dígitos."
        if (vencimiento.length != 4 || !vencimiento.all { it.isDigit() }) return "Escribe el vencimiento como MMAA, por ejemplo 0828."
        val mes = vencimiento.substring(0, 2).toInt()
        val anio = 2000 + vencimiento.substring(2).toInt()
        if (mes !in 1..12) return "El mes del vencimiento no es válido."
        if (YearMonth.of(anio, mes).isBefore(hoy)) return "La tarjeta está vencida."
        if (cvv.length != 3 || !cvv.all { it.isDigit() }) return "El código de seguridad tiene 3 dígitos."
        return null
    }

    fun validarTransferencia(banco: String?, tipoCuenta: String?, numeroCuenta: String, rutTitular: String): String? {
        if (banco == null) return "Elige el banco desde el que transferirás."
        if (tipoCuenta == null) return "Elige el tipo de cuenta."
        if (numeroCuenta.length !in 6..12 || !numeroCuenta.all { it.isDigit() }) return "El número de cuenta debe tener entre 6 y 12 dígitos."
        if (!RutValidator.isValid(rutTitular)) return "Revisa el RUT del titular: el dígito verificador no corresponde."
        return null
    }

    fun nombreParaGuardar(medio: String, banco: String?): String? = when (medio) {
        DIRECTO -> null
        TRANSFERENCIA -> "Transferencia · ${banco ?: "banco"}"
        else -> medio
    }
}
