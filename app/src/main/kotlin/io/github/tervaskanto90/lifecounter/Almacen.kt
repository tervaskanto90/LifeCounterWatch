package io.github.tervaskanto90.lifecounter

import android.util.AtomicFile
import io.github.tervaskanto90.lifecounter.reglas.Partida
import io.github.tervaskanto90.lifecounter.reglas.TextoDePartida
import java.io.File
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

/** Dónde queda guardada la partida en curso. */
interface Almacen {
    fun leer(): Partida?

    /** Guarda la partida, o la borra si es null. */
    fun guardar(partida: Partida?)
}

/** Un archivo chico en el reloj. Si se corta la batería mientras escribe, queda la versión anterior. */
class ArchivoDeTexto(archivo: File) {
    private val archivo = AtomicFile(archivo)

    /** Espera a que termine lo que se esté guardando: leer en el medio perdería el último cambio. */
    fun leer(): String? = runBlocking(turno) {
        try {
            archivo.readFully().decodeToString()
        } catch (_: IOException) {
            null
        }
    }

    /** Guarda lo que arme [texto], o borra el archivo si es null. */
    fun guardar(texto: () -> String?) {
        CoroutineScope(turno).launch { escribir(texto()) }
    }

    private fun escribir(texto: String?) {
        if (texto == null) {
            archivo.delete()
            return
        }
        val salida = try {
            archivo.startWrite()
        } catch (_: IOException) {
            return
        }
        try {
            salida.write(texto.encodeToByteArray())
            archivo.finishWrite(salida)
        } catch (_: IOException) {
            archivo.failWrite(salida)
        }
    }

    private companion object {
        /** De a uno por vez y en orden, para toda la app. Termina aunque se cierre la pantalla. */
        val turno = Dispatchers.IO.limitedParallelism(1)
    }
}

class AlmacenEnArchivo(archivo: File) : Almacen {
    private val archivo = ArchivoDeTexto(archivo)

    override fun leer(): Partida? = archivo.leer()?.let(TextoDePartida::leer)

    override fun guardar(partida: Partida?) = archivo.guardar { partida?.let(TextoDePartida::escribir) }
}
