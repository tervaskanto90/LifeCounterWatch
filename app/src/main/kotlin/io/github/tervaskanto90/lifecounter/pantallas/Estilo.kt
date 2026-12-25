package io.github.tervaskanto90.lifecounter.pantallas

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.LocalTextStyle
import io.github.tervaskanto90.lifecounter.ControlDePartida
import io.github.tervaskanto90.lifecounter.R
import io.github.tervaskanto90.lifecounter.reglas.Configuracion
import io.github.tervaskanto90.lifecounter.reglas.Contador
import kotlin.math.abs

private val Cian = Color(0xFF4DD0E1)
private val Naranja = Color(0xFFFFB74D)
private val Verde = Color(0xFF9CCC65)
private val DeComandantes = listOf(Naranja, Color(0xFFF48FB1), Color(0xFFB39DDB))

internal val ColorPrincipal = Cian
internal val ColorAviso = Color(0xFFFF5252)
internal val FondoBoton = Color(0xFF143A40)
internal val GrisBajoConsumo = Color(0xFFB0B0B0)

/** Un color por jugador. */
internal fun colorDe(jugador: Int): Color = if (jugador == ControlDePartida.YO) Cian else Naranja

/** Cada contador tiene su color, para saber cuál es sin leer. */
internal fun colorDe(contador: Contador): Color = when (contador) {
    Contador.Vida -> Cian
    Contador.Veneno -> Verde
    is Contador.Comandante -> DeComandantes[contador.rival % DeComandantes.size]
}

@Composable
internal fun nombreDe(contador: Contador, configuracion: Configuracion): String = when (contador) {
    Contador.Vida -> stringResource(R.string.vida)
    Contador.Veneno -> stringResource(R.string.veneno)
    is Contador.Comandante ->
        if (configuracion.rivales == 1) {
            stringResource(R.string.comandante)
        } else {
            stringResource(R.string.comandante_numero, contador.rival + 1)
        }
}

internal val Colores = ColorScheme(
    primary = ColorPrincipal,
    onPrimary = Color.Black,
    primaryContainer = FondoBoton,
    onPrimaryContainer = Color.White,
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

/** Usa el signo menos de verdad, que se lee mejor que el guion. */
internal fun conSigno(numero: Int): String = if (numero < 0) numero.comoTexto() else "+$numero"

internal fun Int.comoTexto(): String = if (this < 0) "−${abs(this)}" else toString()
