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
import io.github.tervaskanto90.lifecounter.ControlDePartida
import io.github.tervaskanto90.lifecounter.Vibracion
import io.github.tervaskanto90.lifecounter.reglas.Partida

private enum class Lugar { Principal, OtroNumero, Historial, Confirmar }

@Composable
fun AppVidas(
    control: ControlDePartida,
    vibracion: Vibracion,
    version: String,
    /** null cuando ya está activada. */
    alActivarActualizacion: (() -> Unit)?,
) {
    var lugar by rememberSaveable { mutableStateOf(Lugar.Principal) }
    val enBajoConsumo = LocalAmbientModeManager.current?.currentAmbientMode is AmbientMode.Ambient

    LaunchedEffect(enBajoConsumo) {
        if (enBajoConsumo) {
            control.confirmar()
            // Al levantar la muñeca tiene que estar la vida, no un menú a medio usar.
            if (control.partida != null) lugar = Lugar.Principal
        }
    }

    MaterialTheme(colorScheme = Colores) {
        AppScaffold(timeText = {}) {
            val partida = control.partida
            when {
                enBajoConsumo -> PantallaBajoConsumo(partida?.let { control.vida })
                partida == null -> {
                    val empezar = { vida: Int ->
                        control.empezar(vida)
                        lugar = Lugar.Principal
                    }
                    if (lugar == Lugar.OtroNumero) {
                        BackHandler { lugar = Lugar.Principal }
                        PantallaOtroNumero(vibracion, empezar)
                    } else {
                        PantallaInicio(version, alActivarActualizacion, empezar) { lugar = Lugar.OtroNumero }
                    }
                }
                else -> ConPartida(partida, control, vibracion, lugar) { lugar = it }
            }
        }
    }
}

@Composable
private fun ConPartida(
    partida: Partida,
    control: ControlDePartida,
    vibracion: Vibracion,
    lugar: Lugar,
    irA: (Lugar) -> Unit,
) {
    // Durante la partida, "volver" (deslizar o girar la muñeca) nunca cierra la app: desde un menú
    // vuelve a la vida y desde la vida no hace nada. Para salir está la corona.
    BackHandler { irA(if (lugar == Lugar.Confirmar) Lugar.Historial else Lugar.Principal) }

    when (lugar) {
        Lugar.Historial -> PantallaHistorial(partida.historial) { irA(Lugar.Confirmar) }
        Lugar.Confirmar -> PantallaConfirmar(
            alConfirmar = {
                control.terminar()
                irA(Lugar.Principal)
            },
            alCancelar = { irA(Lugar.Principal) },
        )
        else -> PantallaPartida(
            vida = control.vida,
            acumulado = control.acumulado,
            puedeDeshacer = control.puedeDeshacer,
            alCambiar = { if (control.cambiar(it)) vibracion.tic() },
            alDeshacer = control::deshacer,
            alVerHistorial = {
                control.confirmar()
                irA(Lugar.Historial)
            },
            modifier = Modifier.sinGiroDeMuneca(),
        )
    }
}

/** Al barajar se gira la muñeca sin querer. La documentación indica tomar el gesto y no hacer nada. */
@Composable
private fun Modifier.sinGiroDeMuneca(): Modifier = oneHandedGesture(
    gestureConfiguration = rememberOneHandedGestureConfiguration(OneHandedGestureAction.Dismiss),
    onGestureLabel = null,
    onGesture = {},
)
