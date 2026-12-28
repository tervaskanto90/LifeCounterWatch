package io.github.tervaskanto90.lifecounter.pantallas

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.AlertDialogContent
import androidx.wear.compose.material3.AlertDialogDefaults
import androidx.wear.compose.material3.Text
import io.github.tervaskanto90.lifecounter.ControlDePartida.Companion.RIVAL
import io.github.tervaskanto90.lifecounter.ControlDePartida.Companion.YO
import io.github.tervaskanto90.lifecounter.R
import io.github.tervaskanto90.lifecounter.reglas.Contador
import io.github.tervaskanto90.lifecounter.reglas.Orden

/** Muestra lo que se entendió. Nada cambia hasta confirmarlo con un toque. */
@Composable
internal fun PantallaDictado(orden: Orden?, alConfirmar: (Orden) -> Unit, alCancelar: () -> Unit) {
    if (orden == null) {
        AlertDialogContent(
            edgeButton = { AlertDialogDefaults.EdgeButton(onClick = alCancelar) },
            title = { Text(stringResource(R.string.no_entendi)) },
            text = { Text(stringResource(R.string.proba_decir), textAlign = TextAlign.Center) },
            modifier = Modifier.background(Color.Black),
        )
        return
    }
    val contador = stringResource(if (orden.contador == Contador.Veneno) R.string.veneno else R.string.vida)
    val quien = stringResource(if (orden.esDelRival) R.string.para_el_rival else R.string.para_vos)
    AlertDialogContent(
        confirmButton = { AlertDialogDefaults.ConfirmButton(onClick = { alConfirmar(orden) }) },
        dismissButton = { AlertDialogDefaults.DismissButton(onClick = alCancelar) },
        title = {
            Text(
                text = stringResource(R.string.nombre_y_valor, contador, conSigno(orden.cantidad)),
                color = colorDe(if (orden.esDelRival) RIVAL else YO),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
            )
        },
        text = { Text(quien, textAlign = TextAlign.Center) },
        modifier = Modifier.background(Color.Black),
    )
}
