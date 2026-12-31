package io.github.tervaskanto90.lifecounter.reglas

/** Lo que se cuenta de cada jugador. */
sealed interface Contador {
    data object Vida : Contador

    data object Veneno : Contador

    /** Cuántas veces se lanzó el comandante propio: cada una lo encarece. */
    data object Impuesto : Contador

    /** Daño recibido del comandante de un rival. Cargarlo también baja la vida. */
    data class Comandante(val rival: Int) : Contador
}

/**
 * Cómo arranca una partida. Pensado para N jugadores aunque la pantalla muestre menos.
 * [rivales] es de cuántos comandantes puede recibir daño cada jugador; 0 si no se juega con ellos.
 */
data class Configuracion(val vidaInicial: Int, val jugadores: Int = 1, val rivales: Int = 0) {
    init {
        require(vidaInicial in VIDA_INICIAL_POSIBLE) { "Vida inicial fuera de rango: $vidaInicial" }
        require(jugadores >= 1) { "Hace falta al menos un jugador" }
        require(rivales in 0..MAXIMO_DE_RIVALES) { "Cantidad de rivales fuera de rango: $rivales" }
    }

    /** En el orden en que se recorren, con la vida cerca de todo lo demás. */
    val contadores: List<Contador>
        get() = listOfNotNull(Contador.Impuesto.takeIf { rivales > 0 }, Contador.Veneno, Contador.Vida) +
            List(rivales) { Contador.Comandante(it) }

    companion object {
        const val VIDA_COMMANDER = 40
        const val VIDA_CLASICA = 20
        const val MAXIMO_DE_RIVALES = 9

        /** Una mesa de cuatro. */
        const val RIVALES_DE_SIEMPRE = 3

        /** Los que se pueden elegir al empezar. */
        val RIVALES_A_ELEGIR = 1..5
        val VIDA_INICIAL_POSIBLE = 1..999

        /**
         * La clásica no lleva daño de comandante. En las demás, llevando solo mi vida entran los
         * [rivales] de la mesa; con dos en el mismo reloj, el rival de cada uno es el otro.
         */
        fun para(vidaInicial: Int, jugadores: Int, rivales: Int = RIVALES_DE_SIEMPRE) = Configuracion(
            vidaInicial = vidaInicial,
            jugadores = jugadores,
            rivales = when {
                vidaInicial == VIDA_CLASICA -> 0
                jugadores == 1 -> rivales
                else -> jugadores - 1
            },
        )
    }
}

/** Lo que pasa en una partida. La lista de eventos es lo único que se guarda. */
sealed interface Evento {
    data class Cambio(val jugador: Int, val contador: Contador, val cantidad: Int) : Evento

    /** Anula el último cambio que siga en pie. */
    data object Deshacer : Evento
}

/** Un renglón del historial: el cambio y en cuánto quedó ese contador. */
data class Renglon(val jugador: Int, val contador: Contador, val cantidad: Int, val valor: Int)

/**
 * Una partida es su configuración más la lista de eventos. Todo lo demás se calcula a partir de
 * ahí. No se modifica: cada acción devuelve una partida nueva. [empezo] es la hora de inicio, en
 * milisegundos; las que se guardaron con versiones viejas no la tienen.
 */
data class Partida(
    val configuracion: Configuracion,
    val eventos: List<Evento> = emptyList(),
    val empezo: Long? = null,
) {

    /** Cambios que siguen en pie, del más viejo al más nuevo. */
    val historial: List<Renglon>

    private val valores = mutableMapOf<Pair<Int, Contador>, Int>()

    init {
        val vigentes = mutableListOf<Evento.Cambio>()
        for (evento in eventos) {
            when (evento) {
                is Evento.Cambio -> {
                    require(evento.jugador in 0 until configuracion.jugadores) { "No existe el jugador ${evento.jugador}" }
                    require(evento.contador in configuracion.contadores) { "No existe el contador ${evento.contador}" }
                    vigentes += evento
                }
                Evento.Deshacer -> vigentes.removeLastOrNull()
            }
        }
        historial = vigentes.map { (jugador, contador, cantidad) ->
            sumar(jugador, contador, cantidad)
            if (contador is Contador.Comandante) sumar(jugador, Contador.Vida, -cantidad)
            Renglon(jugador, contador, cantidad, valor(jugador, contador))
        }
    }

    private fun sumar(jugador: Int, contador: Contador, cantidad: Int) {
        valores[jugador to contador] = valor(jugador, contador) + cantidad
    }

    val puedeDeshacer: Boolean get() = historial.isNotEmpty()

    fun valor(jugador: Int, contador: Contador): Int = valores[jugador to contador]
        ?: if (contador == Contador.Vida) configuracion.vidaInicial else 0

    fun vida(jugador: Int): Int = valor(jugador, Contador.Vida)

    /** Cuánto más cuesta lanzar el comandante la próxima vez. */
    fun recargo(jugador: Int): Int = valor(jugador, Contador.Impuesto) * RECARGO_POR_VEZ

    /** Cuántos minutos lleva a esta hora, o null si no se sabe o si quedó abierta de otro día. */
    fun minutos(ahora: Long): Int? =
        empezo?.let { ((ahora - it) / 60_000).toInt() }?.takeIf { it in 0..MINUTOS_CREIBLES }

    /** Cuánto apremia la vida, de 0 a 1: empieza con un cuarto de la inicial. Si ya perdió, vale 0. */
    fun peligro(jugador: Int): Float {
        val limite = configuracion.vidaInicial / 4
        val vida = vida(jugador)
        return if (vida !in 1..limite || avisos(jugador).isNotEmpty()) 0f else (limite - vida + 1f) / limite
    }

    /** Los contadores que ya llegaron al número con el que se pierde. */
    fun avisos(jugador: Int): List<Contador> = configuracion.contadores.filter { contador ->
        val valor = valor(jugador, contador)
        when (contador) {
            Contador.Vida -> valor <= 0
            Contador.Veneno -> valor >= VENENO_FATAL
            Contador.Impuesto -> false
            is Contador.Comandante -> valor >= COMANDANTE_FATAL
        }
    }

    /** Recorta [cantidad] para que ningún número se salga de lo que entra en la pantalla. */
    fun recortar(jugador: Int, contador: Contador, cantidad: Int): Int {
        val valor = valor(jugador, contador)
        val posible = if (contador == Contador.Vida) VIDA_POSIBLE else OTROS_POSIBLE
        val real = (valor + cantidad).coerceIn(posible) - valor
        if (contador !is Contador.Comandante) return real
        val vida = vida(jugador)
        return vida - (vida - real).coerceIn(VIDA_POSIBLE)
    }

    /** La vida puede bajar de cero: hay cartas que dejan seguir jugando. */
    fun cambiar(jugador: Int, contador: Contador, cantidad: Int): Partida {
        val real = recortar(jugador, contador, cantidad)
        return if (real == 0) this else copy(eventos = eventos + Evento.Cambio(jugador, contador, real))
    }

    fun deshacer(): Partida = if (puedeDeshacer) copy(eventos = eventos + Evento.Deshacer) else this

    companion object {
        const val VENENO_FATAL = 10
        const val COMANDANTE_FATAL = 21
        const val RECARGO_POR_VEZ = 2
        private const val MINUTOS_CREIBLES = 12 * 60
        val VIDA_POSIBLE = -99..999
        val OTROS_POSIBLE = 0..99
    }
}
