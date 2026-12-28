package io.github.tervaskanto90.lifecounter.reglas

import java.text.Normalizer

/** Un cambio dicho en voz alta. Siempre se muestra antes de aplicarlo. */
data class Orden(val cantidad: Int, val contador: Contador = Contador.Vida, val esDelRival: Boolean = false) {
    companion object {
        /** Sin decir más o menos, la vida baja y el veneno sube. Devuelve null si no hay un número. */
        fun entender(texto: String): Orden? {
            val limpio = Normalizer.normalize(texto.lowercase().replace('−', '-'), Normalizer.Form.NFD)
                .filter { it.code < 128 }
            val palabras = Regex("[a-z]+|[0-9]+|[+-]").findAll(limpio).map { it.value }.toList()
            val escrito = palabras.firstOrNull { it.first().isDigit() }
            val numero = if (escrito != null) escrito.toIntOrNull() else palabras.sumOf { NUMEROS[it] ?: 0 }
            if (numero == null || numero !in 1..999) return null
            val contador = if ("veneno" in palabras) Contador.Veneno else Contador.Vida
            val baja = when {
                palabras.any { it in RESTAN } -> true
                palabras.any { it in SUMAN } -> false
                else -> contador == Contador.Vida
            }
            return Orden(if (baja) -numero else numero, contador, palabras.any { it in DEL_RIVAL })
        }

        private val RESTAN = setOf("-", "menos", "pierdo", "perdi", "pierde", "perdio", "resta", "restar", "baja", "saca", "sacar")
        private val SUMAN = setOf("+", "mas", "gano", "gane", "gana", "suma", "sumar", "sube", "agrega")
        private val DEL_RIVAL = setOf("rival", "oponente", "contrario")
        private val NUMEROS = buildMap {
            listOf(
                "un", "dos", "tres", "cuatro", "cinco", "seis", "siete", "ocho", "nueve", "diez", "once", "doce", "trece",
                "catorce", "quince", "dieciseis", "diecisiete", "dieciocho", "diecinueve", "veinte", "veintiuno", "veintidos",
                "veintitres", "veinticuatro", "veinticinco", "veintiseis", "veintisiete", "veintiocho", "veintinueve",
            ).forEachIndexed { indice, nombre -> put(nombre, indice + 1) }
            put("uno", 1)
            put("una", 1)
            put("veintiun", 21)
            listOf("treinta", "cuarenta", "cincuenta", "sesenta", "setenta", "ochenta", "noventa")
                .forEachIndexed { indice, nombre -> put(nombre, 30 + indice * 10) }
            put("cien", 100)
            put("ciento", 100)
            put("doscientos", 200)
        }
    }
}
