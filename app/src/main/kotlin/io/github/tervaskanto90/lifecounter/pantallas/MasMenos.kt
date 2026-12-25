package io.github.tervaskanto90.lifecounter.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.wear.compose.material3.Text
import io.github.tervaskanto90.lifecounter.corona

/**
 * Un número que se cambia girando la corona o tocando: la mitad izquierda resta y la derecha suma.
 * [encima] va arriba de las zonas de toque, para los botones.
 */
@Composable
internal fun MasMenos(
    numero: Int,
    textoRestar: String,
    textoSumar: String,
    alCambiar: (Int) -> Unit,
    modifier: Modifier = Modifier,
    encima: @Composable BoxScope.(lado: Dp) -> Unit,
) {
    PantallaRedonda(modifier.background(Color.Black).corona(alCambiar)) { lado ->
        Row(Modifier.fillMaxSize()) {
            Zona(textoRestar) { alCambiar(-1) }
            Zona(textoSumar) { alCambiar(1) }
        }
        Signo("−", lado, Alignment.CenterStart)
        Signo("+", lado, Alignment.CenterEnd)
        NumeroGrande(numero, lado, Modifier.align(Alignment.Center))
        encima(lado)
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
private fun BoxScope.Signo(signo: String, lado: Dp, lugar: Alignment) {
    Text(
        text = signo,
        modifier = Modifier.align(lugar).padding(horizontal = lado * 0.06f).clearAndSetSemantics {},
        color = ColorJugador1,
        fontSize = (lado * 0.15f).comoLetra(),
    )
}
