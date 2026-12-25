package io.github.tervaskanto90.lifecounter.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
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

    PantallaRedonda(modifier.background(Color.Black)) { lado ->
        // La corona cambia números, no páginas: la recibe el contenido de la página a la vista.
        VerticalPager(state = paginas, rotaryScrollableBehavior = null) { pagina ->
            AnimatedPage(pageIndex = pagina, pagerState = paginas) {
                Box(Modifier.corona(cambiar)) {
                    if (unoSolo) {
                        UnJugador(partida, contadores[pagina], control, lado, cambiar)
                    } else {
                        DosJugadores(partida, contadores[pagina], control, lado, cambiar)
                    }
                }
            }
        }
        VerticalPageIndicator(paginas, Modifier.align(Alignment.CenterEnd))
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

@Composable
private fun UnJugador(
    partida: Partida,
    contador: Contador,
    control: ControlDePartida,
    lado: Dp,
    alCambiar: (Int) -> Unit,
) {
    val esVida = contador == Contador.Vida
    Box(Modifier.fillMaxSize()) {
        ZonasMasMenos(alCambiar)
        Signos(lado, colorDe(contador), margen = lado * 0.075f)
        Numero(
            numero = partida.valor(YO, contador),
            alto = lado * if (esVida) 0.46f else 0.42f,
            modifier = Modifier.align(Alignment.Center),
            color = colorDelNumero(partida, YO, contador, Color.White),
        )
        val arriba = Modifier.align(Alignment.TopCenter)
        when {
            control.acumulado != 0 && control.contador == contador ->
                Acumulado(control.acumulado, lado * 0.15f, colorDe(contador), arriba.padding(top = lado * 0.09f))
            esVida -> Aviso(partida, listOf(YO), lado, arriba.padding(top = lado * 0.14f))
            else -> Rotulo(nombreDe(contador, partida.configuracion), colorDe(contador), lado, arriba.padding(top = lado * 0.14f))
        }
        if (!esVida) {
            // El daño de comandante baja la vida: conviene verla mientras se carga.
            Text(
                text = stringResource(R.string.nombre_y_valor, stringResource(R.string.vida), partida.vida(YO).comoTexto()),
                modifier = Modifier.align(Alignment.Center).offset(y = lado * 0.2f),
                color = if (partida.vida(YO) > 0) Color.LightGray else ColorAviso,
                fontSize = (lado * 0.07f).comoLetra(),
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
                numero = partida.valor(jugador, contador),
                alto = lado * 0.3f,
                modifier = Modifier.alpha(if (elegida) 1f else 0.55f),
                color = colorDelNumero(partida, jugador, contador, colorDe(jugador)),
            )
        }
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
        when {
            control.acumulado != 0 -> Acumulado(control.acumulado, lado * 0.13f, colorDe(control.jugador))
            contador != Contador.Vida -> Rotulo(nombreDe(contador, partida.configuracion), colorDe(contador), lado)
            listOf(YO, RIVAL).any { partida.avisos(it).isNotEmpty() } ->
                Aviso(partida, listOf(control.jugador, YO + RIVAL - control.jugador), lado)
            else -> Box(Modifier.size(width = lado * 0.4f, height = 1.dp).background(Color.DarkGray))
        }
        BotonMenu(alVerMenu)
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
private fun Rotulo(texto: String, color: Color, lado: Dp, modifier: Modifier = Modifier) {
    Text(text = texto, modifier = modifier, color = color, fontSize = (lado * 0.07f).comoLetra(), maxLines = 1)
}

/** En la página de la vida, el rojo avisa que perdió por cualquier motivo. */
private fun colorDelNumero(partida: Partida, jugador: Int, contador: Contador, normal: Color): Color {
    val avisos = partida.avisos(jugador)
    return if (contador in avisos || (contador == Contador.Vida && avisos.isNotEmpty())) ColorAviso else normal
}
