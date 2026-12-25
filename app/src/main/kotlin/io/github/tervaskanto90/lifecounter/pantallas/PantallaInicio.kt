package io.github.tervaskanto90.lifecounter.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.AlertDialogContent
import androidx.wear.compose.material3.AlertDialogDefaults
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import io.github.tervaskanto90.lifecounter.Ajustes
import io.github.tervaskanto90.lifecounter.R
import io.github.tervaskanto90.lifecounter.reglas.Configuracion

/** Elegir cuántos juegan y con cuánta vida arranca la partida. */
@Composable
internal fun PantallaInicio(
    ajustes: Ajustes,
    version: String,
    seActualizaSola: Boolean,
    alVerPermiso: () -> Unit,
    alEmpezar: (Int) -> Unit,
    alPedirOtroNumero: () -> Unit,
    alVerAjustes: () -> Unit,
) {
    val lista = rememberTransformingLazyColumnState()
    PantallaRedonda(Modifier.background(Color.Black)) { lado ->
        ScreenScaffold(
            scrollState = lista,
            contentPadding = PaddingValues(start = lado * 0.06f, end = lado * 0.06f, top = lado * 0.08f, bottom = lado * 0.2f),
        ) { margen ->
            TransformingLazyColumn(
                state = lista,
                contentPadding = margen,
                verticalArrangement = Arrangement.spacedBy(lado * 0.03f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                item { Titulo(version, seActualizaSola, lado, alVerPermiso) }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(lado * 0.02f)) {
                        Formato(Configuracion.VIDA_COMMANDER, stringResource(R.string.commander), lado, alEmpezar)
                        Formato(Configuracion.VIDA_CLASICA, stringResource(R.string.clasica), lado, alEmpezar)
                    }
                }
                item {
                    Row(
                        Modifier
                            .fillMaxWidth(0.9f)
                            .height(48.dp)
                            .padding(vertical = 3.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1E1E1E))
                            .selectableGroup(),
                    ) {
                        for (cantidad in 1..2) Jugadores(cantidad, ajustes, lado)
                    }
                }
                item { Opcion(stringResource(R.string.otro_numero), lado, alPedirOtroNumero) }
                item { Opcion(stringResource(R.string.ajustes), lado, alVerAjustes) }
            }
        }
    }
}

@Composable
private fun Titulo(version: String, seActualizaSola: Boolean, lado: Dp, alVerPermiso: () -> Unit) {
    Text(
        text = if (seActualizaSola) stringResource(R.string.nombre_y_version, version) else stringResource(R.string.actualizar_sola),
        modifier = Modifier
            .clip(CircleShape)
            .then(if (seActualizaSola) Modifier else Modifier.clickable(role = Role.Button, onClick = alVerPermiso))
            .padding(horizontal = lado * 0.05f, vertical = lado * 0.03f),
        color = ColorPrincipal,
        fontSize = (lado * 0.075f).comoLetra(),
    )
}

@Composable
private fun RowScope.Formato(vida: Int, nombre: String, lado: Dp, alEmpezar: (Int) -> Unit) {
    Column(
        modifier = Modifier
            .weight(1f)
            .height(lado * 0.34f)
            .clip(RoundedCornerShape(lado * 0.12f))
            .background(FondoBoton)
            .clickable(role = Role.Button) { alEmpezar(vida) },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = vida.toString(),
            color = Color.White,
            fontSize = (lado * 0.17f).comoLetra(),
            fontWeight = FontWeight.Bold,
        )
        Text(text = nombre, color = Color.White, fontSize = (lado * 0.058f).comoLetra(), maxLines = 1)
    }
}

@Composable
private fun RowScope.Jugadores(cantidad: Int, ajustes: Ajustes, lado: Dp) {
    val elegido = ajustes.jugadores == cantidad
    Text(
        text = pluralStringResource(R.plurals.jugadores, cantidad, cantidad),
        modifier = Modifier
            .weight(1f)
            .align(Alignment.CenterVertically)
            .clip(CircleShape)
            .background(if (elegido) ColorPrincipal else Color.Transparent)
            .selectable(selected = elegido, role = Role.RadioButton) { ajustes.elegirJugadores(cantidad) }
            .padding(vertical = 12.dp),
        color = if (elegido) Color.Black else Color.White,
        fontSize = (lado * 0.062f).comoLetra(),
        fontWeight = if (elegido) FontWeight.Bold else FontWeight.Normal,
        textAlign = TextAlign.Center,
        maxLines = 1,
    )
}

@Composable
internal fun Opcion(texto: String, lado: Dp, alTocar: () -> Unit) {
    Text(
        text = texto,
        modifier = Modifier
            .fillMaxWidth(0.85f)
            .clip(CircleShape)
            .background(FondoBoton)
            .clickable(role = Role.Button, onClick = alTocar)
            .padding(vertical = lado * 0.06f),
        color = Color.White,
        fontSize = (lado * 0.075f).comoLetra(),
        textAlign = TextAlign.Center,
    )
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
