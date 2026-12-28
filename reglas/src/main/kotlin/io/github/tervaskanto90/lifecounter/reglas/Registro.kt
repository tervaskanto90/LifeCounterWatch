package io.github.tervaskanto90.lifecounter.reglas

/** Una partida terminada. [mazo] es el tema con el que se jugó y [termino], la hora en milisegundos. */
data class Registro(val partida: Partida, val gane: Boolean, val mazo: String, val termino: Long) {
    val minutos: Int? get() = partida.minutos(termino)
}

/** Ganadas y perdidas, en total o de un mazo. */
data class Balance(val ganadas: Int, val perdidas: Int) {
    val jugadas: Int get() = ganadas + perdidas
}

/** Los registros van del más viejo al más nuevo. */
fun List<Registro>.balance(): Balance = count { it.gane }.let { Balance(it, size - it) }

/** Cuántas seguidas van con el último resultado. */
fun List<Registro>.racha(): Int = if (isEmpty()) 0 else takeLastWhile { it.gane == last().gane }.size

/** Primero el que mejor anda y, a igual proporción, el más jugado. */
fun List<Registro>.porMazo(): List<Pair<String, Balance>> = groupBy { it.mazo }
    .map { (mazo, suyas) -> mazo to suyas.balance() }
    .sortedWith(compareByDescending<Pair<String, Balance>> { (_, b) -> b.ganadas.toDouble() / b.jugadas }.thenByDescending { it.second.jugadas })

/** Un renglón por partida terminada, con los renglones de [TextoDePartida] separados por punto y coma. */
object TextoDeHistorial {
    fun escribir(registros: List<Registro>): String = buildString {
        for (registro in registros) {
            val resultado = if (registro.gane) "gane" else "perdi"
            val partida = TextoDePartida.escribir(registro.partida).trim().replace('\n', ';')
            appendLine("${registro.termino}|$resultado|${registro.mazo}|$partida")
        }
    }

    /** Un renglón roto se saltea: no arrastra a los demás. */
    fun leer(texto: String): List<Registro> = texto.lines().mapNotNull(::leerRenglon)

    private fun leerRenglon(renglon: String): Registro? {
        val partes = renglon.split('|')
        if (partes.size != 4 || partes[1] !in listOf("gane", "perdi")) return null
        val termino = partes[0].toLongOrNull() ?: return null
        val partida = TextoDePartida.leer(partes[3].replace(';', '\n')) ?: return null
        return Registro(partida, partes[1] == "gane", partes[2], termino)
    }
}
