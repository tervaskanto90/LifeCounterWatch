package io.github.tervaskanto90.lifecounter.reglas

/**
 * Pasa una partida a texto y la vuelve a leer. Un renglón por evento, para que sea fácil de revisar
 * y de leer desde otra plataforma. El primer renglón es la versión del formato.
 */
object TextoDePartida {
    /** Sin rivales en el renglón de inicio y con la vida como único contador. */
    private const val VERSION_1 = "vidas 1"
    private const val VERSION_2 = "vidas 2"

    /** Renglón opcional con la hora de inicio, desde la 0.7.0. */
    private const val EMPEZO = "empezo"

    fun escribir(partida: Partida): String = buildString {
        val configuracion = partida.configuracion
        appendLine(VERSION_2)
        appendLine("inicio ${configuracion.vidaInicial} ${configuracion.jugadores} ${configuracion.rivales}")
        partida.empezo?.let { appendLine("$EMPEZO $it") }
        for (evento in partida.eventos) {
            when (evento) {
                is Evento.Cambio -> appendLine("${nombre(evento.contador)} ${evento.jugador} ${evento.cantidad}")
                Evento.Deshacer -> appendLine("deshacer")
            }
        }
    }

    /** Devuelve null si el texto no es una partida válida. */
    fun leer(texto: String): Partida? = try {
        val renglones = texto.lines().filter { it.isNotBlank() }
        val inicio = renglones[1].split(' ')
        require(inicio[0] == "inicio")
        val empezo = renglones.getOrNull(2)?.takeIf { it.startsWith("$EMPEZO ") }
        val numeros = inicio.drop(1).map { it.toInt() }
        Partida(
            configuracion = when (renglones[0]) {
                VERSION_1 -> Configuracion.para(numeros[0], numeros[1])
                VERSION_2 -> Configuracion(numeros[0], numeros[1], numeros[2])
                else -> throw IllegalArgumentException("Versión desconocida: ${renglones[0]}")
            },
            eventos = renglones.drop(if (empezo == null) 2 else 3).map(::leerEvento),
            empezo = empezo?.substringAfter(' ')?.toLong(),
        )
    } catch (_: IllegalArgumentException) {
        null
    } catch (_: IndexOutOfBoundsException) {
        null
    }

    private fun leerEvento(renglon: String): Evento {
        if (renglon == "deshacer") return Evento.Deshacer
        val (contador, jugador, cantidad) = renglon.split(' ').also { require(it.size == 3) }
        return Evento.Cambio(jugador.toInt(), leerContador(contador), cantidad.toInt())
    }

    private fun nombre(contador: Contador): String = when (contador) {
        Contador.Vida -> "vida"
        Contador.Veneno -> "veneno"
        Contador.Impuesto -> "impuesto"
        is Contador.Comandante -> "comandante${contador.rival}"
    }

    private fun leerContador(nombre: String): Contador = when (nombre) {
        "vida" -> Contador.Vida
        "veneno" -> Contador.Veneno
        "impuesto" -> Contador.Impuesto
        else -> {
            require(nombre.startsWith("comandante")) { "Contador desconocido: $nombre" }
            Contador.Comandante(nombre.removePrefix("comandante").toInt())
        }
    }
}
