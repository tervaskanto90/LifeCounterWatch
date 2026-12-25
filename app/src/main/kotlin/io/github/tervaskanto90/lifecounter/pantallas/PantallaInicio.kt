package io.github.tervaskanto90.lifecounter.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.wear.compose.material3.AlertDialogContent
import androidx.wear.compose.material3.AlertDialogDefaults
import androidx.wear.compose.material3.Text
import io.github.tervaskanto90.lifecounter.R
import io.github.tervaskanto90.lifecounter.reglas.Configuracion

/** Elegir con cuánta vida arranca la partida. */
@Composable
internal fun PantallaInicio(
    version: String,
    seActualizaSola: Boolean,
    alVerPermiso: () -> Unit,
    alEmpezar: (Int) -> Unit,
    alPedirOtroNumero: () -> Unit,
) {
    PantallaRedonda(Modifier.background(Color.Black)) { lado ->
        val arriba = Modifier.align(Alignment.TopCenter).padding(top = lado * 0.07f)
        if (seActualizaSola) {
            Text(
                text = stringResource(R.string.nombre_y_version, version),
                modifier = arriba.padding(vertical = lado * 0.06f),
                color = ColorJugador1,
                fontSize = (lado * 0.08f).comoLetra(),
            )
        } else {
            Text(
                text = stringResource(R.string.actualizar_sola),
                modifier = arriba
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = alVerPermiso)
                    .padding(horizontal = lado * 0.05f, vertical = lado * 0.06f),
                color = ColorJugador1,
                fontSize = (lado * 0.08f).comoLetra(),
            )
        }
        Row(
            modifier = Modifier.align(Alignment.Center),
            horizontalArrangement = Arrangement.spacedBy(lado * 0.02f),
        ) {
            Formato(Configuracion.VIDA_COMMANDER, stringResource(R.string.commander), lado, alEmpezar)
            Formato(Configuracion.VIDA_CLASICA, stringResource(R.string.clasica), lado, alEmpezar)
        }
        Text(
            text = stringResource(R.string.otro_numero),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = lado * 0.05f)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = alPedirOtroNumero)
                .padding(horizontal = lado * 0.06f, vertical = lado * 0.06f),
            color = Color.White,
            fontSize = (lado * 0.08f).comoLetra(),
        )
    }
}

@Composable
private fun Formato(vida: Int, nombre: String, lado: Dp, alEmpezar: (Int) -> Unit) {
    Column(
        modifier = Modifier
            .size(width = lado * 0.43f, height = lado * 0.36f)
            .clip(RoundedCornerShape(lado * 0.12f))
            .background(FondoBoton)
            .clickable(role = Role.Button) { alEmpezar(vida) },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = vida.toString(),
            color = Color.White,
            fontSize = (lado * 0.18f).comoLetra(),
            fontWeight = FontWeight.Bold,
        )
        Text(text = nombre, color = Color.White, fontSize = (lado * 0.058f).comoLetra(), maxLines = 1)
    }
}

/** El reloj no tiene una pantalla para dar este permiso, así que se explica dónde se da. */
@Composable
internal fun PantallaPermiso(alVolver: () -> Unit) {
    AlertDialogContent(
        edgeButton = { AlertDialogDefaults.EdgeButton(onClick = alVolver) },
        title = { Text(stringResource(R.string.actualizar_sola)) },
        text = { Text(stringResource(R.string.como_dar_permiso), textAlign = TextAlign.Center) },
        modifier = Modifier.background(Color.Black),
    )
}
