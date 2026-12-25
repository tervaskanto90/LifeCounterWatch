package io.github.tervaskanto90.lifecounter

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlin.math.abs
import kotlin.math.sign

/** Qué tan rápido hay que girar, en radianes por segundo. */
enum class Sensibilidad(val umbral: Float) { Baja(7f), Media(5f), Alta(3.5f) }

/**
 * Reconoce un giro de muñeca de ida y vuelta, con el brazo quieto antes y después. Barajar o robar
 * mueve la muñeca, pero sin esas dos pausas o sin la vuelta rápida.
 */
class DetectorDeGiro(private val umbral: Float) {
    private enum class Paso { EsperaQuietud, Listo, Ida, Vuelta }

    private var paso = Paso.EsperaQuietud
    private var sentido = 0f
    private var inicio = 0L
    private var quietoDesde: Long? = null
    private var ultimoGiro: Long? = null

    /** [velocidad] es la del giro del antebrazo. Devuelve true cuando se completa el gesto. */
    fun medir(velocidad: Float, ahoraMs: Long): Boolean {
        quietoDesde = if (abs(velocidad) < VELOCIDAD_QUIETO) quietoDesde ?: ahoraMs else null
        val quietud = quietoDesde?.let { ahoraMs - it } ?: 0
        val duracion = ahoraMs - inicio
        when (paso) {
            Paso.EsperaQuietud -> {
                val enPausa = ultimoGiro?.let { ahoraMs - it < PAUSA_MS } ?: false
                if (quietud >= QUIETUD_ANTES_MS && !enPausa) paso = Paso.Listo
            }
            Paso.Listo -> {
                // El tiempo cuenta desde que se deja de estar quieto: un giro lento no sirve.
                if (quietoDesde != null) inicio = ahoraMs
                if (abs(velocidad) >= umbral) {
                    sentido = sign(velocidad)
                    paso = Paso.Ida
                } else if (duracion > GIRO_MS) {
                    paso = Paso.EsperaQuietud
                }
            }
            Paso.Ida -> when {
                velocidad * sentido <= -umbral -> paso = Paso.Vuelta
                duracion > GIRO_MS -> paso = Paso.EsperaQuietud
            }
            Paso.Vuelta -> when {
                quietud >= QUIETUD_DESPUES_MS -> {
                    paso = Paso.EsperaQuietud
                    ultimoGiro = ahoraMs
                    return true
                }
                duracion > GIRO_MS + FRENADO_MS + QUIETUD_DESPUES_MS -> paso = Paso.EsperaQuietud
            }
        }
        return false
    }

    private companion object {
        const val VELOCIDAD_QUIETO = 1f
        const val QUIETUD_ANTES_MS = 300L
        const val QUIETUD_DESPUES_MS = 250L
        const val GIRO_MS = 600L
        const val FRENADO_MS = 250L
        const val PAUSA_MS = 1000L
    }
}

/** De dónde salen las mediciones del giro del antebrazo. */
fun interface Giroscopio {
    /** Empieza a medir. Hay que cerrar lo que devuelve para que deje de gastar batería. */
    fun medir(alMedir: (velocidad: Float, ahoraMs: Long) -> Unit): AutoCloseable
}

class GiroscopioDelReloj(contexto: Context) : Giroscopio {
    private val sensores = contexto.getSystemService(SensorManager::class.java)

    override fun medir(alMedir: (velocidad: Float, ahoraMs: Long) -> Unit): AutoCloseable {
        val oyente = object : SensorEventListener {
            // El eje X cruza la pantalla de lado a lado, a lo largo del antebrazo.
            override fun onSensorChanged(evento: SensorEvent) = alMedir(evento.values[0], evento.timestamp / 1_000_000)
            override fun onAccuracyChanged(sensor: Sensor, precision: Int) = Unit
        }
        sensores.getDefaultSensor(Sensor.TYPE_GYROSCOPE)?.let {
            sensores.registerListener(oyente, it, SensorManager.SENSOR_DELAY_GAME)
        }
        return AutoCloseable { sensores.unregisterListener(oyente) }
    }
}

/** Solo usa el sensor con el gesto prendido y mientras esta pantalla está a la vista. */
@Composable
fun AlGirarLaMuneca(ajustes: Ajustes, giroscopio: Giroscopio, alGirar: () -> Unit) {
    val alGirarActual by rememberUpdatedState(alGirar)
    if (!ajustes.gestos) return
    LifecycleResumeEffect(giroscopio, ajustes.sensibilidad) {
        val detector = DetectorDeGiro(ajustes.sensibilidad.umbral)
        val medicion = giroscopio.medir { velocidad, ahora ->
            if (detector.medir(velocidad, ahora)) alGirarActual()
        }
        onPauseOrDispose { medicion.close() }
    }
}
