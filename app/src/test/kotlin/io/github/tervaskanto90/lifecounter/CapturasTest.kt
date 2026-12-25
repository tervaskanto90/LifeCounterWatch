package io.github.tervaskanto90.lifecounter

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureScreenRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Capturas en pantalla redonda, sin emulador, en los dos tamaños del Pixel Watch 3. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class CapturasTest(private val reloj: Reloj) {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun numero() {
        RuntimeEnvironment.setQualifiers(reloj.calificador)
        compose.setContent {
            PantallaNumero(numero = BuildConfig.VERSION_CODE, version = BuildConfig.VERSION_NAME)
        }
        compose.onNodeWithText(BuildConfig.VERSION_CODE.toString()).assertIsDisplayed()
        capturar("numero")
    }

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capturar(pantalla: String) {
        captureScreenRoboImage(
            filePath = "build/capturas/$pantalla-${reloj.id}.png",
            roborazziOptions = RoborazziOptions(
                recordOptions = RoborazziOptions.RecordOptions(applyDeviceCrop = true),
            ),
        )
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun relojes() = Reloj.entries.toList()
    }
}

/** Los dos tamaños tienen 320 ppi, o sea densidad 2. */
enum class Reloj(val id: String, pixeles: Int) {
    PixelWatch3De41("41mm", 408),
    PixelWatch3De45("45mm", 456),
    ;

    private val dp = pixeles / 2
    val calificador = "w${dp}dp-h${dp}dp-small-notlong-round-watch-xhdpi-keyshidden-nonav"
}
