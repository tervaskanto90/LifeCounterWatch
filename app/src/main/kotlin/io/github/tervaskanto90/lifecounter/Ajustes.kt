package io.github.tervaskanto90.lifecounter

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import io.github.tervaskanto90.lifecounter.reglas.Configuracion

/** Lo que se elige una vez y queda para las próximas partidas. */
class Ajustes(contexto: Context) {
    private val guardado = contexto.getSharedPreferences("ajustes", Context.MODE_PRIVATE)

    var jugadores: Int by mutableStateOf(guardado.getInt(JUGADORES, 1).coerceIn(1, 2))
        private set

    /** Contra cuántos juega quien lleva solo su vida: uno por comandante rival. */
    var rivales: Int by mutableStateOf(
        guardado.getInt(RIVALES, Configuracion.RIVALES_DE_SIEMPRE).coerceIn(Configuracion.RIVALES_A_ELEGIR),
    )
        private set

    /** Pasar de contador girando la muñeca. Es experimental, así que arranca apagado. */
    var gestos: Boolean by mutableStateOf(guardado.getBoolean(GESTOS, false))
        private set

    var sensibilidad: Sensibilidad by mutableStateOf(
        guardado.getString(SENSIBILIDAD, null).let { nombre -> Sensibilidad.entries.find { it.name == nombre } }
            ?: Sensibilidad.Media,
    )
        private set

    /** Los colores de la app. Cada mazo puede tener el suyo. */
    var tema: Tema by mutableStateOf(
        guardado.getString(TEMA, null).let { nombre -> Tema.entries.find { it.name == nombre } } ?: Tema.Cian,
    )
        private set

    /** Arranca apagado: el reloj puede mandar el audio a internet para entenderlo. */
    var dictado: Boolean by mutableStateOf(guardado.getBoolean(DICTADO, false))
        private set

    fun elegirTema(nuevo: Tema) {
        tema = nuevo
        guardado.edit { putString(TEMA, nuevo.name) }
    }

    fun usarDictado(si: Boolean) {
        dictado = si
        guardado.edit { putBoolean(DICTADO, si) }
    }

    fun elegirJugadores(cantidad: Int) {
        jugadores = cantidad
        guardado.edit { putInt(JUGADORES, cantidad) }
    }

    /** Uno más o, después del máximo, vuelve al mínimo. */
    fun siguienteCantidadDeRivales() {
        val posibles = Configuracion.RIVALES_A_ELEGIR
        rivales = if (rivales < posibles.last) rivales + 1 else posibles.first
        guardado.edit { putInt(RIVALES, rivales) }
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
        const val RIVALES = "rivales"
        const val GESTOS = "gestos"
        const val TEMA = "tema"
        const val DICTADO = "dictado"
        const val SENSIBILIDAD = "sensibilidad"
    }
}
