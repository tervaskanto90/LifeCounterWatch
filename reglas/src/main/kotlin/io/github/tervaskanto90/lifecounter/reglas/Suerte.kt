package io.github.tervaskanto90.lifecounter.reglas

import kotlin.random.Random

/** Lo que se puede tirar. No toca la partida. */
enum class Suerte(val caras: Int) {
    Dado6(6),
    Moneda(2),
    Dado20(20),
    ;

    /** De 1 a [caras]. En la moneda, 1 es cara y 2 es ceca. */
    fun tirar(azar: Random): Int = azar.nextInt(1, caras + 1)
}
