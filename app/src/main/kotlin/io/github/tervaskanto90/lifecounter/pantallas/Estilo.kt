package io.github.tervaskanto90.lifecounter.pantallas

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.LocalTextStyle
import androidx.wear.compose.material3.Text
import kotlin.math.abs

/** Un color por jugador. */
internal val ColorJugador1 = Color(0xFF4DD0E1)
internal val FondoBoton = Color(0xFF143A40)
internal val GrisBajoConsumo = Color(0xFFB0B0B0)

internal val Colores = ColorScheme(
    primary = ColorJugador1,
    onPrimary = Color.Black,
    surfaceContainer = Color(0xFF2A2A2A),
    onSurface = Color.White,
    onSurfaceVariant = Color.White,
)

/** Todo se mide en proporción al ancho del reloj, así se ve igual en los dos tamaños. */
@Composable
internal fun PantallaRedonda(modifier: Modifier = Modifier, contenido: @Composable BoxWithConstraintsScope.(lado: Dp) -> Unit) {
    BoxWithConstraints(modifier.fillMaxSize()) { contenido(minOf(maxWidth, maxHeight)) }
}

/** Tamaño de letra que no depende del ajuste de letra grande: estos números ya son enormes. */
@Composable
internal fun Dp.comoLetra(): TextUnit = with(LocalDensity.current) { toSp() }

/** Las cifras ocupan todas lo mismo, para que el número no baile al cambiar. */
@Composable
internal fun cifras(): TextStyle = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")

/** El número principal: más chico si tiene tres cifras, para que no llegue al borde. */
@Composable
internal fun NumeroGrande(
    numero: Int,
    lado: Dp,
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    grosor: FontWeight = FontWeight.Bold,
) {
    val texto = numeroConSigno(numero, mostrarMas = false)
    Text(
        text = texto,
        modifier = modifier,
        color = color,
        fontSize = (lado * if (texto.length <= 2) 0.46f else 0.34f).comoLetra(),
        fontWeight = grosor,
        maxLines = 1,
        style = cifras(),
    )
}

/** Usa el signo menos de verdad, que se lee mejor que el guion. */
internal fun numeroConSigno(numero: Int, mostrarMas: Boolean = true): String = when {
    numero < 0 -> "−${abs(numero)}"
    mostrarMas -> "+$numero"
    else -> numero.toString()
}
