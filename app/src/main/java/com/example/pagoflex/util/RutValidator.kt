package com.example.pagoflex.util

object RutValidator {
    fun normalize(rut: String): String {
        return rut.filter { it.isDigit() || it == 'k' || it == 'K' }.uppercase()
    }

    fun isValid(rut: String): Boolean {
        val cleaned = normalize(rut)
        if (cleaned.length < 2) return false

        val body = cleaned.substring(0, cleaned.length - 1)
        val dv = cleaned.last()

        if (!body.all { it.isDigit() }) return false

        var sum = 0
        var multiplier = 2
        for (i in body.length - 1 downTo 0) {
            sum += body[i].digitToInt() * multiplier
            multiplier = if (multiplier == 7) 2 else multiplier + 1
        }

        val remainder = sum % 11
        val expectedDv = when (remainder) {
            0 -> '0'
            1 -> 'K'
            else -> (11 - remainder).toString().first()
        }

        return dv == expectedDv
    }

    fun format(rut: String): String {
        val cleaned = normalize(rut)
        if (cleaned.length < 2) return rut

        val body = cleaned.substring(0, cleaned.length - 1)
        val dv = cleaned.last()
        val formattedBody = body.reversed().chunked(3).joinToString(".").reversed()
        return "$formattedBody-$dv"
    }

    fun formatMasked(rut: String): String {
        val cleaned = normalize(rut)
        if (cleaned.length < 2) return rut

        val body = cleaned.substring(0, cleaned.length - 1)
        val dv = cleaned.last()
        val groups = body.reversed().chunked(3).map { it.reversed() }.reversed()

        if (groups.size == 1) {
            return "${body.first()}*-$dv"
        }
        val hidden = groups.drop(1).joinToString(".") { "*" }
        return "${groups.first()}.$hidden-$dv"
    }
}
