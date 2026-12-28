package io.github.tervaskanto90.lifecounter.pantallas

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.LocalTextStyle
import androidx.wear.compose.material3.Typography
import io.github.tervaskanto90.lifecounter.ControlDePartida
import io.github.tervaskanto90.lifecounter.R
import io.github.tervaskanto90.lifecounter.Tema
import io.github.tervaskanto90.lifecounter.reglas.Configuracion
import io.github.tervaskanto90.lifecounter.reglas.Contador
import kotlin.math.abs

/** Los colores elegidos. Los pone [AppVidas] para todas las pantallas. */
internal val LocalTema = staticCompositionLocalOf { Tema.Cian }

private val Verde = Color(0xFF9CCC65)
private val Gris = Color(0xFFCFD8DC)

internal val ColorPrincipal: Color @Composable get() = LocalTema.current.mio
internal val FondoBoton: Color @Composable get() = LocalTema.current.fondoDeBoton
internal val ColorAviso = Color(0xFFFF5252)
internal val GrisBajoConsumo = Color(0xFFB0B0B0)

/** Un color por jugador. */
@Composable
internal fun colorDe(jugador: Int): Color = LocalTema.current.run { if (jugador == ControlDePartida.YO) mio else rival }

/** Cada contador tiene su color, para saber cuál es sin leer. */
@Composable
internal fun colorDe(contador: Contador): Color = when (contador) {
    Contador.Vida -> ColorPrincipal
    Contador.Veneno -> Verde
    Contador.Impuesto -> Gris
    is Contador.Comandante -> LocalTema.current.comandantes.let { it[contador.rival % it.size] }
}

@Composable
internal fun nombreDe(contador: Contador, configuracion: Configuracion): String = when (contador) {
    Contador.Vida -> stringResource(R.string.vida)
    Contador.Veneno -> stringResource(R.string.veneno)
    Contador.Impuesto -> stringResource(R.string.impuesto)
    is Contador.Comandante ->
        if (configuracion.rivales == 1) {
            stringResource(R.string.comandante)
        } else {
            stringResource(R.string.comandante_numero, contador.rival + 1)
        }
}

/** Angosta, para que los números entren bien grandes. Barlow Condensed, de licencia libre. */
private val Letra = FontFamily(
    Font(R.font.barlow_condensed_light, FontWeight.Light),
    Font(R.font.barlow_condensed_medium, FontWeight.Medium),
    Font(R.font.barlow_condensed_semibold, FontWeight.SemiBold),
    Font(R.font.barlow_condensed_bold, FontWeight.Bold),
)

// Los estilos de Wear ya traen su propia letra, así que hay que cambiarla en cada uno.
internal val Letras = Typography().run {
    copy(
        displayLarge = displayLarge.conNuestraLetra(),
        displayMedium = displayMedium.conNuestraLetra(),
        displaySmall = displaySmall.conNuestraLetra(),
        titleLarge = titleLarge.conNuestraLetra(),
        titleMedium = titleMedium.conNuestraLetra(),
        titleSmall = titleSmall.conNuestraLetra(),
        labelLarge = labelLarge.conNuestraLetra(),
        labelMedium = labelMedium.conNuestraLetra(),
        labelSmall = labelSmall.conNuestraLetra(),
        bodyLarge = bodyLarge.conNuestraLetra(),
        bodyMedium = bodyMedium.conNuestraLetra(),
        bodySmall = bodySmall.conNuestraLetra(),
        bodyExtraSmall = bodyExtraSmall.conNuestraLetra(),
        numeralExtraLarge = numeralExtraLarge.conNuestraLetra(),
        numeralLarge = numeralLarge.conNuestraLetra(),
        numeralMedium = numeralMedium.conNuestraLetra(),
        numeralSmall = numeralSmall.conNuestraLetra(),
        numeralExtraSmall = numeralExtraSmall.conNuestraLetra(),
    )
}

private fun TextStyle.conNuestraLetra() = copy(fontFamily = Letra, letterSpacing = 0.01.em)

internal fun coloresDe(tema: Tema) = ColorScheme(
    primary = tema.mio,
    onPrimary = Color.Black,
    primaryContainer = tema.fondoDeBoton,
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
