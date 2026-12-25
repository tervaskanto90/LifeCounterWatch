package io.github.tervaskanto90.lifecounter.pantallas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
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

/** El número principal: más chico si tiene tres cifras, para que no llegue al borde. */
@Composable
internal fun Numero(
    numero: Int,
    alto: Dp,
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    grosor: FontWeight = FontWeight.Bold,
) {
    val texto = numero.comoTexto()
    Text(
        text = texto,
        modifier = modifier,
        color = color,
        fontSize = (if (texto.length <= 2) alto else alto * 0.74f).comoLetra(),
        fontWeight = grosor,
        maxLines = 1,
        style = cifras(),
    )
}

/** Dos zonas grandes de toque que ocupan todo el lugar: la izquierda resta y la derecha suma. */
@Composable
internal fun ZonasMasMenos(alCambiar: (Int) -> Unit) {
    Row(Modifier.fillMaxSize()) {
        Zona(stringResource(R.string.restar)) { alCambiar(-1) }
        Zona(stringResource(R.string.sumar)) { alCambiar(1) }
    }
}

@Composable
private fun RowScope.Zona(descripcion: String, alTocar: () -> Unit) {
    Box(
        Modifier
            .weight(1f)
            .fillMaxHeight()
            .semantics { contentDescription = descripcion }
            .clickable(role = Role.Button, onClick = alTocar),
    )
}

@Composable
internal fun BoxScope.Signos(lado: Dp, color: Color, margen: Dp = lado * 0.06f) {
    for ((signo, lugar) in listOf("−" to Alignment.CenterStart, "+" to Alignment.CenterEnd)) {
        Text(
            text = signo,
            modifier = Modifier.align(lugar).padding(horizontal = margen).clearAndSetSemantics {},
            color = color,
            fontSize = (lado * 0.15f).comoLetra(),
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

/** Siempre recibe el toque: si no, tocarlo sin nada para deshacer cambiaría la vida. */
@Composable
internal fun BotonDeshacer(puedeDeshacer: Boolean, alDeshacer: () -> Unit) =
    Boton(R.drawable.icono_deshacer, stringResource(R.string.deshacer), alDeshacer, apagado = !puedeDeshacer)

@Composable
internal fun BotonMenu(alVerMenu: () -> Unit) =
    Boton(R.drawable.icono_historial, stringResource(R.string.menu), alVerMenu)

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
