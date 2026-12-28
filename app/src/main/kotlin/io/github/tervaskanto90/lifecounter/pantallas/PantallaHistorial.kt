package io.github.tervaskanto90.lifecounter.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import io.github.tervaskanto90.lifecounter.R
import io.github.tervaskanto90.lifecounter.Tema
import io.github.tervaskanto90.lifecounter.reglas.Registro
import io.github.tervaskanto90.lifecounter.reglas.balance
import io.github.tervaskanto90.lifecounter.reglas.porMazo
import io.github.tervaskanto90.lifecounter.reglas.racha
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** Cuántas ganó, la racha, cómo le va a cada mazo y las últimas partidas. */
@Composable
internal fun PantallaHistorial(registros: List<Registro>) {
    val balance = remember(registros) { registros.balance() }
    val porMazo = remember(registros) { registros.porMazo() }
    val lista = rememberTransformingLazyColumnState()
    ScreenScaffold(scrollState = lista, modifier = Modifier.background(Color.Black)) { margen ->
        TransformingLazyColumn(state = lista, contentPadding = margen) {
            item { Centrado(stringResource(R.string.historial), ColorPrincipal, 18) }
            item { Centrado(stringResource(R.string.ganaste_tantas, balance.ganadas, balance.jugadas), Color.White, 21) }
            if (registros.isNotEmpty()) {
                item {
                    val racha = registros.racha()
                    val texto = if (registros.last().gane) R.plurals.racha_ganando else R.plurals.racha_perdiendo
                    Centrado(pluralStringResource(texto, racha, racha), Color.LightGray, 17)
                }
            }
            item { Centrado(stringResource(R.string.por_mazo), ColorPrincipal, 18) }
            items(porMazo) { (mazo, suyo) ->
                Renglon(mazo, stringResource(R.string.ganadas_de_jugadas, suyo.ganadas, suyo.jugadas))
            }
            item { Centrado(stringResource(R.string.ultimas), ColorPrincipal, 18) }
            items(registros.takeLast(ULTIMAS).asReversed()) { registro ->
                val resultado = stringResource(if (registro.gane) R.string.gane else R.string.perdi)
                val dia = DIA.format(Instant.ofEpochMilli(registro.termino).atZone(ZoneId.systemDefault()))
                Renglon(registro.mazo, "$resultado · $dia", registro.minutos?.let { stringResource(R.string.minutos, it) })
            }
        }
    }
}

@Composable
private fun Centrado(texto: String, color: Color, medida: Int) {
    Text(
        text = texto,
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        color = color,
        fontSize = medida.sp,
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center,
        maxLines = 1,
    )
}

/** El puntito dice con qué mazo fue. */
@Composable
private fun Renglon(mazo: String, texto: String, alFinal: String? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val color = Tema.entries.find { it.name == mazo }?.mio ?: Color.Gray
        Box(Modifier.size(12.dp).background(color, CircleShape))
        Text(texto, Modifier.weight(1f), color = Color.White, fontSize = 17.sp, style = cifras(), maxLines = 1)
        if (alFinal != null) Text(alFinal, color = Color.LightGray, fontSize = 16.sp, style = cifras(), maxLines = 1)
    }
}

/** Los colores de la app: conviene uno por mazo, así el historial los distingue. */
@Composable
internal fun PantallaMazos(actual: Tema, alElegir: (Tema) -> Unit) {
    val lista = rememberTransformingLazyColumnState()
    ScreenScaffold(scrollState = lista, modifier = Modifier.background(Color.Black)) { margen ->
        TransformingLazyColumn(state = lista, contentPadding = margen) {
            item { Centrado(stringResource(R.string.elegi_mazo), Color.LightGray, 17) }
            items(Tema.entries) { tema ->
                Button(
                    onClick = { alElegir(tema) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (tema == actual) Modifier.border(2.dp, tema.mio, ButtonDefaults.shape) else Modifier),
                    colors = ButtonDefaults.buttonColors(containerColor = tema.fondoDeBoton, contentColor = tema.mio),
                ) {
                    Text(
                        text = stringResource(R.string.mazo_y_color, stringResource(tema.nombre)),
                        modifier = Modifier.fillMaxWidth(),
                        fontSize = 20.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

internal val Tema.nombre: Int
    get() = when (this) {
        Tema.Cian -> R.string.mazo_cian
        Tema.Violeta -> R.string.mazo_violeta
        Tema.Rosa -> R.string.mazo_rosa
        Tema.Dorado -> R.string.mazo_dorado
        Tema.Azul -> R.string.mazo_azul
    }

private val DIA = DateTimeFormatter.ofPattern("d/M")
private const val ULTIMAS = 20
