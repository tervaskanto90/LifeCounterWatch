package io.github.tervaskanto90.lifecounter.pantallas

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.Text
import io.github.tervaskanto90.lifecounter.R
import io.github.tervaskanto90.lifecounter.Vibracion
import io.github.tervaskanto90.lifecounter.reglas.Suerte
import kotlin.random.Random

/** Cada tiro es un objeto nuevo, sin comparar por valor: así se nota aunque salga lo mismo. */
private class Tiro(val suerte: Suerte, val salio: Int)

/** Un dado de 6, una moneda y un dado de 20. Un toque tira; no cambia nada de la partida. */
@Composable
internal fun PantallaSuerte(azar: Random, vibracion: Vibracion) {
    var tiro by remember { mutableStateOf<Tiro?>(null) }
    val salto = remember { Animatable(1f) }
    LaunchedEffect(tiro) {
        if (tiro == null) return@LaunchedEffect
        salto.snapTo(0f)
        salto.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 350f))
    }
    PantallaRedonda(Modifier.background(Color.Black)) { lado ->
        Text(
            text = tiro?.let { nombreDe(it.suerte) } ?: stringResource(R.string.dado_y_moneda),
            modifier = Modifier.align(Alignment.TopCenter).padding(top = lado * 0.1f),
            color = ColorPrincipal,
            fontSize = (lado * 0.09f).comoLetra(),
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
        tiro?.let { actual ->
            val esMoneda = actual.suerte == Suerte.Moneda
            Text(
                text = when {
                    !esMoneda -> actual.salio.toString()
                    actual.salio == 1 -> stringResource(R.string.cara)
                    else -> stringResource(R.string.ceca)
                },
                modifier = Modifier.align(Alignment.Center).offset(y = lado * -0.13f).graphicsLayer {
                    val escala = 0.5f + 0.5f * salto.value
                    scaleX = escala
                    scaleY = escala
                    rotationZ = -90f * (1f - salto.value)
                    alpha = salto.value.coerceIn(0f, 1f)
                },
                color = Color.White,
                fontSize = (lado * if (esMoneda) 0.3f else 0.38f).comoLetra(),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                style = cifras(),
            )
        }
        // En arco, para que los de los costados queden lejos del borde.
        for ((suerte, x, y) in listOf(
            Triple(Suerte.Dado6, -0.28f, 0.2f),
            Triple(Suerte.Moneda, 0f, 0.31f),
            Triple(Suerte.Dado20, 0.28f, 0.2f),
        )) {
            BotonDeSuerte(suerte, lado, Modifier.align(Alignment.Center).offset(lado * x, lado * y)) {
                vibracion.tic()
                tiro = Tiro(suerte, suerte.tirar(azar))
            }
        }
    }
}

@Composable
private fun BotonDeSuerte(suerte: Suerte, lado: Dp, modifier: Modifier, alTocar: () -> Unit) {
    val nombre = nombreDe(suerte)
    val forma = when (suerte) {
        Suerte.Dado6 -> RoundedCornerShape(12.dp)
        Suerte.Moneda -> CircleShape
        Suerte.Dado20 -> Hexagono
    }
    Box(
        modifier = modifier
            .size(lado * 0.25f)
            .semantics { contentDescription = nombre }
            .boton(forma, alTocar)
            .background(FondoBoton),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (suerte == Suerte.Moneda) nombre else suerte.caras.toString(),
            modifier = Modifier.clearAndSetSemantics {},
            color = Color.White,
            fontSize = (lado * if (suerte == Suerte.Moneda) 0.075f else 0.13f).comoLetra(),
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

@Composable
private fun nombreDe(suerte: Suerte): String =
    if (suerte == Suerte.Moneda) stringResource(R.string.moneda) else stringResource(R.string.dado_de, suerte.caras)

private val Hexagono = GenericShape { tamano, _ ->
    moveTo(tamano.width / 2, 0f)
    lineTo(tamano.width, tamano.height * 0.25f)
    lineTo(tamano.width, tamano.height * 0.75f)
    lineTo(tamano.width / 2, tamano.height)
    lineTo(0f, tamano.height * 0.75f)
    lineTo(0f, tamano.height * 0.25f)
    close()
}
