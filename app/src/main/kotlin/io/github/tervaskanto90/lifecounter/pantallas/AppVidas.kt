package io.github.tervaskanto90.lifecounter.pantallas

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.wear.compose.foundation.AmbientMode
import androidx.wear.compose.foundation.LocalAmbientModeManager
import androidx.wear.compose.foundation.hierarchicalFocusGroup
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.onehandedgesture.OneHandedGestureAction
import androidx.wear.compose.material3.onehandedgesture.oneHandedGesture
import androidx.wear.compose.material3.onehandedgesture.rememberOneHandedGestureConfiguration
import io.github.tervaskanto90.lifecounter.Ajustes
import io.github.tervaskanto90.lifecounter.ControlDePartida
import io.github.tervaskanto90.lifecounter.ControlDePartida.Companion.RIVAL
import io.github.tervaskanto90.lifecounter.ControlDePartida.Companion.YO
import io.github.tervaskanto90.lifecounter.Giroscopio
import io.github.tervaskanto90.lifecounter.Historial
import io.github.tervaskanto90.lifecounter.Novedad
import io.github.tervaskanto90.lifecounter.Oido
import io.github.tervaskanto90.lifecounter.Vibracion
import io.github.tervaskanto90.lifecounter.reglas.Configuracion
import io.github.tervaskanto90.lifecounter.reglas.Contador
import io.github.tervaskanto90.lifecounter.reglas.Orden
import kotlin.random.Random

/** Principal es la partida si hay una, y si no el inicio. */
private enum class Lugar { Principal, OtroNumero, Permiso, Ajustes, Menu, Confirmar, Suerte, Final, Dictado, Mazos, Historial }

private enum class Pantalla {
    BajoConsumo, Inicio, OtroNumero, Permiso, Partida, Menu, Confirmar, Ajustes, Suerte, Final, Dictado, Mazos, Historial,
}

private fun pantallaPara(lugar: Lugar, hayPartida: Boolean): Pantalla = when (lugar) {
    Lugar.Ajustes -> Pantalla.Ajustes
    Lugar.Menu if hayPartida -> Pantalla.Menu
    Lugar.Confirmar if hayPartida -> Pantalla.Confirmar
    Lugar.Suerte if hayPartida -> Pantalla.Suerte
    Lugar.Final if hayPartida -> Pantalla.Final
    Lugar.Dictado if hayPartida -> Pantalla.Dictado
    Lugar.Mazos if !hayPartida -> Pantalla.Mazos
    Lugar.Historial if !hayPartida -> Pantalla.Historial
    Lugar.OtroNumero if !hayPartida -> Pantalla.OtroNumero
    Lugar.Permiso if !hayPartida -> Pantalla.Permiso
    else -> if (hayPartida) Pantalla.Partida else Pantalla.Inicio
}

@Composable
fun AppVidas(
    control: ControlDePartida,
    ajustes: Ajustes,
    historial: Historial,
    oido: Oido,
    giroscopio: Giroscopio,
    vibracion: Vibracion,
    version: String,
    seActualizaSola: Boolean,
    novedad: Novedad?,
    alActualizar: () -> Unit,
    azar: Random = Random.Default,
    ahora: () -> Long = System::currentTimeMillis,
) {
    var lugar by rememberSaveable { mutableStateOf(Lugar.Principal) }
    var orden: Orden? by remember { mutableStateOf(null) }
    val hayPartida = control.partida != null
    val enBajoConsumo = LocalAmbientModeManager.current?.currentAmbientMode is AmbientMode.Ambient

    LaunchedEffect(enBajoConsumo) {
        if (enBajoConsumo) {
            control.confirmar()
            // Al levantar la muñeca tiene que estar la vida, no un menú a medio usar.
            control.elegir(contador = Contador.Vida)
            // La película sí espera: ahí la partida ya terminó.
            if (control.partida != null && lugar != Lugar.Final) lugar = Lugar.Principal
        }
    }

    // Durante la partida, "volver" (deslizar o girar la muñeca) nunca cierra la app: desde un menú
    // vuelve a la vida y desde la vida no hace nada. Para salir está la corona.
    BackHandler(enabled = hayPartida || lugar != Lugar.Principal) {
        val vaAlMenu = hayPartida && lugar in listOf(Lugar.Confirmar, Lugar.Ajustes, Lugar.Suerte, Lugar.Final)
        lugar = if (vaAlMenu) Lugar.Menu else Lugar.Principal
    }

    CompositionLocalProvider(LocalTema provides ajustes.tema) {
        MaterialTheme(colorScheme = coloresDe(ajustes.tema), typography = Letras) {
            AppScaffold(timeText = {}) {
                val actual = if (enBajoConsumo) Pantalla.BajoConsumo else pantallaPara(lugar, hayPartida)
                AnimatedContent(targetState = actual, transitionSpec = { cambioDePantalla() }) { pantalla ->
                    val empezar = { vida: Int ->
                        control.empezar(Configuracion.para(vida, ajustes.jugadores, ajustes.rivales))
                        lugar = Lugar.Principal
                    }
                    // Mientras dura el cambio hay dos pantallas: la corona es de la que entra.
                    Box(Modifier.fillMaxSize().hierarchicalFocusGroup(active = pantalla == actual)) {
                        when (pantalla) {
                            Pantalla.BajoConsumo -> PantallaBajoConsumo(control.partida)
                            Pantalla.OtroNumero -> PantallaOtroNumero(vibracion, empezar)
                            Pantalla.Permiso -> PantallaPermiso { lugar = Lugar.Principal }
                            Pantalla.Ajustes -> PantallaAjustes(ajustes, giroscopio, vibracion)
                            Pantalla.Inicio -> PantallaInicio(
                                ajustes = ajustes,
                                version = version,
                                seActualizaSola = seActualizaSola,
                                novedad = novedad,
                                alActualizar = alActualizar,
                                alVerPermiso = { lugar = Lugar.Permiso },
                                alEmpezar = empezar,
                                alPedirOtroNumero = { lugar = Lugar.OtroNumero },
                                alVerAjustes = { lugar = Lugar.Ajustes },
                                alVerMazos = { lugar = Lugar.Mazos },
                                alVerHistorial = if (historial.registros.isEmpty()) null else ({ lugar = Lugar.Historial }),
                            )
                            Pantalla.Mazos -> PantallaMazos(ajustes.tema) {
                                ajustes.elegirTema(it)
                                lugar = Lugar.Principal
                            }
                            Pantalla.Historial -> PantallaHistorial(historial.registros)
                            Pantalla.Final -> control.partida?.let { partida ->
                                PantallaFinal(
                                    partida = partida,
                                    ahora = remember { ahora() },
                                    alCerrar = { gane, revancha ->
                                        historial.anotar(partida, gane, ajustes.tema)
                                        if (revancha) control.empezar(partida.configuracion) else control.terminar()
                                        lugar = Lugar.Principal
                                    },
                                )
                            }
                            Pantalla.Dictado -> PantallaDictado(
                                orden = orden,
                                alConfirmar = {
                                    val jugador = if (it.esDelRival) RIVAL else YO
                                    vibracion.acompanar(control.aplicar(jugador, it.contador, it.cantidad))
                                    lugar = Lugar.Principal
                                },
                                alCancelar = { lugar = Lugar.Principal },
                            )
                            Pantalla.Partida -> control.partida?.let { partida ->
                                PantallaPartida(
                                    partida = partida,
                                    control = control,
                                    ajustes = ajustes,
                                    giroscopio = giroscopio,
                                    vibracion = vibracion,
                                    alVerMenu = {
                                        control.confirmar()
                                        lugar = Lugar.Menu
                                    },
                                    modifier = Modifier.sinGiroDeMuneca(),
                                )
                            }
                            Pantalla.Menu -> control.partida?.let { partida ->
                                PantallaMenu(
                                    partida = partida,
                                    ahora = remember { ahora() },
                                    alTerminar = { lugar = Lugar.Final },
                                    alDictar = if (!ajustes.dictado) null else {
                                        {
                                            oido.escuchar { dicho ->
                                                val rivalALaVista = control.partida?.configuracion?.jugadores == 2
                                                orden = dicho?.let(Orden::entender)?.takeIf { !it.esDelRival || rivalALaVista }
                                                lugar = if (dicho == null) Lugar.Principal else Lugar.Dictado
                                            }
                                        }
                                    },
                                    alPedirPartidaNueva = { lugar = Lugar.Confirmar },
                                    alVerSuerte = { lugar = Lugar.Suerte },
                                    alVerAjustes = { lugar = Lugar.Ajustes },
                                )
                            }
                            Pantalla.Suerte -> PantallaSuerte(azar, vibracion)
                            Pantalla.Confirmar -> PantallaConfirmar(
                                alConfirmar = {
                                    control.terminar()
                                    lugar = Lugar.Principal
                                },
                                alCancelar = { lugar = Lugar.Principal },
                            )
                        }
                    }
                }
            }
        }
    }
}

/** La pantalla nueva aparece creciendo. En bajo consumo no se anima nada. */
private fun AnimatedContentTransitionScope<Pantalla>.cambioDePantalla(): ContentTransform =
    if (Pantalla.BajoConsumo in listOf(initialState, targetState)) {
        EnterTransition.None togetherWith ExitTransition.None
    } else {
        (fadeIn(tween(220)) + scaleIn(tween(220), initialScale = 0.88f)) togetherWith
            (fadeOut(tween(150)) + scaleOut(tween(150), targetScale = 1.06f))
    }

/**
 * El giro de muñeca del sistema es "volver", y al barajar sale sin querer. La documentación indica
 * tomar el gesto y no hacer nada.
 */
@Composable
private fun Modifier.sinGiroDeMuneca(): Modifier = oneHandedGesture(
    gestureConfiguration = rememberOneHandedGestureConfiguration(OneHandedGestureAction.Dismiss),
    onGestureLabel = null,
    onGesture = {},
)
