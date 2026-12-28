package io.github.tervaskanto90.lifecounter.pantallas

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.wear.compose.material3.Text
import io.github.tervaskanto90.lifecounter.R
import io.github.tervaskanto90.lifecounter.reglas.Partida
import io.github.tervaskanto90.lifecounter.reglas.Resumen
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * La película de la partida: la vida se dibuja alrededor del reloj, de izquierda a derecha y más
 * afuera cuanto más alta. Abajo se dice cómo salió y, recién después, si hay revancha.
 */
@Composable
internal fun PantallaFinal(partida: Partida, ahora: Long, alCerrar: (gane: Boolean, revancha: Boolean) -> Unit) {
    // Al cerrar, la partida ya es otra mientras esta pantalla se va: sigue mostrando la que terminó.
    val terminada = remember { partida }
    val resumen = remember { Resumen(terminada) }
    var gane: Boolean? by rememberSaveable { mutableStateOf(null) }
    val avance = remember { Animatable(0f) }
    LaunchedEffect(Unit) { avance.animateTo(1f, tween(2500, easing = FastOutSlowInEasing)) }

    val colores = resumen.curvas.indices.map { colorDe(it) }
    PantallaRedonda(Modifier.background(Color.Black)) { lado ->
        Canvas(Modifier.fillMaxSize()) { pelicula(resumen, colores, avance.value) }
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = lado * -0.03f)
                .graphicsLayer { alpha = ((avance.value - 0.7f) / 0.3f).coerceIn(0f, 1f) },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            resumen.golpe?.let { Dato(stringResource(R.string.golpe, it.cantidad.comoTexto()), ColorAviso, lado) }
            if (resumen.vuelta != null) Dato(stringResource(R.string.se_dio_vuelta), Color.White, lado)
            terminada.minutos(ahora)?.let { Dato(stringResource(R.string.minutos, it), null, lado) }
        }
        Row(
            modifier = Modifier.align(Alignment.Center).offset(y = lado * 0.295f),
            horizontalArrangement = Arrangement.spacedBy(lado * 0.02f),
        ) {
            val resultado = gane
            if (resultado == null) {
                BotonFinal(stringResource(R.string.gane), lado, ColorPrincipal, Color.Black) { gane = true }
                BotonFinal(stringResource(R.string.perdi), lado, FondoBoton, Color.White) { gane = false }
            } else {
                BotonFinal(stringResource(R.string.revancha), lado, ColorPrincipal, Color.Black) { alCerrar(resultado, true) }
                BotonFinal(stringResource(R.string.listo), lado, FondoBoton, Color.White) { alCerrar(resultado, false) }
            }
        }
    }
}

/** El puntito es del mismo color que su marca en la curva. */
@Composable
private fun Dato(texto: String, marca: Color?, lado: Dp) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(lado * 0.02f)) {
        if (marca != null) Box(Modifier.size(lado * 0.035f).background(marca, CircleShape))
        Text(texto, color = Color.White, fontSize = (lado * 0.075f).comoLetra(), fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
private fun BotonFinal(texto: String, lado: Dp, fondo: Color, letra: Color, alTocar: () -> Unit) {
    Box(
        modifier = Modifier.size(lado * 0.33f, lado * 0.19f).boton(CircleShape, alTocar).background(fondo),
        contentAlignment = Alignment.Center,
    ) {
        Text(texto, color = letra, fontSize = (lado * 0.075f).comoLetra(), fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

private const val DESDE = 162f
private const val LARGO = 216f

private fun DrawScope.pelicula(resumen: Resumen, colores: List<Color>, avance: Float) {
    val techo = resumen.curvas.maxOf { it.max() }.coerceAtLeast(1)
    val pasos = (resumen.curvas.first().size - 1).coerceAtLeast(1)
    val adentro = size.minDimension * 0.31f
    val afuera = size.minDimension * 0.465f
    val hasta = avance * pasos

    fun punto(paso: Float, vida: Float): Offset {
        val angulo = (DESDE + LARGO * paso / pasos) * PI.toFloat() / 180f
        val radio = adentro + (afuera - adentro) * (vida / techo).coerceIn(0f, 1f)
        return center + Offset(cos(angulo) * radio, sin(angulo) * radio)
    }

    // La línea de vida cero.
    drawArc(
        color = Color.White.copy(alpha = 0.18f),
        startAngle = DESDE,
        sweepAngle = LARGO,
        useCenter = false,
        topLeft = center - Offset(adentro, adentro),
        size = size.copy(adentro * 2, adentro * 2),
        style = Stroke(size.minDimension * 0.006f),
    )
    val trazo = Stroke(size.minDimension * 0.018f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    // La propia va última, arriba de la del rival.
    for (jugador in resumen.curvas.indices.reversed()) {
        val curva = resumen.curvas[jugador]
        val camino = Path().apply {
            punto(0f, curva[0].toFloat()).let { moveTo(it.x, it.y) }
            for (cuadro in 1..(avance * CUADROS).toInt()) {
                val paso = pasos.toFloat() * cuadro / CUADROS
                val antes = paso.toInt().coerceAtMost(curva.lastIndex)
                val despues = (antes + 1).coerceAtMost(curva.lastIndex)
                punto(paso, curva[antes] + (curva[despues] - curva[antes]) * (paso - antes)).let { lineTo(it.x, it.y) }
            }
        }
        drawPath(camino, colores[jugador], style = trazo)
    }
    fun marca(jugador: Int, paso: Int, color: Color) {
        if (paso > hasta) return
        val donde = punto(paso.toFloat(), resumen.curvas[jugador][paso].toFloat())
        drawCircle(Color.Black, size.minDimension * 0.028f, donde)
        drawCircle(color, size.minDimension * 0.02f, donde)
    }
    resumen.vuelta?.let { marca(0, it, Color.White) }
    resumen.golpe?.let { marca(it.jugador, it.paso, ColorAviso) }
}

private const val CUADROS = 240
