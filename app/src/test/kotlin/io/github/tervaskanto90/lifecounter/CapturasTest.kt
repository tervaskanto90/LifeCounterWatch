package io.github.tervaskanto90.lifecounter

import android.graphics.BitmapFactory
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.wear.compose.foundation.AmbientMode
import androidx.wear.compose.foundation.LocalAmbientModeManager
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureScreenRoboImage
import io.github.tervaskanto90.lifecounter.pantallas.AppVidas
import io.github.tervaskanto90.lifecounter.reglas.Configuracion
import io.github.tervaskanto90.lifecounter.reglas.Contador
import io.github.tervaskanto90.lifecounter.reglas.Contador.Comandante
import io.github.tervaskanto90.lifecounter.reglas.Contador.Veneno
import io.github.tervaskanto90.lifecounter.reglas.Contador.Vida
import io.github.tervaskanto90.lifecounter.reglas.Partida
import org.junit.Assert.assertTrue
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
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val azar = AzarFijo(0)
    private lateinit var control: ControlDePartida

    @Test
    fun inicio(): Unit = capturar("1-inicio")

    @Test
    fun inicioSinPermiso(): Unit = capturar("1-inicio-sin-permiso", seActualizaSola = false)

    @Test
    fun inicioConVersionNueva(): Unit = capturar("1-inicio-version-nueva", novedad = Novedad("0.10.12"))

    @Test
    fun inicioActualizando(): Unit =
        capturar("1-inicio-actualizando", novedad = Novedad("0.10.12", Novedad.Estado.Instalando))

    @Test
    fun inicioSinConexion(): Unit = capturar("1-inicio-fallo", novedad = Novedad("0.10.12", Novedad.Estado.Fallo))

    @Test
    fun versionNuevaConLetraGruesa(): Unit =
        capturar("letra-gruesa-version-nueva", novedad = Novedad("0.10.12"), letraGruesa = true)

    @Test
    fun permiso(): Unit = capturar("1-permiso", seActualizaSola = false) {
        compose.onNodeWithText("Actualizar sola").performClick()
    }

    @Test
    fun inicioConLetraGruesa(): Unit = capturar("letra-gruesa-inicio", letraGruesa = true)

    @Test
    fun partidaConLetraGruesa(): Unit = capturar("letra-gruesa-partida", Partida(Configuracion(228)), letraGruesa = true) {
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread { control.cambiar(-100) }
        compose.mainClock.advanceTimeBy(500)
    }

    @Test
    fun otroNumeroConLetraGruesa(): Unit = capturar("letra-gruesa-otro-numero", letraGruesa = true) {
        compose.onNodeWithText("Otro número").performClick()
    }

    @Test
    fun otroNumero(): Unit = capturar("2-otro-numero") { compose.onNodeWithText("Otro número").performClick() }

    @Test
    fun partida(): Unit = capturar("3-partida", Partida(Configuracion.para(40, jugadores = 1)))

    @Test
    fun restando(): Unit = capturar("4-restando", Partida(Configuracion.para(40, jugadores = 1)).cambiar(0, Vida, 2)) {
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread { control.cambiar(-7) }
        compose.mainClock.advanceTimeBy(500)
    }

    @Test
    fun tresCifras(): Unit = capturar("5-tres-cifras", Partida(Configuracion.para(40, jugadores = 1)).cambiar(0, Vida, 60)) {
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread { control.cambiar(128) }
        compose.mainClock.advanceTimeBy(500)
    }

    @Test
    fun negativa(): Unit = capturar("6-negativa", Partida(Configuracion.para(40, jugadores = 1)).cambiar(0, Vida, -52))

    private val deADos = Partida(Configuracion.para(40, jugadores = 2)).cambiar(0, Vida, -12).cambiar(1, Vida, 64)

    /** A mitad de la animación de un toque. */
    @Test
    fun destello(): Unit = capturar("4-destello", mesa) {
        compose.mainClock.autoAdvance = false
        compose.onNodeWithContentDescription("Sumar uno").performClick()
        compose.mainClock.advanceTimeBy(100)
    }

    @Test
    fun dosJugadores(): Unit = capturar("3-dos-jugadores", deADos)

    private fun sortear(aQuien: Int): () -> Unit = {
        azar.valor = aQuien
        compose.runOnUiThread { control.empezar(Configuracion.para(40, jugadores = 2)) }
    }

    @Test
    fun empezasVos(): Unit = capturar("3-empezas-vos", deADos, antes = sortear(0))

    @Test
    fun empiezaElRival(): Unit = capturar("3-empieza-el-rival", deADos, antes = sortear(1))

    @Test
    fun empiezaElRivalConLetraGruesa(): Unit =
        capturar("letra-gruesa-empieza-el-rival", deADos, letraGruesa = true, antes = sortear(1))

    private fun tirar(que: String?, sale: Int = 0): () -> Unit = {
        azar.valor = sale - 1
        compose.onNodeWithContentDescription("Menú de la partida").performClick()
        compose.onNodeWithText("Dados").performClick()
        if (que != null) compose.onNodeWithContentDescription(que).performClick()
    }

    @Test
    fun dadoYMoneda(): Unit = capturar("8-suerte", mesa, antes = tirar(null))

    @Test
    fun dado(): Unit = capturar("8-suerte-dado", mesa, antes = tirar("Dado de 20", 20))

    @Test
    fun monedaConLetraGruesa(): Unit =
        capturar("letra-gruesa-moneda", mesa, letraGruesa = true, antes = tirar("Moneda", 2))

    @Test
    fun dosJugadoresElRival(): Unit = capturar("4-dos-jugadores-rival", deADos) {
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread {
            control.elegir(jugador = 1)
            control.cambiar(-15)
        }
        compose.mainClock.advanceTimeBy(500)
    }

    @Test
    fun dosJugadoresBajoConsumo(): Unit =
        capturar("9-bajo-consumo-dos-jugadores", deADos, AmbientMode.Ambient(true, false))

    @Test
    fun sinVida(): Unit = capturar("6-sin-vida", deADos.cambiar(0, Vida, -28))

    private val mesa = Partida(Configuracion.para(40, jugadores = 1)).cambiar(0, Comandante(0), 14).cambiar(0, Veneno, 3)

    private fun enElContador(contador: Contador, puntos: Int = 0): () -> Unit = {
        compose.mainClock.autoAdvance = false
        compose.onRoot().performTouchInput { if (contador == Veneno) swipeDown() else swipeUp() }
        compose.mainClock.advanceTimeBy(1000)
        if (puntos != 0) compose.runOnUiThread { control.cambiar(puntos) }
        compose.mainClock.advanceTimeBy(700)
    }

    @Test
    fun comandante(): Unit = capturar("5-comandante", mesa, antes = enElContador(Comandante(0)))

    @Test
    fun comandanteFatal(): Unit = capturar("5-comandante-fatal", mesa, antes = enElContador(Comandante(0), 7))

    @Test
    fun veneno(): Unit = capturar("5-veneno", mesa, antes = enElContador(Veneno))

    @Test
    fun avisoEnLaVida(): Unit = capturar("6-aviso-veneno", mesa.cambiar(0, Veneno, 7))

    @Test
    fun dosComandantes(): Unit =
        capturar("5-dos-comandantes", deADos.cambiar(1, Comandante(0), 21), antes = enElContador(Comandante(0)))

    @Test
    fun dosAviso(): Unit = capturar("6-dos-aviso", deADos.cambiar(1, Comandante(0), 21))

    @Test
    fun historial(): Unit = capturar(
        "7-historial",
        mesa,
    ) { compose.onNodeWithContentDescription("Menú de la partida").performClick() }

    @Test
    fun historialConLetraGruesa(): Unit = capturar("letra-gruesa-historial", mesa, letraGruesa = true) {
        compose.onNodeWithContentDescription("Menú de la partida").performClick()
    }

    @Test
    fun confirmar(): Unit = capturar("8-confirmar", Partida(Configuracion.para(40, jugadores = 1))) {
        compose.onNodeWithContentDescription("Menú de la partida").performClick()
        compose.onNodeWithText("Partida nueva").performClick()
    }

    @Test
    fun bajoConsumo() {
        capturar("9-bajo-consumo", Partida(Configuracion(188)), AmbientMode.Ambient(true, false))
        val imagen = BitmapFactory.decodeFile(archivo("9-bajo-consumo"))
        val prendidos = (0 until imagen.width).sumOf { x ->
            (0 until imagen.height).count { y ->
                val punto = imagen.getPixel(x, y)
                // Las esquinas, fuera del círculo, son transparentes o blancas: no cuentan.
                val dx = x - imagen.width / 2f
                val dy = y - imagen.height / 2f
                dx * dx + dy * dy < imagen.width * imagen.width / 4f * 0.95f && Color.red(punto) > 0
            }
        }
        val porcentaje = 100.0 * prendidos / (imagen.width * imagen.height)
        assertTrue("Prendido: $porcentaje %", porcentaje < 15)
    }

    @Test
    fun ajustes(): Unit = capturar("8-ajustes", mesa) {
        compose.onNodeWithContentDescription("Menú de la partida").performClick()
        compose.onNodeWithText("Ajustes").performClick()
        compose.onNodeWithText("Girar la muñeca").performClick()
    }

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capturar(
        pantalla: String,
        partida: Partida? = null,
        modo: AmbientMode = AmbientMode.Interactive,
        seActualizaSola: Boolean = true,
        novedad: Novedad? = null,
        letraGruesa: Boolean = false,
        antes: () -> Unit = {},
    ) {
        RuntimeEnvironment.setQualifiers(reloj.calificador)
        // El ajuste "Texto en negrita" del reloj.
        if (letraGruesa) compose.activity.resources.configuration.fontWeightAdjustment = 300
        compose.setContent {
            val alcance = rememberCoroutineScope()
            control = remember { ControlDePartida(AlmacenEnMemoria(partida), alcance, azar = azar) }
            CompositionLocalProvider(LocalAmbientModeManager provides remember { AmbienteDePrueba(modo) }) {
                AppVidas(control, Ajustes(compose.activity), GiroscopioDePrueba(), VibracionDePrueba(), version = Actualizador(compose.activity).versionInstalada, seActualizaSola = seActualizaSola, novedad = novedad, alActualizar = {}, azar = azar)
            }
        }
        compose.waitForIdle()
        antes()
        if (compose.mainClock.autoAdvance) compose.waitForIdle()
        captureScreenRoboImage(
            filePath = archivo(pantalla),
            roborazziOptions = RoborazziOptions(
                recordOptions = RoborazziOptions.RecordOptions(applyDeviceCrop = true),
            ),
        )
    }

    private fun archivo(pantalla: String) = "build/capturas/$pantalla-${reloj.id}.png"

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
