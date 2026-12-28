package io.github.tervaskanto90.lifecounter.pantallas

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.wear.compose.foundation.pager.VerticalPager
import androidx.wear.compose.foundation.pager.rememberPagerState
import androidx.wear.compose.material3.AnimatedPage
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.VerticalPageIndicator
import io.github.tervaskanto90.lifecounter.Ajustes
import io.github.tervaskanto90.lifecounter.AlGirarLaMuneca
import io.github.tervaskanto90.lifecounter.ControlDePartida
import io.github.tervaskanto90.lifecounter.ControlDePartida.Companion.RIVAL
import io.github.tervaskanto90.lifecounter.ControlDePartida.Companion.YO
import io.github.tervaskanto90.lifecounter.Giroscopio
import io.github.tervaskanto90.lifecounter.R
import io.github.tervaskanto90.lifecounter.Vibracion
import io.github.tervaskanto90.lifecounter.corona
import io.github.tervaskanto90.lifecounter.reglas.Contador
import io.github.tervaskanto90.lifecounter.reglas.Partida
import kotlinx.coroutines.launch

/**
 * Una página por contador, que se pasan deslizando en vertical: hacia el costado es "volver". La
 * corona y los toques cambian el contador que se ve. Girar la muñeca solo pasa al siguiente.
 */
@Composable
internal fun PantallaPartida(
    partida: Partida,
    control: ControlDePartida,
    ajustes: Ajustes,
    giroscopio: Giroscopio,
    vibracion: Vibracion,
    alVerMenu: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contadores = partida.configuracion.contadores
    val paginas = rememberPagerState(initialPage = contadores.indexOf(control.contador)) { contadores.size }
    LaunchedEffect(paginas) {
        snapshotFlow { paginas.currentPage }.collect { control.elegir(contador = contadores[it]) }
    }
    val alcance = rememberCoroutineScope()
    AlGirarLaMuneca(ajustes, giroscopio) {
        vibracion.tic()
        val siguiente = paginas.currentPage + 1
        alcance.launch {
            // Del último al primero salta: al cruzar páginas, el foco de la corona corta la animación.
            if (siguiente < contadores.size) paginas.animateScrollToPage(siguiente) else paginas.scrollToPage(0)
        }
    }
    val cambiar = { puntos: Int -> vibracion.acompanar(control.cambiar(puntos)) }
    val unoSolo = partida.configuracion.jugadores == 1

    val donde = remember { DondeToca() }
    val luz = remember { Animatable(0f) }
    // Con un dedo quieto en el medio, el reloj vibra mi vida. No cambia nada.
    val sentir = {
        if (donde.enElMedio) {
            vibracion.contar(partida.vida(YO))
            alcance.launch {
                luz.snapTo(1f)
                luz.animateTo(0f, tween(1200))
            }
        }
        donde.enElMedio
    }

    PantallaRedonda(modifier.background(Color.Black).then(donde.modificador).luzEnElMedio(ColorPrincipal) { luz.value }) { lado ->
        Aro(partida, control.contador, control.jugador)
        // La corona cambia números, no páginas: la recibe el contenido de la página a la vista.
        VerticalPager(state = paginas, rotaryScrollableBehavior = null) { pagina ->
            AnimatedPage(pageIndex = pagina, pagerState = paginas) {
                Box(Modifier.corona(cambiar)) {
                    if (unoSolo) {
                        UnJugador(partida, contadores[pagina], control, lado, sentir, cambiar)
                    } else {
                        DosJugadores(partida, contadores[pagina], control, lado, sentir, cambiar)
                    }
                }
            }
        }
        VerticalPageIndicator(paginas, Modifier.align(Alignment.CenterEnd), backgroundColor = Color.Transparent)
        if (unoSolo) {
            Row(Modifier.align(Alignment.BottomCenter).padding(bottom = lado * 0.05f)) {
                BotonDeshacer(partida.puedeDeshacer, control::deshacer)
                BotonMenu(alVerMenu)
            }
        } else {
            LineaDelMedio(partida, control, lado, alVerMenu)
        }
    }
}

/** Muestra que el reloj entendió el pedido, aunque la vibración no se sienta. */
private fun Modifier.luzEnElMedio(color: Color, fuerza: () -> Float): Modifier = drawBehind {
    if (fuerza() > 0f) {
        val radio = size.minDimension * 0.45f
        drawCircle(Brush.radialGradient(listOf(color.copy(alpha = 0.6f * fuerza()), Color.Transparent), center, radio), radio)
    }
}

@Composable
private fun UnJugador(
    partida: Partida,
    contador: Contador,
    control: ControlDePartida,
    lado: Dp,
    alMantener: () -> Boolean,
    alCambiar: (Int) -> Unit,
) {
    val esVida = contador == Contador.Vida
    Box(Modifier.fillMaxSize()) {
        ZonasMasMenos(colorDe(contador), alMantener, alCambiar)
        Signos(lado, colorDe(contador))
        Numero(
            numero = partida.valor(YO, contador),
            alto = lado * if (esVida) 0.66f else 0.54f,
            modifier = Modifier.align(Alignment.Center).offset(y = lado * if (esVida) 0f else -0.04f),
            color = if (partida.avisa(YO, contador)) ColorAviso else Color.White,
        )
        Box(
            modifier = Modifier.align(Alignment.TopCenter).padding(top = lado * 0.06f).height(lado * 0.2f),
            contentAlignment = Alignment.Center,
        ) {
            Cartel(
                cartel = when {
                    control.acumulado != 0 && control.contador == contador -> QueDice.Acumulado
                    esVida && partida.avisos(YO).isNotEmpty() -> QueDice.Aviso
                    esVida -> QueDice.Nada
                    else -> QueDice.Nombre
                },
                acumulado = control.acumulado,
                color = colorDe(contador),
                lado = lado,
                aviso = { Aviso(partida, listOf(YO), lado) },
                nombre = { Rotulo(nombreDe(contador, partida.configuracion), colorDe(contador), lado) },
            )
        }
        if (!esVida) {
            // El daño de comandante baja la vida: conviene verla mientras se carga.
            Text(
                text = if (contador == Contador.Impuesto) {
                    stringResource(R.string.cuesta_de_mas, partida.recargo(YO))
                } else {
                    stringResource(R.string.nombre_y_valor, stringResource(R.string.vida), partida.vida(YO).comoTexto())
                },
                modifier = Modifier.align(Alignment.Center).offset(y = lado * 0.215f),
                color = if (partida.vida(YO) > 0) Color.LightGray else ColorAviso,
                fontSize = (lado * 0.08f).comoLetra(),
                fontWeight = FontWeight.SemiBold,
                style = cifras(),
            )
        }
    }
}

/** El rival arriba y yo abajo. */
@Composable
private fun DosJugadores(
    partida: Partida,
    contador: Contador,
    control: ControlDePartida,
    lado: Dp,
    alMantener: () -> Boolean,
    alCambiar: (Int) -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        for (jugador in listOf(RIVAL, YO)) {
            Mitad(
                jugador = jugador,
                partida = partida,
                contador = contador,
                elegida = control.jugador == jugador,
                lado = lado,
                alElegir = { control.elegir(jugador = jugador) },
                alMantener = alMantener,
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
    contador: Contador,
    elegida: Boolean,
    lado: Dp,
    alElegir: () -> Unit,
    alMantener: () -> Boolean,
    alCambiar: (Int) -> Unit,
) {
    val fuerza by animateFloatAsState(if (elegida) 1f else 0f, spring(dampingRatio = 0.7f, stiffness = 500f))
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
                        .combinedClickable(
                            role = Role.Button,
                            hapticFeedbackEnabled = false,
                            onLongClick = { if (!alMantener()) alElegir() },
                            onClick = alElegir,
                        )
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (elegida) {
            ZonasMasMenos(colorDe(jugador), alMantener, alCambiar)
            Signos(lado, colorDe(jugador), margen = lado * 0.175f)
        }
        Numero(
            numero = partida.valor(jugador, contador),
            alto = lado * 0.42f,
            // El que no está elegido queda más chico y apagado.
            modifier = Modifier.graphicsLayer {
                val escala = 0.8f + 0.2f * fuerza
                scaleX = escala
                scaleY = escala
                alpha = (0.55f + 0.45f * fuerza).coerceIn(0f, 1f)
            },
            color = if (partida.avisa(jugador, contador)) ColorAviso else colorDe(jugador),
        )
    }
}

/** Entre los dos jugadores: los botones y, en el centro, lo que haya para decir. */
@Composable
private fun BoxScope.LineaDelMedio(partida: Partida, control: ControlDePartida, lado: Dp, alVerMenu: () -> Unit) {
    Row(
        modifier = Modifier.align(Alignment.Center).fillMaxWidth().padding(horizontal = lado * 0.03f),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BotonDeshacer(partida.puedeDeshacer, control::deshacer)
        val contador = control.contador
        Cartel(
            cartel = when {
                control.acumulado != 0 -> QueDice.Acumulado
                contador != Contador.Vida -> QueDice.Nombre
                listOf(YO, RIVAL).any { partida.avisos(it).isNotEmpty() } -> QueDice.Aviso
                control.diceQuienEmpieza -> QueDice.QuienEmpieza
                else -> QueDice.Nada
            },
            acumulado = control.acumulado,
            color = colorDe(control.jugador),
            lado = lado,
            aviso = { Aviso(partida, listOf(control.jugador, YO + RIVAL - control.jugador), lado) },
            nombre = {
                val nombre = nombreDe(contador, partida.configuracion)
                val recargo = conSigno(partida.recargo(control.jugador))
                val texto = if (contador == Contador.Impuesto) stringResource(R.string.nombre_y_valor, nombre, recargo) else nombre
                Rotulo(texto, colorDe(contador), lado)
            },
            quienEmpieza = {
                control.sorteado?.let {
                    val texto = stringResource(if (it == YO) R.string.empezas_vos else R.string.empieza_el_rival)
                    // Un poco más chico: si no entra entre los botones, los corre.
                    Rotulo(texto, colorDe(it), lado, medida = 0.08f)
                }
            },
        )
        BotonMenu(alVerMenu)
    }
}

private enum class QueDice { Nada, Acumulado, Aviso, Nombre, QuienEmpieza }

/** Lo que se está cargando aparece creciendo y, al confirmarse, cae hacia el número. */
@Composable
private fun Cartel(
    cartel: QueDice,
    acumulado: Int,
    color: Color,
    lado: Dp,
    aviso: @Composable () -> Unit,
    nombre: @Composable () -> Unit,
    quienEmpieza: @Composable () -> Unit = {},
) {
    AnimatedContent(
        targetState = cartel,
        transitionSpec = {
            val entra = fadeIn(tween(140)) + scaleIn(tween(140), initialScale = 0.6f)
            val sale = fadeOut(tween(200)) + slideOutVertically(tween(200)) { it / 2 }
            entra togetherWith sale using SizeTransform(clip = false)
        },
        contentAlignment = Alignment.Center,
    ) { queDice ->
        // Al irse, el acumulado ya vale cero: se sigue mostrando el último.
        val ultimo = remember { mutableIntStateOf(acumulado) }
        SideEffect { if (acumulado != 0) ultimo.intValue = acumulado }
        when (queDice) {
            QueDice.Nada -> Unit
            QueDice.Acumulado -> Acumulado(if (acumulado != 0) acumulado else ultimo.intValue, lado * 0.17f, color)
            QueDice.Aviso -> aviso()
            QueDice.Nombre -> nombre()
            QueDice.QuienEmpieza -> quienEmpieza()
        }
    }
}

/** Dice con qué se perdió, para el primero de [jugadores] que haya llegado. */
@Composable
private fun Aviso(partida: Partida, jugadores: List<Int>, lado: Dp, modifier: Modifier = Modifier) {
    val jugador = jugadores.firstOrNull { partida.avisos(it).isNotEmpty() } ?: return
    val avisos = partida.avisos(jugador)
    val contador = avisos.firstOrNull { it != Contador.Vida }
    val texto = if (contador == null) {
        stringResource(R.string.sin_vidas)
    } else {
        stringResource(
            R.string.nombre_y_valor,
            nombreDe(contador, partida.configuracion),
            partida.valor(jugador, contador).comoTexto(),
        )
    }
    Rotulo(texto, ColorAviso, lado, modifier)
}

@Composable
private fun Rotulo(texto: String, color: Color, lado: Dp, modifier: Modifier = Modifier, medida: Float = 0.09f) {
    Text(
        text = texto,
        modifier = modifier,
        color = color,
        fontSize = (lado * medida).comoLetra(),
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
    )
}
