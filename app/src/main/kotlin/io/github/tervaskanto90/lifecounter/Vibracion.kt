package io.github.tervaskanto90.lifecounter

import android.content.Context
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.VibratorManager

interface Vibracion {
    /** Acompaña cada punto. */
    fun tic()

    /** Un contador llegó al número con el que se pierde. */
    fun aviso()

    fun acompanar(efecto: Efecto) = when (efecto) {
        Efecto.Ninguno -> Unit
        Efecto.Punto -> tic()
        Efecto.Aviso -> aviso()
    }
}

class VibracionDelReloj(contexto: Context) : Vibracion {
    private val motor = contexto.getSystemService(VibratorManager::class.java).defaultVibrator
    private val uso = VibrationAttributes.createForUsage(VibrationAttributes.USAGE_TOUCH)
    private val efectoTic = VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
    private val efectoAviso = VibrationEffect.createWaveform(longArrayOf(0, 150, 100, 300), -1)

    override fun tic() = motor.vibrate(efectoTic, uso)

    override fun aviso() = motor.vibrate(efectoAviso, uso)
}
