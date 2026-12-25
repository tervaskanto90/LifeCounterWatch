package io.github.tervaskanto90.lifecounter

import android.content.Context
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.VibratorManager

/** El tic que acompaña cada punto. */
fun interface Vibracion {
    fun tic()
}

class VibracionDelReloj(contexto: Context) : Vibracion {
    private val motor = contexto.getSystemService(VibratorManager::class.java).defaultVibrator
    private val efecto = VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
    private val uso = VibrationAttributes.createForUsage(VibrationAttributes.USAGE_TOUCH)

    override fun tic() = motor.vibrate(efecto, uso)
}
