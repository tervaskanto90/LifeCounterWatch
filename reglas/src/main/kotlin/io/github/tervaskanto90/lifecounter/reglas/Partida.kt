package io.github.tervaskanto90.lifecounter.reglas

/** Cómo arranca una partida. Pensado para N jugadores aunque la pantalla muestre menos. */
data class Configuracion(val vidaInicial: Int, val jugadores: Int = 1) {
    init {
        require(vidaInicial in VIDA_INICIAL_POSIBLE) { "Vida inicial fuera de rango: $vidaInicial" }
        require(jugadores >= 1) { "Hace falta al menos un jugador" }
    }

    companion object {
        const val VIDA_COMMANDER = 40
        const val VIDA_CLASICA = 20
        val VIDA_INICIAL_POSIBLE = 1..999
    }
}

/** Lo que pasa en una partida. La lista de eventos es lo único que se guarda. */
sealed interface Evento {
    data class CambioDeVida(val jugador: Int, val cantidad: Int) : Evento

    /** Anula el último cambio que siga en pie. */
    data object Deshacer : Evento
}

/** Un renglón del historial: el cambio y cómo quedó la vida. */
data class Cambio(val jugador: Int, val cantidad: Int, val vida: Int)

/**
 * Una partida es su configuración más la lista de eventos. Todo lo demás se calcula a partir de
 * ahí. No se modifica: cada acción devuelve una partida nueva.
 */
data class Partida(val configuracion: Configuracion, val eventos: List<Evento> = emptyList()) {

    /** Cambios que siguen en pie, del más viejo al más nuevo. */
    val historial: List<Cambio>

    private val vidas: List<Int>

    init {
        val vigentes = mutableListOf<Evento.CambioDeVida>()
        for (evento in eventos) {
            when (evento) {
                is Evento.CambioDeVida -> {
                    require(evento.jugador in 0 until configuracion.jugadores) { "No existe el jugador ${evento.jugador}" }
                    vigentes += evento
                }
                Evento.Deshacer -> vigentes.removeLastOrNull()
            }
        }
        val actuales = IntArray(configuracion.jugadores) { configuracion.vidaInicial }
        historial = vigentes.map { cambio ->
            actuales[cambio.jugador] += cambio.cantidad
            Cambio(cambio.jugador, cambio.cantidad, actuales[cambio.jugador])
        }
        vidas = actuales.toList()
    }

    val puedeDeshacer: Boolean get() = historial.isNotEmpty()

    fun vida(jugador: Int): Int = vidas[jugador]

    /** Recorta [cantidad] para que la vida no se salga de lo que entra en la pantalla. */
    fun recortar(jugador: Int, cantidad: Int): Int {
        val vida = vida(jugador)
        return (vida + cantidad).coerceIn(VIDA_POSIBLE) - vida
    }

    /** La vida puede bajar de cero: hay cartas que dejan seguir jugando. */
    fun cambiarVida(jugador: Int, cantidad: Int): Partida {
        val real = recortar(jugador, cantidad)
        return if (real == 0) this else copy(eventos = eventos + Evento.CambioDeVida(jugador, real))
    }

    fun deshacer(): Partida = if (puedeDeshacer) copy(eventos = eventos + Evento.Deshacer) else this

    companion object {
        val VIDA_POSIBLE = -99..999
    }
}
