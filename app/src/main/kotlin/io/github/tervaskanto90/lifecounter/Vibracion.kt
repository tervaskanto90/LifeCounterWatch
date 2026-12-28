package io.github.tervaskanto90.lifecounter

import android.content.Context
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.VibratorManager
import io.github.tervaskanto90.lifecounter.reglas.golpecitos

interface Vibracion {
    /** Acompaña cada punto. */
    fun tic()

    /** Un contador llegó al número con el que se pierde. */
    fun aviso()

    /** Cuenta un número, para sentirlo sin mirar. */
    fun contar(numero: Int)

    fun acompanar(efecto: Efecto) = when (efecto) {
        Efecto.Ninguno -> Unit
        Efecto.Punto -> tic()
        Efecto.Aviso -> aviso()
    }
}

class VibracionDelReloj(contexto: Context) : Vibracion {
    private val motor = contexto.getSystemService(VibratorManager::class.java).defaultVibrator
    private val uso = VibrationAttributes.createForUsage(VibrationAttributes.USAGE_TOUCH)

    // Se pide a propósito para no mirar: no la apaga el ajuste de vibrar al tocar.
    private val usoParaSentir = VibrationAttributes.createForUsage(VibrationAttributes.USAGE_ACCESSIBILITY)
    private val efectoTic = VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
    private val efectoAviso = VibrationEffect.createWaveform(longArrayOf(0, 150, 100, 300), -1)

    override fun tic() = motor.vibrate(efectoTic, uso)

    override fun aviso() = motor.vibrate(efectoAviso, uso)

    override fun contar(numero: Int) =
        motor.vibrate(VibrationEffect.createWaveform(golpecitos(numero), -1), usoParaSentir)
}
