package io.github.tervaskanto90.lifecounter

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit

/** Lo que se elige una vez y queda para las próximas partidas. */
class Ajustes(contexto: Context) {
    private val guardado = contexto.getSharedPreferences("ajustes", Context.MODE_PRIVATE)

    var jugadores: Int by mutableStateOf(guardado.getInt(JUGADORES, 1).coerceIn(1, 2))
        private set

    /** Pasar de contador girando la muñeca. Es experimental, así que arranca apagado. */
    var gestos: Boolean by mutableStateOf(guardado.getBoolean(GESTOS, false))
        private set

    var sensibilidad: Sensibilidad by mutableStateOf(
        guardado.getString(SENSIBILIDAD, null).let { nombre -> Sensibilidad.entries.find { it.name == nombre } }
            ?: Sensibilidad.Media,
    )
        private set

    fun elegirJugadores(cantidad: Int) {
        jugadores = cantidad
        guardado.edit { putInt(JUGADORES, cantidad) }
    }

    fun usarGestos(si: Boolean) {
        gestos = si
        guardado.edit { putBoolean(GESTOS, si) }
    }

    fun elegirSensibilidad(nueva: Sensibilidad) {
        sensibilidad = nueva
        guardado.edit { putString(SENSIBILIDAD, nueva.name) }
    }

    private companion object {
        const val JUGADORES = "jugadores"
        const val GESTOS = "gestos"
        const val SENSIBILIDAD = "sensibilidad"
    }
}
