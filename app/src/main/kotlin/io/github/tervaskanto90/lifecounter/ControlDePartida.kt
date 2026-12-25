package io.github.tervaskanto90.lifecounter

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.tervaskanto90.lifecounter.reglas.Configuracion
import io.github.tervaskanto90.lifecounter.reglas.Partida
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * La partida en curso y el cambio que se está cargando. Los puntos se acumulan mientras se gira la
 * corona o se toca, y se confirman juntos después de [espera] sin tocar nada.
 */
class ControlDePartida(
    private val almacen: Almacen,
    private val alcance: CoroutineScope,
    private val espera: Duration = 1500.milliseconds,
) {
    /** null cuando todavía no empezó ninguna. */
    var partida: Partida? by mutableStateOf(almacen.leer())
        private set

    var acumulado: Int by mutableIntStateOf(0)
        private set

    private var confirmacion: Job? = null

    /** La vida que se muestra: ya incluye lo que se está cargando. */
    val vida: Int get() = (partida?.vida(YO) ?: 0) + acumulado

    val puedeDeshacer: Boolean get() = acumulado != 0 || partida?.puedeDeshacer == true

    fun empezar(vidaInicial: Int) = reemplazar(Partida(Configuracion(vidaInicial)))

    fun terminar() = reemplazar(null)

    /** Devuelve false si no cambió nada, porque la vida ya está en el límite. */
    fun cambiar(puntos: Int): Boolean {
        val actual = partida ?: return false
        val nuevo = actual.recortar(YO, acumulado + puntos)
        val cambio = nuevo != acumulado
        acumulado = nuevo
        confirmacion?.cancel()
        confirmacion = alcance.launch {
            delay(espera)
            confirmar()
        }
        return cambio
    }

    /** Pasa lo acumulado a la partida, sin esperar. */
    fun confirmar() {
        confirmacion?.cancel()
        val puntos = acumulado
        acumulado = 0
        if (puntos != 0) partida?.let { guardar(it.cambiarVida(YO, puntos)) }
    }

    /** Si hay un cambio a medio cargar, lo descarta. Si no, anula el último confirmado. */
    fun deshacer() {
        confirmacion?.cancel()
        if (acumulado != 0) {
            acumulado = 0
        } else {
            partida?.let { guardar(it.deshacer()) }
        }
    }

    private fun reemplazar(nueva: Partida?) {
        confirmacion?.cancel()
        acumulado = 0
        guardar(nueva)
    }

    private fun guardar(nueva: Partida?) {
        partida = nueva
        almacen.guardar(nueva)
    }

    private companion object {
        /** En esta etapa hay un solo jugador. */
        const val YO = 0
    }
}
