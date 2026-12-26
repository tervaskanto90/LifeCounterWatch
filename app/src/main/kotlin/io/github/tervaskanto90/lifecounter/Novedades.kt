package io.github.tervaskanto90.lifecounter

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.io.IOException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext

/** Una versión más nueva que la instalada. */
data class Novedad(val version: String, val estado: Estado = Estado.Disponible) {
    enum class Estado { Disponible, Instalando, Fallo }
}

/** Lo que muestra el inicio sobre versiones nuevas, para no depender de cuándo el reloj las busca solo. */
class Novedades(
    private val actualizador: Actualizador,
    private val internet: CoroutineDispatcher = Dispatchers.IO,
) {
    var actual: Novedad? by mutableStateOf(null)
        private set
    private val turno = Mutex()

    suspend fun buscar() = deAUna {
        try {
            actual = withContext(internet) { actualizador.buscar() }?.let { Novedad(it.nombre) }
        } catch (e: IOException) {
            Log.w("TerCounter", "No se pudo buscar la versión nueva", e)
        }
    }

    /** Instalar cierra la app, así que [sePuede] se vuelve a preguntar justo antes. */
    suspend fun instalar(sePuede: () -> Boolean) = deAUna {
        val novedad = actual ?: return@deAUna
        actual = novedad.copy(estado = Novedad.Estado.Instalando)
        try {
            val mandada = withContext(internet) { actualizador.actualizar(sePuede) }
            if (!mandada) actual = novedad.copy(estado = Novedad.Estado.Disponible)
        } catch (e: IOException) {
            Log.w("TerCounter", "No se pudo bajar la versión nueva", e)
            actual = novedad.copy(estado = Novedad.Estado.Fallo)
        }
    }

    private suspend fun deAUna(hacer: suspend () -> Unit) {
        if (!turno.tryLock()) return
        try {
            hacer()
        } finally {
            turno.unlock()
        }
    }
}
