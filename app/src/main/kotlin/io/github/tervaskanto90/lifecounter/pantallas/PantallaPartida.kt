package io.github.tervaskanto90.lifecounter.pantallas

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.IconButton
import androidx.wear.compose.material3.IconButtonDefaults
import androidx.wear.compose.material3.Text
import io.github.tervaskanto90.lifecounter.R

@Composable
internal fun PantallaPartida(
    vida: Int,
    acumulado: Int,
    puedeDeshacer: Boolean,
    alCambiar: (Int) -> Unit,
    alDeshacer: () -> Unit,
    alVerHistorial: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MasMenos(
        numero = vida,
        textoRestar = stringResource(R.string.restar),
        textoSumar = stringResource(R.string.sumar),
        alCambiar = alCambiar,
        modifier = modifier,
    ) { lado ->
        if (acumulado != 0) {
            Text(
                text = numeroConSigno(acumulado),
                modifier = Modifier.align(Alignment.TopCenter).padding(top = lado * 0.09f),
                color = ColorJugador1,
                fontSize = (lado * 0.15f).comoLetra(),
                fontWeight = FontWeight.Bold,
                style = cifras(),
            )
        }
        Row(Modifier.align(Alignment.BottomCenter).padding(bottom = lado * 0.06f)) {
            // Siempre recibe el toque: si no, tocarlo sin nada para deshacer cambiaría la vida.
            Boton(R.drawable.icono_deshacer, stringResource(R.string.deshacer), alDeshacer, apagado = !puedeDeshacer)
            Boton(R.drawable.icono_historial, stringResource(R.string.historial), alVerHistorial)
        }
    }
}

@Composable
private fun Boton(icono: Int, descripcion: String, alTocar: () -> Unit, apagado: Boolean = false) {
    IconButton(
        onClick = alTocar,
        modifier = Modifier.size(48.dp),
        colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White),
    ) {
        Icon(
            painter = painterResource(icono),
            contentDescription = descripcion,
            modifier = Modifier.size(26.dp).alpha(if (apagado) 0.3f else 1f),
        )
    }
}
