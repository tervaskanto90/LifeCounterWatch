package io.github.tervaskanto90.lifecounter

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.wear.compose.foundation.AmbientMode
import androidx.wear.compose.foundation.AmbientModeManager
import io.github.tervaskanto90.lifecounter.reglas.Partida
import kotlin.random.Random
import kotlinx.coroutines.awaitCancellation

class AlmacenEnMemoria(var guardada: Partida? = null) : Almacen {
    override fun leer() = guardada
    override fun guardar(partida: Partida?) {
        guardada = partida
    }
}

class AmbienteDePrueba(inicial: AmbientMode = AmbientMode.Interactive) : AmbientModeManager {
    override var currentAmbientMode: AmbientMode by mutableStateOf(inicial)
    override suspend fun withAmbientTick(block: () -> Unit) = awaitCancellation()
}

class VibracionDePrueba : Vibracion {
    var tics = 0
    var avisos = 0
    override fun tic() {
        tics++
    }
    override fun aviso() {
        avisos++
    }
    val contados = mutableListOf<Int>()
    override fun contar(numero: Int) {
        contados += numero
    }
}

class GiroscopioDePrueba : Giroscopio {
    private var alMedir: ((Float, Long) -> Unit)? = null
    private var ahora = 0L
    val midiendo get() = alMedir != null

    override fun medir(alMedir: (velocidad: Float, ahoraMs: Long) -> Unit): AutoCloseable {
        this.alMedir = alMedir
        return AutoCloseable { this.alMedir = null }
    }

    /** Un giro de ida y vuelta con el brazo quieto antes y después. */
    fun girar() {
        val velocidades = List(60) { 0f } + List(10) { 9f } + List(10) { -9f } + List(20) { 0f }
        velocidades.forEach {
            ahora += 20
            alMedir?.invoke(it, ahora)
        }
    }
}

/** Contesta enseguida [dice]. */
class OidoDePrueba(var dice: String? = null) : Oido {
    override fun escuchar(alTerminar: (String?) -> Unit) = alTerminar(dice)
}

/** Siempre sale lo mismo: [valor], contando desde cero y dando la vuelta si no hay tantas caras. */
class AzarFijo(var valor: Int) : Random() {
    override fun nextBits(bitCount: Int) = if (bitCount == 32) valor shl 1 else valor and ((1 shl bitCount) - 1)
}
