package io.github.tervaskanto90.lifecounter

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit

/** Lo que se elige una vez y queda para la próxima partida. */
class Ajustes(contexto: Context) {
    private val guardado = contexto.getSharedPreferences("ajustes", Context.MODE_PRIVATE)

    private var jugadoresActual by mutableIntStateOf(guardado.getInt(JUGADORES, 1).coerceIn(1, 2))

    var jugadores: Int
        get() = jugadoresActual
        set(valor) {
            jugadoresActual = valor
            guardado.edit { putInt(JUGADORES, valor) }
        }

    private companion object {
        const val JUGADORES = "jugadores"
    }
}
