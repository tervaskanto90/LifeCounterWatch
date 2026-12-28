package io.github.tervaskanto90.lifecounter.reglas

/** Lo que se cuenta de una partida al terminarla: la vida paso a paso y los momentos que la marcaron. */
class Resumen(partida: Partida) {
    /** La vida de cada jugador al empezar y después de cada cambio que siga en pie. */
    val curvas: List<List<Int>>

    /** El cambio que más vida sacó de una vez, o null si nadie perdió vida. */
    val golpe: Golpe?

    /** El último paso en el que cambió quién iba ganando. Solo de a dos. */
    val vuelta: Int?

    /** [paso] es la posición en la curva. */
    data class Golpe(val jugador: Int, val paso: Int, val cantidad: Int)

    init {
        val jugadores = partida.configuracion.jugadores
        val vidas = MutableList(jugadores) { partida.configuracion.vidaInicial }
        val pasos = List(jugadores) { mutableListOf(vidas[it]) }
        var peor: Golpe? = null
        partida.historial.forEachIndexed { indice, renglon ->
            val cambio = when (renglon.contador) {
                Contador.Vida -> renglon.cantidad
                is Contador.Comandante -> -renglon.cantidad
                Contador.Veneno, Contador.Impuesto -> 0
            }
            vidas[renglon.jugador] += cambio
            pasos.forEachIndexed { jugador, curva -> curva += vidas[jugador] }
            if (cambio < (peor?.cantidad ?: 0)) peor = Golpe(renglon.jugador, indice + 1, cambio)
        }
        curvas = pasos
        golpe = peor
        vuelta = if (jugadores == 2) ultimaVuelta(pasos[0], pasos[1]) else null
    }

    /** Hasta dónde bajó la vida de ese jugador. */
    fun minimo(jugador: Int): Int = curvas[jugador].min()

    private fun ultimaVuelta(unos: List<Int>, otros: List<Int>): Int? {
        var adelante = 0
        var paso: Int? = null
        for (indice in unos.indices) {
            val ahora = unos[indice].compareTo(otros[indice])
            if (ahora == 0) continue
            if (adelante != 0 && ahora != adelante) paso = indice
            adelante = ahora
        }
        return paso
    }
}
