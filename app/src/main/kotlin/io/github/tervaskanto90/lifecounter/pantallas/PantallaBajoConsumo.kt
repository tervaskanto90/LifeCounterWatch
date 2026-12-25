package io.github.tervaskanto90.lifecounter.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.AmbientMode
import androidx.wear.compose.foundation.AmbientTickEffect
import androidx.wear.compose.foundation.LocalAmbientModeManager
import io.github.tervaskanto90.lifecounter.ControlDePartida.Companion.RIVAL
import io.github.tervaskanto90.lifecounter.ControlDePartida.Companion.YO
import io.github.tervaskanto90.lifecounter.reglas.Partida

/** Con la muñeca baja: fondo negro y solo las vidas, en gris y con letra fina. */
@Composable
internal fun PantallaBajoConsumo(partida: Partida?) {
    val ambiente = LocalAmbientModeManager.current
    var minuto by remember { mutableIntStateOf(0) }
    ambiente?.AmbientTickEffect { minuto++ }

    // El número se corre apenas cada minuto, para no marcar la pantalla.
    val seCorre = (ambiente?.currentAmbientMode as? AmbientMode.Ambient)?.isBurnInProtectionRequired == true
    val (x, y) = if (seCorre) CORRIMIENTOS[minuto % CORRIMIENTOS.size] else CORRIMIENTOS[0]

    PantallaRedonda(Modifier.background(Color.Black)) { lado ->
        val lugares = when (partida?.configuracion?.jugadores) {
            null -> emptyList()
            1 -> listOf(Triple(YO, lado * 0.66f, 0.dp))
            else -> listOf(Triple(RIVAL, lado * 0.42f, lado * -0.23f), Triple(YO, lado * 0.42f, lado * 0.23f))
        }
        for ((jugador, alto, altura) in lugares) {
            Numero(
                numero = partida!!.vida(jugador),
                alto = alto,
                modifier = Modifier.align(Alignment.Center).offset(x.dp, altura + y.dp),
                color = GrisBajoConsumo,
                grosor = FontWeight.Light,
            )
        }
    }
}

private val CORRIMIENTOS = listOf(0 to 0, 4 to 0, 4 to 4, 0 to 4, -4 to 4, -4 to 0, -4 to -4, 0 to -4)
