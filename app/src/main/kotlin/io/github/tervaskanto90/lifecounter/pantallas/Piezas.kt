package io.github.tervaskanto90.lifecounter.pantallas

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.IconButton
import androidx.wear.compose.material3.IconButtonDefaults
import androidx.wear.compose.material3.Text
import io.github.tervaskanto90.lifecounter.R
import kotlin.math.abs
import kotlin.math.sign
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * El número principal: más chico si tiene tres cifras, para que no llegue al borde. Al cambiar pega
 * un salto corto hacia arriba si sube y hacia abajo si baja.
 */
@Composable
internal fun Numero(
    numero: Int,
    alto: Dp,
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    grosor: FontWeight = FontWeight.Bold,
) {
    val texto = numero.comoTexto()
    val medida = if (texto.length <= 2) alto else alto * 0.65f
    val anterior = remember { mutableIntStateOf(numero) }
    val salto = remember { Animatable(0f) }
    LaunchedEffect(numero) {
        val sentido = (numero - anterior.intValue).sign
        anterior.intValue = numero
        if (sentido != 0) {
            salto.snapTo(sentido.toFloat())
            salto.animateTo(0f, spring(dampingRatio = 0.4f, stiffness = 700f))
        }
    }
    Text(
        text = texto,
        modifier = modifier.graphicsLayer {
            // La letra deja más aire arriba que abajo: se sube un poco para que quede centrada.
            translationY = -medida.toPx() * (0.05f + 0.045f * salto.value)
            val escala = 1f + 0.06f * abs(salto.value)
            scaleX = escala
            scaleY = escala
        },
        color = color,
        fontSize = medida.comoLetra(),
        fontWeight = grosor,
        maxLines = 1,
        style = cifras(),
    )
}

/** Dos zonas grandes de toque: la izquierda resta y la derecha suma. Manteniendo apretado va de a cinco. */
@Composable
internal fun ZonasMasMenos(color: Color, alCambiar: (Int) -> Unit) {
    Row(Modifier.fillMaxSize()) {
        Zona(stringResource(R.string.restar), color, aLaDerecha = false) { alCambiar(-it) }
        Zona(stringResource(R.string.sumar), color, aLaDerecha = true) { alCambiar(it) }
    }
}

/** Al tocarla se enciende un destello desde el borde de ese lado. */
@Composable
private fun RowScope.Zona(descripcion: String, color: Color, aLaDerecha: Boolean, alTocar: (Int) -> Unit) {
    val toques = remember { MutableInteractionSource() }
    val apretado by toques.collectIsPressedAsState()
    val destello = remember { Animatable(0f) }
    val alcance = rememberCoroutineScope()
    val tocar = { puntos: Int ->
        alTocar(puntos)
        alcance.launch {
            destello.snapTo(1f)
            destello.animateTo(0f, tween(450))
        }
        Unit
    }
    Box(
        Modifier
            .weight(1f)
            .fillMaxHeight()
            .semantics { contentDescription = descripcion }
            .combinedClickable(
                interactionSource = toques,
                indication = null,
                role = Role.Button,
                // Ya vibra con cada cambio.
                hapticFeedbackEnabled = false,
                onLongClick = {
                    alcance.launch {
                        do {
                            tocar(DE_A_MUCHOS)
                            delay(REPITE_MS)
                        } while (apretado)
                    }
                },
                onClick = { tocar(1) },
            )
            .drawBehind {
                if (destello.value > 0f) {
                    val centro = Offset(if (aLaDerecha) size.width else 0f, size.height / 2)
                    val radio = minOf(size.width, size.height * 0.55f)
                    val luz = color.copy(alpha = 0.5f * destello.value)
                    drawCircle(Brush.radialGradient(listOf(luz, Color.Transparent), centro, radio), radio, centro)
                }
            },
    )
}

private const val DE_A_MUCHOS = 5
private const val REPITE_MS = 600L

/**
 * Con dos dedos o la mano apoyados un momento, avisa. Mientras tanto nadie más recibe el toque, así
 * que nunca cambia la vida ni la página.
 */
internal fun Modifier.manoApoyada(alApoyar: () -> Unit): Modifier = pointerInput(alApoyar) {
    awaitEachGesture {
        do {
            val apoyados = awaitPointerEvent(PointerEventPass.Initial).changes.count { it.pressed }
            if (apoyados == 0) return@awaitEachGesture
        } while (apoyados < 2)
        currentEvent.changes.forEach { it.consume() }
        if (withTimeoutOrNull(APOYADA_MS) { consumirHastaSoltar() } == null) {
            alApoyar()
            consumirHastaSoltar()
        }
    }
}

private suspend fun AwaitPointerEventScope.consumirHastaSoltar() {
    do {
        val evento = awaitPointerEvent(PointerEventPass.Initial)
        evento.changes.forEach { it.consume() }
    } while (evento.changes.any { it.pressed })
}

private const val APOYADA_MS = 300L

@Composable
internal fun BoxScope.Signos(lado: Dp, color: Color, margen: Dp = lado * 0.075f) {
    for ((signo, lugar) in listOf("−" to Alignment.CenterStart, "+" to Alignment.CenterEnd)) {
        Text(
            text = signo,
            modifier = Modifier.align(lugar).padding(horizontal = margen).clearAndSetSemantics {},
            color = color,
            fontSize = (lado * 0.17f).comoLetra(),
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
internal fun Acumulado(puntos: Int, lado: Dp, color: Color, modifier: Modifier = Modifier) {
    Text(
        text = conSigno(puntos),
        modifier = modifier,
        color = color,
        fontSize = lado.comoLetra(),
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        style = cifras(),
    )
}

/** Un botón propio: se hunde apenas mientras se lo toca. */
@Composable
internal fun Modifier.boton(forma: Shape, alTocar: () -> Unit): Modifier {
    val toques = remember { MutableInteractionSource() }
    val apretado by toques.collectIsPressedAsState()
    val escala = animateFloatAsState(if (apretado) 0.92f else 1f, spring(dampingRatio = 0.5f, stiffness = 800f))
    return this
        .graphicsLayer {
            scaleX = escala.value
            scaleY = escala.value
        }
        .clip(forma)
        .clickable(toques, LocalIndication.current, role = Role.Button, onClick = alTocar)
}

/** Siempre recibe el toque: si no, tocarlo sin nada para deshacer cambiaría la vida. */
@Composable
internal fun BotonDeshacer(puedeDeshacer: Boolean, alDeshacer: () -> Unit) =
    BotonConIcono(R.drawable.icono_deshacer, stringResource(R.string.deshacer), alDeshacer, apagado = !puedeDeshacer)

@Composable
internal fun BotonMenu(alVerMenu: () -> Unit) =
    BotonConIcono(R.drawable.icono_historial, stringResource(R.string.menu), alVerMenu)

@Composable
private fun BotonConIcono(icono: Int, descripcion: String, alTocar: () -> Unit, apagado: Boolean = false) {
    val fuerza by animateFloatAsState(if (apagado) 0.3f else 1f)
    IconButton(
        onClick = alTocar,
        modifier = Modifier.size(48.dp),
        colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White),
    ) {
        Icon(
            painter = painterResource(icono),
            contentDescription = descripcion,
            modifier = Modifier.size(24.dp).alpha(fuerza),
        )
    }
}
