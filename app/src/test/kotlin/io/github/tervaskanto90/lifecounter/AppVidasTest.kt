package io.github.tervaskanto90.lifecounter

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performRotaryScrollInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.lifecycle.Lifecycle
import androidx.wear.compose.foundation.AmbientMode
import androidx.wear.compose.foundation.LocalAmbientModeManager
import io.github.tervaskanto90.lifecounter.pantallas.AppVidas
import io.github.tervaskanto90.lifecounter.reglas.Configuracion
import io.github.tervaskanto90.lifecounter.reglas.Contador
import io.github.tervaskanto90.lifecounter.reglas.Partida
import java.io.File
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w204dp-h204dp-small-notlong-round-watch-xhdpi-keyshidden-nonav")
class AppVidasTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val almacen = AlmacenEnMemoria()
    private val ambiente = AmbienteDePrueba()
    private val vibracion = VibracionDePrueba()
    private val giroscopio = GiroscopioDePrueba()
    private val ajustes by lazy { Ajustes(compose.activity) }
    private var seActualizaSola = true
    private var novedad: Novedad? by mutableStateOf(null)
    private var actualizaciones = 0
    private val azar = AzarFijo(0)
    private val oido = OidoDePrueba()
    private var ahora = 1_000_000_000L
    private val carpeta = TemporaryFolder().apply { create() }
    private val historial by lazy { Historial(File(carpeta.root, "historial.txt")) { ahora } }
    private lateinit var control: ControlDePartida

    @After
    fun limpiar() = carpeta.delete()

    private fun abrir(partida: Partida? = null) {
        almacen.guardada = partida
        compose.setContent {
            val alcance = rememberCoroutineScope()
            control = remember { ControlDePartida(almacen, alcance, azar = azar, ahora = { ahora }) }
            CompositionLocalProvider(LocalAmbientModeManager provides ambiente) {
                AppVidas(control, ajustes, historial, oido, giroscopio, vibracion, version = "0.1.0", seActualizaSola = seActualizaSola, novedad = novedad, alActualizar = { actualizaciones++ }, azar = azar, ahora = { ahora })
            }
        }
    }

    private fun tocar(descripcion: String) = compose.onNodeWithContentDescription(descripcion).performClick()

    @OptIn(ExperimentalTestApi::class)
    private fun girar(pixeles: Float) = compose.onRoot().performRotaryScrollInput { rotateToScrollVertically(pixeles) }

    private fun volver() {
        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        compose.waitForIdle()
    }

    private fun seVe(texto: String) = compose.onNodeWithText(texto).assertIsDisplayed()

    @Test
    fun `empieza Commander con 40`() {
        abrir()
        compose.onNodeWithText("Commander").performClick()
        seVe("40")
        assertEquals(40, almacen.guardada?.vida(0))
    }

    @Test
    fun `empieza con un numero elegido con la corona y el toque`() {
        abrir()
        compose.onNodeWithText("Otro número").performClick()
        girar(48f * 5)
        tocar("Restar uno")
        seVe("34")
        compose.onNodeWithText("Empezar").performClick()
        assertEquals(34, almacen.guardada?.vida(0))
    }

    @Test
    fun `tocar y girar cambian la vida, con un tic por vez, y se confirma solo`() {
        abrir(Partida(Configuracion(40)))
        compose.mainClock.autoAdvance = false
        tocar("Restar uno")
        compose.mainClock.advanceTimeByFrame()
        girar(-48f * 6)
        compose.mainClock.advanceTimeByFrame()
        seVe("33")
        seVe("−7")
        assertEquals(2, vibracion.tics)

        compose.mainClock.advanceTimeBy(2000)
        compose.onNodeWithText("−7").assertDoesNotExist()
        seVe("33")
        assertEquals(33, almacen.guardada?.vida(0))
    }

    @Test
    fun `la corona sigue andando despues de volver del historial`() {
        abrir(Partida(Configuracion(40)))
        tocar("Menú de la partida")
        seVe("Todavía no hay cambios")
        volver()
        girar(48f)
        assertEquals(41, control.partida?.vida(0))
    }

    @Test
    fun `una version nueva se instala con un toque y no estorba para jugar`() {
        abrir()
        compose.runOnUiThread { novedad = Novedad("0.2.0") }
        compose.onNodeWithText("Actualizar a 0.2.0").performClick()
        assertEquals(1, actualizaciones)
        compose.runOnUiThread { novedad = Novedad("0.2.0", Novedad.Estado.Instalando) }
        compose.onNodeWithText("Actualizando…").assertHasNoClickAction()
        compose.runOnUiThread { novedad = Novedad("0.2.0", Novedad.Estado.Fallo) }
        compose.onNodeWithText("Falló, reintentar").performClick()
        assertEquals(2, actualizaciones)
        compose.onNodeWithText("Commander").performClick()
        assertEquals(40, control.partida?.vida(0))
    }

    @Test
    fun `sin permiso explica como activar la actualizacion y se puede volver`() {
        seActualizaSola = false
        abrir()
        compose.onNodeWithText("Actualizar sola").performClick()
        seVe("El permiso se da desde el teléfono, con los pasos de la guía")
        volver()
        assertFalse(compose.activity.isFinishing)
        seVe("Commander")
    }

    @Test
    fun `deshacer sin nada para deshacer no toca la vida`() {
        abrir(Partida(Configuracion(40)))
        tocar("Deshacer")
        assertEquals(40, control.partida?.vida(0))
        assertEquals(0, vibracion.tics)
    }

    @Test
    fun `volver nunca cierra la app durante la partida`() {
        abrir(Partida(Configuracion(40)))
        volver()
        assertFalse(compose.activity.isFinishing)
        seVe("40")
    }

    @Test
    fun `volver desde el inicio sin partida si cierra la app`() {
        abrir()
        volver()
        assertTrue(compose.activity.isFinishing)
    }

    @Test
    fun `partida nueva pide confirmacion`() {
        abrir(Partida(Configuracion(40)).cambiar(0, Contador.Vida, -7))
        tocar("Menú de la partida")
        compose.onNodeWithText("Partida nueva").performClick()
        seVe("Se borra la partida actual")
        assertEquals(33, almacen.guardada?.vida(0))
        volver()
        volver()
        assertEquals(33, almacen.guardada?.vida(0))

        tocar("Menú de la partida")
        compose.onNodeWithText("Partida nueva").performClick()
        compose.onNodeWithContentDescription("Confirm").performClick()
        assertNull(almacen.guardada)
        seVe("Commander")
    }

    @Test
    fun `al bajar la muneca confirma y muestra solo la vida, tambien desde un menu`() {
        abrir(Partida(Configuracion(40)))
        compose.mainClock.autoAdvance = false
        tocar("Restar uno")
        compose.mainClock.advanceTimeByFrame()
        ambiente.currentAmbientMode = AmbientMode.Ambient(true, false)
        compose.mainClock.advanceTimeBy(100)
        seVe("39")
        compose.onNodeWithContentDescription("Deshacer").assertDoesNotExist()
        assertEquals(39, almacen.guardada?.vida(0))

        compose.mainClock.autoAdvance = true
        ambiente.currentAmbientMode = AmbientMode.Interactive
        tocar("Menú de la partida")
        ambiente.currentAmbientMode = AmbientMode.Ambient(true, false)
        seVe("39")
        ambiente.currentAmbientMode = AmbientMode.Interactive
        compose.onNodeWithContentDescription("Deshacer").assertIsDisplayed()
    }

    @Test
    fun `con dos jugadores, tocar el otro lado solo lo elige`() {
        abrir()
        compose.onNodeWithText("2 jugadores").performClick()
        compose.onNodeWithText("Clásica").performClick()
        assertEquals(2, almacen.guardada?.configuracion?.jugadores)

        tocar("Elegir el lado del rival")
        assertEquals(listOf(20, 20), listOf(0, 1).map { control.partida!!.vida(it) })
        girar(-48f * 3)
        tocar("Restar uno")
        tocar("Elegir mi lado")
        tocar("Sumar uno")
        assertEquals(listOf(21, 16), listOf(0, 1).map { control.partida!!.vida(it) })
    }

    @Test
    fun `de a dos dice quien empieza hasta el primer cambio`() {
        azar.valor = 1
        abrir()
        compose.onNodeWithText("2 jugadores").performClick()
        compose.onNodeWithText("Commander").performClick()
        seVe("Empieza el rival")
        assertEquals(listOf(40, 40), listOf(0, 1).map { control.partida!!.vida(it) })
        tocar("Restar uno")
        compose.waitForIdle()
        compose.onNodeWithText("Empieza el rival").assertDoesNotExist()
        assertEquals(39, control.partida?.vida(0))
    }

    @Test
    fun `el dado y la moneda se tiran con un toque y no cambian la partida`() {
        val partida = Partida(Configuracion.para(40, jugadores = 1)).cambiar(0, Contador.Vida, -4)
        abrir(partida)
        tocar("Menú de la partida")
        compose.onNodeWithText("Dados").performClick()
        azar.valor = 16
        tocar("Dado de 20")
        seVe("17")
        tocar("Dado de 6")
        seVe("5")
        tocar("Moneda")
        seVe("Cara")
        azar.valor = 1
        tocar("Moneda")
        seVe("Ceca")
        assertEquals(4, vibracion.tics)
        assertEquals(partida, control.partida)

        volver()
        seVe("Partida nueva")
        volver()
        seVe("36")
    }

    @Test
    fun `recuerda cuantos juegan`() {
        abrir()
        compose.onNodeWithText("2 jugadores").performClick()
        assertEquals(2, Ajustes(compose.activity).jugadores)
    }

    @Test
    fun `al llegar a cero vibra distinto`() {
        abrir(Partida(Configuracion(1)))
        tocar("Restar uno")
        assertEquals(0 to 1, vibracion.tics to vibracion.avisos)
    }

    private fun deslizar(gesto: TouchInjectionScope.() -> Unit) = compose.onRoot().performTouchInput(gesto)

    @Test
    fun `deslizar cambia de contador y el dano de comandante baja la vida`() {
        abrir(Partida(Configuracion.para(40, jugadores = 1)))
        deslizar { swipeUp() }
        seVe("Comandante 1")
        assertEquals(40, control.partida?.vida(0))
        girar(48f * 5)
        assertEquals(5, control.partida?.valor(0, Contador.Comandante(0)))
        seVe("Vida 35")

        deslizar { swipeDown() }
        seVe("35")
        deslizar { swipeDown() }
        seVe("Veneno")
        tocar("Sumar uno")
        assertEquals(1, control.partida?.valor(0, Contador.Veneno))
        assertEquals(35, control.partida?.vida(0))
    }

    @Test
    fun `con dos jugadores el veneno va al lado elegido`() {
        abrir(Partida(Configuracion.para(20, jugadores = 2)))
        tocar("Elegir el lado del rival")
        deslizar { swipeDown() }
        girar(48f * 10)
        assertEquals(listOf(0, 10), listOf(0, 1).map { control.partida!!.valor(it, Contador.Veneno) })
        assertEquals(1, vibracion.avisos)
        deslizar { swipeUp() }
        seVe("Veneno 10")
    }

    @Test
    fun `al bajar la muneca vuelve a la vida`() {
        abrir(Partida(Configuracion.para(40, jugadores = 1)))
        deslizar { swipeUp() }
        ambiente.currentAmbientMode = AmbientMode.Ambient(true, false)
        seVe("40")
        ambiente.currentAmbientMode = AmbientMode.Interactive
        compose.waitForIdle()
        assertEquals(Contador.Vida, control.contador)
        girar(-48f)
        assertEquals(39, control.partida?.vida(0))
    }

    private fun girarLaMuneca() {
        compose.runOnUiThread { giroscopio.girar() }
        compose.waitForIdle()
    }

    @Test
    fun `el giro de muneca viene apagado y no usa el sensor`() {
        abrir(Partida(Configuracion.para(40, jugadores = 1)))
        assertFalse(giroscopio.midiendo)
    }

    @Test
    fun `girar la muneca pasa de contador en ronda y nunca cambia los numeros`() {
        ajustes.usarGestos(true)
        abrir(Partida(Configuracion.para(40, jugadores = 2)))
        control.cambiar(-3)
        val vistos = List(4) {
            girarLaMuneca()
            control.contador
        }
        assertEquals(listOf(Contador.Comandante(0), Contador.Impuesto, Contador.Veneno, Contador.Vida), vistos)
        assertEquals(Partida(Configuracion.para(40, jugadores = 2)).cambiar(0, Contador.Vida, -3), control.partida)
    }

    @Test
    fun `con la muneca baja o fuera de la partida se apaga el sensor`() {
        ajustes.usarGestos(true)
        abrir(Partida(Configuracion(40)))
        compose.waitForIdle()
        assertTrue(giroscopio.midiendo)
        ambiente.currentAmbientMode = AmbientMode.Ambient(true, false)
        compose.waitForIdle()
        assertFalse(giroscopio.midiendo)
        ambiente.currentAmbientMode = AmbientMode.Interactive
        compose.waitForIdle()
        assertTrue(giroscopio.midiendo)
        compose.activityRule.scenario.moveToState(Lifecycle.State.STARTED)
        assertFalse(giroscopio.midiendo)
    }

    @Test
    fun `los ajustes prenden el gesto, cambian la sensibilidad y dejan probarlo`() {
        abrir(Partida(Configuracion(40)))
        tocar("Menú de la partida")
        compose.onNodeWithText("Ajustes").performClick()
        compose.onNodeWithText("Girar la muñeca").performClick()
        compose.onNodeWithText("Sensibilidad").performClick()
        assertEquals(true to Sensibilidad.Alta, Ajustes(compose.activity).let { it.gestos to it.sensibilidad })

        compose.mainClock.autoAdvance = false
        compose.runOnUiThread { giroscopio.girar() }
        compose.mainClock.advanceTimeBy(200)
        compose.onNodeWithText("Giro detectado").assertExists()
        compose.mainClock.autoAdvance = true

        volver()
        seVe("Partida nueva")
    }

    private fun tocarTexto(texto: String) = compose.onNodeWithText(texto).performClick()

    @Test
    fun `manteniendo apretado va de a cinco y se repite`() {
        abrir(Partida(Configuracion(40)))
        compose.mainClock.autoAdvance = false
        val restar = compose.onNodeWithContentDescription("Restar uno")
        restar.performTouchInput { down(center) }
        compose.mainClock.advanceTimeBy(700)
        assertEquals(35, control.partida?.vida(0))
        compose.mainClock.advanceTimeBy(600)
        assertEquals(30, control.partida?.vida(0))
        restar.performTouchInput { up() }
        compose.mainClock.advanceTimeBy(3000)
        assertEquals(30, almacen.guardada?.vida(0))
    }

    /** Un dedo en el medio de la pantalla, corrido [dx] y [dy] píxeles. */
    private fun apoyarEnElMedio(ms: Long, dx: Float = 0f, dy: Float = 0f) {
        deslizar {
            down(center + Offset(dx, dy))
            advanceEventTime(ms)
            up()
        }
        compose.waitForIdle()
    }

    @Test
    fun `con un dedo quieto en el medio vibra la vida y no cambia nada`() {
        val partida = Partida(Configuracion(42))
        abrir(partida)
        for (dx in listOf(-20f, 20f)) apoyarEnElMedio(900, dx)
        assertEquals(listOf(42, 42), vibracion.contados)
        assertEquals(partida, control.partida)
        assertEquals(0, vibracion.tics)

        apoyarEnElMedio(50, dx = -20f)
        assertEquals(41, control.partida?.vida(0))
        assertEquals(2, vibracion.contados.size)
    }

    @Test
    fun `con dos jugadores vibra mi vida desde cualquier mitad y no cambia el lado elegido`() {
        val partida = Partida(Configuracion.para(40, jugadores = 2)).cambiar(0, Contador.Vida, -7)
        abrir(partida)
        val elegido = control.jugador
        for (dy in listOf(-20f, 20f)) apoyarEnElMedio(900, dy = dy)
        assertEquals(listOf(33, 33), vibracion.contados)
        assertEquals(partida, control.partida)
        assertEquals(elegido, control.jugador)
    }

    @Test
    fun `en ajustes se prueba como vibra la vida`() {
        abrir(Partida(Configuracion(40)))
        tocar("Menú de la partida")
        tocarTexto("Ajustes")
        compose.onNodeWithText("Sentir la vida").performScrollTo().performClick()
        assertEquals(listOf(23), vibracion.contados)
    }

    @Test
    fun `terminar muestra la pelicula, anota el resultado y da revancha`() {
        abrir(Partida(Configuracion(33), empezo = ahora - 35 * 60_000).cambiar(0, Contador.Vida, -7))
        tocar("Menú de la partida")
        tocarTexto("Terminar")
        seVe("Golpe −7")
        seVe("35 min")
        tocarTexto("Gané")
        assertEquals(26, almacen.guardada?.vida(0))
        tocarTexto("Revancha")
        seVe("33")
        assertEquals(Partida(Configuracion(33), empezo = ahora), almacen.guardada)
        assertEquals(listOf(true), historial.registros.map { it.gane })

        tocar("Restar uno")
        tocar("Menú de la partida")
        tocarTexto("Terminar")
        tocarTexto("Perdí")
        tocarTexto("Listo")
        seVe("Commander")
        assertNull(almacen.guardada)
        assertEquals(listOf(true, false), Historial(File(carpeta.root, "historial.txt")).registros.map { it.gane })
    }

    @Test
    fun `volver desde la pelicula no termina la partida, y bajar la muneca no la cierra`() {
        abrir(Partida(Configuracion(40)).cambiar(0, Contador.Vida, -7))
        tocar("Menú de la partida")
        tocarTexto("Terminar")
        ambiente.currentAmbientMode = AmbientMode.Ambient(true, false)
        seVe("33")
        ambiente.currentAmbientMode = AmbientMode.Interactive
        seVe("Golpe −7")
        volver()
        volver()
        seVe("33")
        assertEquals(emptyList<Boolean>(), historial.registros.map { it.gane })
    }

    @Test
    fun `el historial aparece en el inicio cuando hay partidas`() {
        abrir()
        compose.onNodeWithText("Historial").assertDoesNotExist()
        compose.runOnUiThread { historial.anotar(Partida(Configuracion(40)), gane = true, tema = Tema.Rosa) }
        deslizar { swipeUp() }
        tocarTexto("Historial")
        seVe("Ganaste 1 de 1")
        seVe("Ganaste la última")
        volver()
        assertFalse(compose.activity.isFinishing)
    }

    @Test
    fun `el color del mazo se elige en el inicio y queda recordado`() {
        abrir()
        deslizar { swipeUp() }
        tocarTexto("Mazo cian")
        tocarTexto("Mazo violeta")
        assertEquals(Tema.Violeta, Ajustes(compose.activity).tema)
        deslizar { swipeUp() }
        compose.onNodeWithText("Mazo violeta").assertExists()
    }

    private fun dictar(frase: String?) {
        oido.dice = frase
        tocar("Menú de la partida")
        tocarTexto("Dictar")
    }

    @Test
    fun `lo dictado se muestra y solo cambia al confirmarlo`() {
        ajustes.usarDictado(true)
        abrir(Partida(Configuracion(40)))
        dictar("menos siete")
        seVe("Vida −7")
        assertEquals(40, control.partida?.vida(0))
        volver()
        assertEquals(40, control.partida?.vida(0))

        dictar("menos siete")
        compose.onNodeWithContentDescription("Confirm").performClick()
        seVe("33")
        assertEquals(33, almacen.guardada?.vida(0))

        dictar("qué calor")
        seVe("No entendí")
        volver()
        dictar("el rival menos cinco")
        seVe("No entendí")
        volver()
        dictar(null)
        seVe("33")
    }

    @Test
    fun `el dictado viene apagado`() {
        abrir(Partida(Configuracion(40)))
        tocar("Menú de la partida")
        compose.onNodeWithText("Dictar").assertDoesNotExist()
    }

    @Test
    fun `el impuesto dice cuanto cuesta de mas y no baja la vida`() {
        abrir(Partida(Configuracion.para(40, jugadores = 1)))
        deslizar { swipeDown() }
        deslizar { swipeDown() }
        seVe("Impuesto")
        tocar("Sumar uno")
        tocar("Sumar uno")
        seVe("Cuesta +4")
        assertEquals(40, control.partida?.vida(0))
    }

    @Test
    fun `se elige cuantos rivales hay, queda recordado y la partida empieza asi`() {
        abrir()
        deslizar { swipeUp() }
        val siguientes = listOf("3 rivales", "4 rivales", "5 rivales", "1 rival", "2 rivales", "3 rivales", "4 rivales")
        siguientes.forEach { tocarTexto(it) }
        assertEquals(5, Ajustes(compose.activity).rivales)
        deslizar { swipeDown() }
        tocarTexto("Commander")
        assertEquals(5, almacen.guardada?.configuracion?.rivales)
        repeat(5) { deslizar { swipeUp() } }
        seVe("Comandante 5")
        tocar("Sumar uno")
        assertEquals(1, control.partida?.valor(0, Contador.Comandante(4)))
    }

    @Test
    fun `de a dos no se elige cuantos rivales hay`() {
        ajustes.elegirJugadores(2)
        abrir()
        deslizar { swipeUp() }
        seVe("Mazo cian")
        compose.onNodeWithText("3 rivales").assertDoesNotExist()
    }

    @Test
    fun `cada comandante tiene su color y ninguno es el propio`() {
        for (tema in Tema.entries) {
            assertEquals(Configuracion.RIVALES_A_ELEGIR.last, tema.comandantes.toSet().size)
            assertFalse(tema.mio in tema.comandantes)
        }
    }
}
