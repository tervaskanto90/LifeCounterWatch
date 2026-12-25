package io.github.tervaskanto90.lifecounter

import android.util.AtomicFile
import io.github.tervaskanto90.lifecounter.reglas.Partida
import io.github.tervaskanto90.lifecounter.reglas.TextoDePartida
import java.io.File
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Dónde queda guardada la partida en curso. */
interface Almacen {
    fun leer(): Partida?

    /** Guarda la partida, o la borra si es null. */
    fun guardar(partida: Partida?)
}

/** Un archivo chico en el reloj. Si se corta la batería mientras escribe, queda la versión anterior. */
class AlmacenEnArchivo(archivo: File) : Almacen {
    private val archivo = AtomicFile(archivo)

    // De a una escritura por vez y en orden. No depende de la pantalla: termina aunque se cierre.
    private val escritura = CoroutineScope(Dispatchers.IO.limitedParallelism(1))

    override fun leer(): Partida? = try {
        TextoDePartida.leer(archivo.readFully().decodeToString())
    } catch (_: IOException) {
        null
    }

    override fun guardar(partida: Partida?) {
        escritura.launch { escribir(partida) }
    }

    private fun escribir(partida: Partida?) {
        if (partida == null) {
            archivo.delete()
            return
        }
        val salida = try {
            archivo.startWrite()
        } catch (_: IOException) {
            return
        }
        try {
            salida.write(TextoDePartida.escribir(partida).encodeToByteArray())
            archivo.finishWrite(salida)
        } catch (_: IOException) {
            archivo.failWrite(salida)
        }
    }
}
