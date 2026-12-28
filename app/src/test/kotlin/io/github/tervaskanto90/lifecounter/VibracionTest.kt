package io.github.tervaskanto90.lifecounter

import android.app.Application
import android.os.VibrationAttributes
import android.os.VibratorManager
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class VibracionTest {
    private val app: Application = RuntimeEnvironment.getApplication()
    private val motor = shadowOf(app.getSystemService(VibratorManager::class.java).defaultVibrator)

    /** El reloj apaga las de uso "tocar" si está apagado el ajuste de vibrar al tocar. */
    @Test
    fun `sentir la vida no depende del ajuste de vibrar al tocar`() {
        VibracionDelReloj(app).contar(12)
        assertArrayEquals(longArrayOf(0, 320, 550, 100, 200, 100), motor.pattern)
        assertEquals(VibrationAttributes.USAGE_ACCESSIBILITY, (motor.vibrationAttributesFromLastVibration as VibrationAttributes).usage)
    }
}
