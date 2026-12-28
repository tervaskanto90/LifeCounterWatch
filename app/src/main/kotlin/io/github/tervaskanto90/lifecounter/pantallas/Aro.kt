package io.github.tervaskanto90.lifecounter.pantallas

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import io.github.tervaskanto90.lifecounter.ControlDePartida.Companion.RIVAL
import io.github.tervaskanto90.lifecounter.ControlDePartida.Companion.YO
import io.github.tervaskanto90.lifecounter.reglas.Contador
import io.github.tervaskanto90.lifecounter.reglas.Partida
import kotlin.math.abs

/** Un tramo del borde del reloj: dónde empieza y cuánto mide, en grados. [luz] es lo mismo para el resplandor. */
private class Tramo(val desde: Float, val largo: Float, val luz: Pair<Float, Float>)

// Queda libre la derecha, donde van los puntitos de las páginas.
private val Entero = Tramo(desde = 22f, largo = 316f, luz = 0f to 360f)
private val DeArriba = Tramo(desde = 200f, largo = 140f, luz = 180f to 180f)
private val DeAbajo = Tramo(desde = 160f, largo = -140f, luz = 0f to 180f)

/** El borde del reloj muestra de un vistazo cuánta vida queda, o cuánto falta para perder. */
@Composable
internal fun Aro(partida: Partida, contador: Contador, elegido: Int) {
    if (partida.configuracion.jugadores == 1) {
        TramoDelAro(partida, contador, YO, Entero, colorDe(contador), intensidad = 1f)
    } else {
        for ((jugador, tramo) in listOf(RIVAL to DeArriba, YO to DeAbajo)) {
            val intensidad = if (jugador == elegido) 1f else 0.4f
            TramoDelAro(partida, contador, jugador, tramo, colorDe(jugador), intensidad)
        }
    }
}

@Composable
private fun TramoDelAro(
    partida: Partida,
    contador: Contador,
    jugador: Int,
    tramo: Tramo,
    color: Color,
    intensidad: Float,
) {
    val avisa = partida.avisa(jugador, contador)
    val lleno = animateFloatAsState(
        targetValue = if (avisa) 1f else partida.proporcion(jugador, contador),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
    )
    val pintura = animateColorAsState((if (avisa) ColorAviso else color).copy(alpha = intensidad), tween(250))
    val alarma = remember { Animatable(0f) }
    LaunchedEffect(avisa) {
        if (avisa) {
            repeat(3) {
                alarma.snapTo(1f)
                alarma.animateTo(0f, tween(600))
            }
        }
    }
    val peligro = if (contador == Contador.Vida) partida.peligro(jugador) else 0f
    if (peligro > 0f) Latido(tramo, peligro)
    Canvas(Modifier.fillMaxSize()) {
        if (alarma.value > 0f) resplandor(tramo, alarma.value)
        arco(tramo, 1f, pintura.value.copy(alpha = 0.18f))
        if (lleno.value > 0.004f) arco(tramo, lleno.value, pintura.value)
    }
}

/** Con poca vida el borde late como un corazón, más rápido cuanto menos queda. */
@Composable
private fun Latido(tramo: Tramo, peligro: Float) {
    val periodo = (1500 - 900 * peligro).toInt()
    // Con otra vida cambia el ritmo: hay que empezar la animación de nuevo.
    key(periodo) {
        val momento = rememberInfiniteTransition().animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(periodo, easing = LinearEasing)),
        )
        Canvas(Modifier.fillMaxSize()) {
            val fuerza = maxOf(golpe(momento.value, 0.12f), 0.65f * golpe(momento.value, 0.38f))
            if (fuerza > 0f) resplandor(tramo, fuerza * (0.45f + 0.35f * peligro))
        }
    }
}

/** Uno de los dos golpes del latido: vale 1 en [centro] y se apaga enseguida. */
private fun golpe(momento: Float, centro: Float): Float = (1f - abs(momento - centro) / 0.12f).coerceAtLeast(0f)

private fun DrawScope.arco(tramo: Tramo, parte: Float, color: Color) {
    val grosor = size.minDimension * 0.026f
    val margen = size.minDimension * 0.022f + grosor / 2
    drawArc(
        color = color,
        startAngle = tramo.desde,
        sweepAngle = tramo.largo * parte,
        useCenter = false,
        topLeft = Offset(margen, margen),
        size = Size(size.width - margen * 2, size.height - margen * 2),
        style = Stroke(grosor, cap = StrokeCap.Round),
    )
}

/** Un latido rojo desde el borde, cuando alguien llega al número con el que pierde. */
private fun DrawScope.resplandor(tramo: Tramo, fuerza: Float) = drawArc(
    brush = Brush.radialGradient(0.55f to Color.Transparent, 1f to ColorAviso.copy(alpha = 0.7f * fuerza)),
    startAngle = tramo.luz.first,
    sweepAngle = tramo.luz.second,
    useCenter = true,
)

/** En la vida, el rojo avisa que perdió por cualquier motivo. */
internal fun Partida.avisa(jugador: Int, contador: Contador): Boolean {
    val avisos = avisos(jugador)
    return contador in avisos || (contador == Contador.Vida && avisos.isNotEmpty())
}

private fun Partida.proporcion(jugador: Int, contador: Contador): Float {
    val tope = when (contador) {
        // No tiene un máximo ni hace perder: el aro queda vacío.
        Contador.Impuesto -> return 0f
        Contador.Vida -> configuracion.vidaInicial
        Contador.Veneno -> Partida.VENENO_FATAL
        is Contador.Comandante -> Partida.COMANDANTE_FATAL
    }
    return (valor(jugador, contador).toFloat() / tope).coerceIn(0f, 1f)
}
