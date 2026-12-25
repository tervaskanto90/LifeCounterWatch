package io.github.tervaskanto90.lifecounter.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.tervaskanto90.lifecounter.ControlDePartida
import io.github.tervaskanto90.lifecounter.ControlDePartida.Companion.RIVAL
import io.github.tervaskanto90.lifecounter.ControlDePartida.Companion.YO
import io.github.tervaskanto90.lifecounter.R
import io.github.tervaskanto90.lifecounter.Vibracion
import io.github.tervaskanto90.lifecounter.corona
import io.github.tervaskanto90.lifecounter.reglas.Partida

/** La corona y los toques cambian lo que esté elegido. */
@Composable
internal fun PantallaPartida(
    partida: Partida,
    control: ControlDePartida,
    vibracion: Vibracion,
    alVerMenu: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cambiar = { puntos: Int -> vibracion.acompanar(control.cambiar(puntos)) }
    PantallaRedonda(modifier.background(Color.Black).corona(cambiar)) { lado ->
        if (partida.configuracion.jugadores == 1) {
            UnJugador(partida, control, lado, cambiar)
            Row(Modifier.align(Alignment.BottomCenter).padding(bottom = lado * 0.06f)) {
                BotonDeshacer(partida.puedeDeshacer, control::deshacer)
                BotonMenu(alVerMenu)
            }
        } else {
            DosJugadores(partida, control, lado, cambiar)
            Row(
                modifier = Modifier.align(Alignment.Center).fillMaxWidth().padding(horizontal = lado * 0.02f),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BotonDeshacer(partida.puedeDeshacer, control::deshacer)
                if (control.acumulado != 0) {
                    Acumulado(control.acumulado, lado * 0.13f, colorDe(control.jugador))
                } else {
                    Box(Modifier.size(width = lado * 0.4f, height = 1.dp).background(Color.DarkGray))
                }
                BotonMenu(alVerMenu)
            }
        }
    }
}

@Composable
private fun UnJugador(partida: Partida, control: ControlDePartida, lado: Dp, alCambiar: (Int) -> Unit) {
    Box(Modifier.fillMaxSize()) {
        ZonasMasMenos(alCambiar)
        Signos(lado, colorDe(YO))
        Numero(partida.vida(YO), lado * 0.46f, Modifier.align(Alignment.Center), colorDelNumero(partida, YO, Color.White))
        if (control.acumulado != 0) {
            Acumulado(
                puntos = control.acumulado,
                lado = lado * 0.15f,
                color = colorDe(YO),
                modifier = Modifier.align(Alignment.TopCenter).padding(top = lado * 0.09f),
            )
        }
    }
}

/** El rival arriba y yo abajo. */
@Composable
private fun DosJugadores(partida: Partida, control: ControlDePartida, lado: Dp, alCambiar: (Int) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        for (jugador in listOf(RIVAL, YO)) {
            Mitad(
                jugador = jugador,
                partida = partida,
                elegida = control.jugador == jugador,
                lado = lado,
                alElegir = { control.elegir(jugador = jugador) },
                alCambiar = alCambiar,
            )
        }
    }
}

/** Tocar la mitad que no está elegida solo la elige: no cambia ningún número. */
@Composable
private fun Mitad(
    jugador: Int,
    partida: Partida,
    elegida: Boolean,
    lado: Dp,
    alElegir: () -> Unit,
    alCambiar: (Int) -> Unit,
) {
    val descripcion = stringResource(if (jugador == YO) R.string.elegir_mi_lado else R.string.elegir_rival)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(lado / 2)
            .then(
                if (elegida) {
                    Modifier
                } else {
                    Modifier
                        .semantics { contentDescription = descripcion }
                        .clickable(role = Role.Button, onClick = alElegir)
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (elegida) ZonasMasMenos(alCambiar)
        // Un poco hacia afuera, para dejar lugar a la línea del medio.
        Box(
            modifier = Modifier.fillMaxSize().offset(y = lado * if (jugador == YO) -0.02f else 0.02f),
            contentAlignment = Alignment.Center,
        ) {
            if (elegida) Signos(lado, colorDe(jugador), margen = lado * 0.14f)
            Numero(
                numero = partida.vida(jugador),
                alto = lado * 0.3f,
                modifier = Modifier.alpha(if (elegida) 1f else 0.55f),
                color = colorDelNumero(partida, jugador, colorDe(jugador)),
            )
        }
    }
}

private fun colorDelNumero(partida: Partida, jugador: Int, normal: Color): Color =
    if (partida.avisos(jugador).isEmpty()) normal else ColorAviso
