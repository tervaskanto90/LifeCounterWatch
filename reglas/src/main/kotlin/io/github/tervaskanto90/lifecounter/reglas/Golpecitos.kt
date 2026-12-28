package io.github.tervaskanto90.lifecounter.reglas

/**
 * Un número contado con vibraciones: muy largas las centenas, largas las decenas y cortas las
 * unidades. Alterna silencio y vibración, en milisegundos, empezando por el silencio. Con cero o
 * menos va una sola, bien larga.
 */
fun golpecitos(numero: Int): LongArray {
    if (numero <= 0) return longArrayOf(0, 1200)
    val grupos = listOf(numero / 100 to 700L, numero / 10 % 10 to 320L, numero % 10 to 100L).filter { it.first > 0 }
    val tiempos = mutableListOf<Long>()
    grupos.forEachIndexed { indice, (veces, largo) ->
        repeat(veces) { vez ->
            tiempos += when {
                vez > 0 -> 200L
                indice > 0 -> 550L
                else -> 0L
            }
            tiempos += largo
        }
    }
    return tiempos.toLongArray()
}
