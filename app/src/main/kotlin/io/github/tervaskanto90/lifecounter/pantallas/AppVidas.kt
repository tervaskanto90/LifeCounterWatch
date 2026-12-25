package io.github.tervaskanto90.lifecounter.pantallas

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.wear.compose.foundation.AmbientMode
import androidx.wear.compose.foundation.LocalAmbientModeManager
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.onehandedgesture.OneHandedGestureAction
import androidx.wear.compose.material3.onehandedgesture.oneHandedGesture
import androidx.wear.compose.material3.onehandedgesture.rememberOneHandedGestureConfiguration
import io.github.tervaskanto90.lifecounter.Ajustes
import io.github.tervaskanto90.lifecounter.ControlDePartida
import io.github.tervaskanto90.lifecounter.Giroscopio
import io.github.tervaskanto90.lifecounter.Vibracion
import io.github.tervaskanto90.lifecounter.reglas.Configuracion
import io.github.tervaskanto90.lifecounter.reglas.Contador
import io.github.tervaskanto90.lifecounter.reglas.Partida

private enum class Lugar { Principal, OtroNumero, Permiso, Ajustes, Menu, Confirmar }

@Composable
fun AppVidas(
    control: ControlDePartida,
    ajustes: Ajustes,
    giroscopio: Giroscopio,
    vibracion: Vibracion,
    version: String,
    seActualizaSola: Boolean,
) {
    var lugar by rememberSaveable { mutableStateOf(Lugar.Principal) }
    val enBajoConsumo = LocalAmbientModeManager.current?.currentAmbientMode is AmbientMode.Ambient

    LaunchedEffect(enBajoConsumo) {
        if (enBajoConsumo) {
            control.confirmar()
            // Al levantar la muñeca tiene que estar la vida, no un menú a medio usar.
            control.elegir(contador = Contador.Vida)
            if (control.partida != null) lugar = Lugar.Principal
        }
    }

    MaterialTheme(colorScheme = Colores) {
        AppScaffold(timeText = {}) {
            val partida = control.partida
            when {
                enBajoConsumo -> PantallaBajoConsumo(partida)
                partida == null -> {
                    val empezar = { vida: Int ->
                        control.empezar(Configuracion.para(vida, ajustes.jugadores))
                        lugar = Lugar.Principal
                    }
                    val volver = { lugar = Lugar.Principal }
                    BackHandler(enabled = lugar != Lugar.Principal, onBack = volver)
                    when (lugar) {
                        Lugar.OtroNumero -> PantallaOtroNumero(vibracion, empezar)
                        Lugar.Permiso -> PantallaPermiso(volver)
                        Lugar.Ajustes -> PantallaAjustes(ajustes, giroscopio, vibracion)
                        else -> PantallaInicio(
                            ajustes = ajustes,
                            version = version,
                            seActualizaSola = seActualizaSola,
                            alVerPermiso = { lugar = Lugar.Permiso },
                            alEmpezar = empezar,
                            alPedirOtroNumero = { lugar = Lugar.OtroNumero },
                            alVerAjustes = { lugar = Lugar.Ajustes },
                        )
                    }
                }
                else -> ConPartida(partida, control, ajustes, giroscopio, vibracion, lugar) { lugar = it }
            }
        }
    }
}

@Composable
private fun ConPartida(
    partida: Partida,
    control: ControlDePartida,
    ajustes: Ajustes,
    giroscopio: Giroscopio,
    vibracion: Vibracion,
    lugar: Lugar,
    irA: (Lugar) -> Unit,
) {
    // Durante la partida, "volver" (deslizar o girar la muñeca) nunca cierra la app: desde un menú
    // vuelve a la vida y desde la vida no hace nada. Para salir está la corona.
    BackHandler { irA(if (lugar == Lugar.Confirmar || lugar == Lugar.Ajustes) Lugar.Menu else Lugar.Principal) }

    when (lugar) {
        Lugar.Menu -> PantallaMenu(
            partida = partida,
            alPedirPartidaNueva = { irA(Lugar.Confirmar) },
            alVerAjustes = { irA(Lugar.Ajustes) },
        )
        Lugar.Ajustes -> PantallaAjustes(ajustes, giroscopio, vibracion)
        Lugar.Confirmar -> PantallaConfirmar(
            alConfirmar = {
                control.terminar()
                irA(Lugar.Principal)
            },
            alCancelar = { irA(Lugar.Principal) },
        )
        else -> PantallaPartida(
            partida = partida,
            control = control,
            ajustes = ajustes,
            giroscopio = giroscopio,
            vibracion = vibracion,
            alVerMenu = {
                control.confirmar()
                irA(Lugar.Menu)
            },
            modifier = Modifier.sinGiroDeMuneca(),
        )
    }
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
