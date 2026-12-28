package io.github.tervaskanto90.lifecounter.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnItemScope
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.AlertDialogContent
import androidx.wear.compose.material3.AlertDialogDefaults
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import io.github.tervaskanto90.lifecounter.R
import io.github.tervaskanto90.lifecounter.reglas.Configuracion
import io.github.tervaskanto90.lifecounter.reglas.Contador
import io.github.tervaskanto90.lifecounter.reglas.Partida
import io.github.tervaskanto90.lifecounter.reglas.Renglon

/** Terminar o empezar otra, el dado, los ajustes y los últimos cambios, del más nuevo al más viejo. */
@Composable
internal fun PantallaMenu(
    partida: Partida,
    ahora: Long,
    alTerminar: () -> Unit,
    alDictar: (() -> Unit)?,
    alPedirPartidaNueva: () -> Unit,
    alVerSuerte: () -> Unit,
    alVerAjustes: () -> Unit,
) {
    val historial = partida.historial
    val lista = rememberTransformingLazyColumnState()
    ScreenScaffold(scrollState = lista, modifier = Modifier.background(Color.Black)) { margen ->
        TransformingLazyColumn(state = lista, contentPadding = margen) {
            // Deja arriba el lugar justo para que el borde redondo no corte el primero.
            val primero: @Composable TransformingLazyColumnItemScope.() -> Modifier =
                { Modifier.minimumVerticalContentPadding(ButtonDefaults.minimumVerticalListContentPadding) }
            // Solo está si lo prendieron, y es lo más apurado del menú.
            if (alDictar != null) item { BotonDeMenu(stringResource(R.string.dictar), alDictar, primero()) }
            // Sin cambios no hay nada para contar.
            if (historial.isNotEmpty()) {
                item {
                    BotonDeMenu(
                        texto = stringResource(R.string.terminar),
                        alTocar = alTerminar,
                        modifier = if (alDictar == null) primero() else Modifier,
                    )
                }
            }
            item {
                BotonDeMenu(
                    texto = stringResource(R.string.partida_nueva),
                    alTocar = alPedirPartidaNueva,
                    modifier = if (historial.isEmpty() && alDictar == null) primero() else Modifier,
                )
            }
            // Lado a lado, para que los cambios se sigan viendo sin deslizar.
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    BotonDeMenu(stringResource(R.string.dados), alVerSuerte, Modifier.weight(1f))
                    BotonDeMenu(stringResource(R.string.ajustes), alVerAjustes, Modifier.weight(1f))
                }
            }
            item {
                val minutos = partida.minutos(ahora)
                Text(
                    text = when {
                        historial.isEmpty() -> stringResource(R.string.sin_cambios)
                        minutos == null -> stringResource(R.string.cambios)
                        else -> stringResource(R.string.cambios_y_minutos, minutos)
                    },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    color = ColorPrincipal,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center,
                )
            }
            items(historial.takeLast(CAMBIOS_VISIBLES).asReversed()) { renglon -> RenglonDelHistorial(renglon, partida.configuracion) }
        }
    }
}

@Composable
private fun BotonDeMenu(texto: String, alTocar: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = alTocar,
        modifier = modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = FondoBoton, contentColor = Color.White),
    ) {
        Text(texto, Modifier.fillMaxWidth(), fontSize = 20.sp, textAlign = TextAlign.Center, maxLines = 1)
    }
}

@Composable
private fun RenglonDelHistorial(renglon: Renglon, configuracion: Configuracion) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(conSigno(renglon.cantidad), color = colorDe(renglon.jugador), fontSize = 26.sp, style = cifras())
            if (renglon.contador != Contador.Vida) {
                Text(nombreDe(renglon.contador, configuracion), color = colorDe(renglon.contador), fontSize = 16.sp)
            }
        }
        Text(
            text = renglon.valor.comoTexto(),
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            style = cifras(),
        )
    }
}

@Composable
internal fun PantallaConfirmar(alConfirmar: () -> Unit, alCancelar: () -> Unit) {
    AlertDialogContent(
        confirmButton = { AlertDialogDefaults.ConfirmButton(onClick = alConfirmar) },
        dismissButton = { AlertDialogDefaults.DismissButton(onClick = alCancelar) },
        title = { Text(stringResource(R.string.partida_nueva)) },
        text = { Text(stringResource(R.string.borrar_partida), textAlign = TextAlign.Center) },
        modifier = Modifier.background(Color.Black),
    )
}

private const val CAMBIOS_VISIBLES = 30
