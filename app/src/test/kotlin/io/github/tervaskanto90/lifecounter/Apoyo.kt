package io.github.tervaskanto90.lifecounter

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.wear.compose.foundation.AmbientMode
import androidx.wear.compose.foundation.AmbientModeManager
import io.github.tervaskanto90.lifecounter.reglas.Partida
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
}
