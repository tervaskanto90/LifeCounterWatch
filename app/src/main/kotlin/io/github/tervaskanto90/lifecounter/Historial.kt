package io.github.tervaskanto90.lifecounter

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.tervaskanto90.lifecounter.reglas.Partida
import io.github.tervaskanto90.lifecounter.reglas.Registro
import io.github.tervaskanto90.lifecounter.reglas.TextoDeHistorial
import java.io.File

/** Las partidas terminadas, de la más vieja a la más nueva. Quedan solo en el reloj. */
class Historial(archivo: File, private val ahora: () -> Long = System::currentTimeMillis) {
    private val archivo = ArchivoDeTexto(archivo)

    var registros: List<Registro> by mutableStateOf(this.archivo.leer()?.let(TextoDeHistorial::leer).orEmpty())
        private set

    fun anotar(partida: Partida, gane: Boolean, tema: Tema) {
        val nuevos = (registros + Registro(partida, gane, tema.name, ahora())).takeLast(MAXIMO)
        registros = nuevos
        archivo.guardar { TextoDeHistorial.escribir(nuevos) }
    }

    private companion object {
        const val MAXIMO = 300
    }
}
