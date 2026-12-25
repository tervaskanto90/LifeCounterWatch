package io.github.tervaskanto90.lifecounter.reglas

/**
 * Pasa una partida a texto y la vuelve a leer. Un renglón por evento, para que sea fácil de revisar
 * y de leer desde otra plataforma. El primer renglón es la versión del formato.
 */
object TextoDePartida {
    private const val VERSION = "vidas 1"

    fun escribir(partida: Partida): String = buildString {
        appendLine(VERSION)
        appendLine("inicio ${partida.configuracion.vidaInicial} ${partida.configuracion.jugadores}")
        for (evento in partida.eventos) {
            when (evento) {
                is Evento.CambioDeVida -> appendLine("vida ${evento.jugador} ${evento.cantidad}")
                Evento.Deshacer -> appendLine("deshacer")
            }
        }
    }

    /** Devuelve null si el texto no es una partida válida. */
    fun leer(texto: String): Partida? = try {
        val renglones = texto.lines().filter { it.isNotBlank() }
        require(renglones[0] == VERSION)
        val inicio = renglones[1].split(' ')
        require(inicio.size == 3 && inicio[0] == "inicio")
        Partida(
            configuracion = Configuracion(vidaInicial = inicio[1].toInt(), jugadores = inicio[2].toInt()),
            eventos = renglones.drop(2).map(::leerEvento),
        )
    } catch (_: IllegalArgumentException) {
        null
    } catch (_: IndexOutOfBoundsException) {
        null
    }

    private fun leerEvento(renglon: String): Evento {
        val partes = renglon.split(' ')
        return when {
            partes == listOf("deshacer") -> Evento.Deshacer
            partes.size == 3 && partes[0] == "vida" -> Evento.CambioDeVida(partes[1].toInt(), partes[2].toInt())
            else -> throw IllegalArgumentException("Renglón desconocido: $renglon")
        }
    }
}
