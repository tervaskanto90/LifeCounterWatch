package io.github.tervaskanto90.lifecounter.pantallas

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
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
import io.github.tervaskanto90.lifecounter.Novedad
import io.github.tervaskanto90.lifecounter.R
import io.github.tervaskanto90.lifecounter.reglas.Configuracion

/** Elegir cuántos juegan y con cuánta vida arranca la partida. */
@Composable
internal fun PantallaInicio(
    ajustes: Ajustes,
    version: String,
    seActualizaSola: Boolean,
    novedad: Novedad?,
    alActualizar: () -> Unit,
    alVerPermiso: () -> Unit,
    alEmpezar: (Int) -> Unit,
    alPedirOtroNumero: () -> Unit,
    alVerAjustes: () -> Unit,
    alVerMazos: () -> Unit,
    alVerHistorial: (() -> Unit)?,
) {
    val lista = rememberTransformingLazyColumnState()
    PantallaRedonda(Modifier.background(Color.Black)) { lado ->
        ScreenScaffold(
            scrollState = lista,
            contentPadding = PaddingValues(start = lado * 0.06f, end = lado * 0.06f, top = lado * 0.055f, bottom = lado * 0.2f),
        ) { margen ->
            TransformingLazyColumn(
                state = lista,
                contentPadding = margen,
                verticalArrangement = Arrangement.spacedBy(lado * 0.03f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                item {
                    if (novedad == null) {
                        Titulo(version, seActualizaSola, lado, alVerPermiso)
                    } else {
                        VersionNueva(novedad, lado, alActualizar)
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(lado * 0.02f)) {
                        Formato(Configuracion.VIDA_COMMANDER, stringResource(R.string.commander), lado, alEmpezar)
                        Formato(Configuracion.VIDA_CLASICA, stringResource(R.string.clasica), lado, alEmpezar)
                    }
                }
                item { CuantosJuegan(ajustes, lado) }
                item { Opcion(stringResource(R.string.otro_numero), lado, alPedirOtroNumero) }
                // De a dos, el rival es el otro.
                if (ajustes.jugadores == 1) {
                    item {
                        val rivales = pluralStringResource(R.plurals.rivales, ajustes.rivales, ajustes.rivales)
                        Opcion(rivales, lado, ajustes::siguienteCantidadDeRivales, ColorPrincipal)
                    }
                }
                item { Opcion(stringResource(R.string.mazo_y_color, stringResource(ajustes.tema.nombre)), lado, alVerMazos, ColorPrincipal) }
                if (alVerHistorial != null) item { Opcion(stringResource(R.string.historial), lado, alVerHistorial) }
                item { Opcion(stringResource(R.string.ajustes), lado, alVerAjustes) }
            }
        }
    }
}

/** El nombre con la versión chiquita al lado o, si falta el permiso, el botón para actualizar sola. */
@Composable
private fun Titulo(version: String, seActualizaSola: Boolean, lado: Dp, alVerPermiso: () -> Unit) {
    val texto = if (seActualizaSola) {
        val nombre = stringResource(R.string.nombre_y_version, version)
        buildAnnotatedString {
            append(nombre)
            val desde = nombre.length - version.length
            addStyle(SpanStyle(Color.Gray, (lado * 0.065f).comoLetra(), FontWeight.Medium), desde, nombre.length)
        }
    } else {
        AnnotatedString(stringResource(R.string.actualizar_sola))
    }
    Text(
        text = texto,
        modifier = Modifier
            .then(if (seActualizaSola) Modifier else Modifier.boton(CircleShape, alVerPermiso))
            .padding(horizontal = lado * 0.05f, vertical = lado * 0.02f),
        color = if (seActualizaSola) Color.White else ColorPrincipal,
        fontSize = (lado * 0.105f).comoLetra(),
        fontWeight = FontWeight.Bold,
    )
}

/** Ocupa el lugar del nombre: se ve apenas se abre la app y no corre lo demás de lugar. */
@Composable
private fun VersionNueva(novedad: Novedad, lado: Dp, alActualizar: () -> Unit) {
    val instalando = novedad.estado == Novedad.Estado.Instalando
    Text(
        text = when (novedad.estado) {
            Novedad.Estado.Disponible -> stringResource(R.string.actualizar_a, novedad.version)
            Novedad.Estado.Instalando -> stringResource(R.string.actualizando)
            Novedad.Estado.Fallo -> stringResource(R.string.no_se_pudo)
        },
        // Más abajo y más angosto que el nombre, para que el borde redondo no le coma las puntas.
        modifier = Modifier
            .padding(top = lado * 0.03f)
            .then(if (instalando) Modifier else Modifier.boton(CircleShape, alActualizar).background(ColorPrincipal))
            .padding(horizontal = lado * 0.04f, vertical = lado * 0.022f),
        color = if (instalando) ColorPrincipal else Color.Black,
        fontSize = (lado * 0.075f).comoLetra(),
        fontWeight = FontWeight.Bold,
        maxLines = 1,
    )
}

@Composable
private fun RowScope.Formato(vida: Int, nombre: String, lado: Dp, alEmpezar: (Int) -> Unit) {
    val forma = RoundedCornerShape(lado * 0.12f)
    Box(
        modifier = Modifier
            .weight(1f)
            .height(lado * 0.34f)
            .boton(forma) { alEmpezar(vida) }
            .background(Brush.verticalGradient(listOf(FondoBoton, FondoBoton.copy(alpha = 0.45f))))
            .border(1.5.dp, ColorPrincipal.copy(alpha = 0.55f), forma),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = vida.toString(),
            modifier = Modifier.offset(y = lado * -0.05f),
            color = Color.White,
            fontSize = (lado * 0.22f).comoLetra(),
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = nombre,
            modifier = Modifier.offset(y = lado * 0.085f),
            color = ColorPrincipal,
            fontSize = (lado * 0.075f).comoLetra(),
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

/** El fondo del elegido se desliza de un lado al otro. */
@Composable
private fun CuantosJuegan(ajustes: Ajustes, lado: Dp) {
    val lugar by animateFloatAsState(
        targetValue = if (ajustes.jugadores == 1) -1f else 1f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 500f),
    )
    Box(
        Modifier
            .fillMaxWidth(0.88f)
            .height(48.dp)
            .padding(vertical = 3.dp)
            .clip(CircleShape)
            .background(Color(0xFF1E1E1E))
            .selectableGroup(),
    ) {
        Box(
            Modifier
                .fillMaxWidth(0.5f)
                .fillMaxHeight()
                .align(BiasAlignment(lugar, 0f))
                .clip(CircleShape)
                .background(ColorPrincipal),
        )
        Row(Modifier.fillMaxSize()) {
            for (cantidad in 1..2) Jugadores(cantidad, ajustes, lado)
        }
    }
}

@Composable
private fun RowScope.Jugadores(cantidad: Int, ajustes: Ajustes, lado: Dp) {
    val elegido = ajustes.jugadores == cantidad
    val color by animateColorAsState(if (elegido) Color.Black else Color.White)
    Text(
        text = pluralStringResource(R.plurals.jugadores, cantidad, cantidad),
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .selectable(
                selected = elegido,
                interactionSource = null,
                indication = null,
                role = Role.RadioButton,
            ) { ajustes.elegirJugadores(cantidad) }
            .wrapContentHeight(),
        color = color,
        fontSize = (lado * 0.08f).comoLetra(),
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center,
        maxLines = 1,
    )
}

@Composable
private fun Opcion(texto: String, lado: Dp, alTocar: () -> Unit, color: Color = Color.White) {
    Text(
        text = texto,
        modifier = Modifier
            .fillMaxWidth(0.85f)
            .boton(CircleShape, alTocar)
            .background(FondoBoton)
            .padding(vertical = lado * 0.05f),
        color = color,
        fontSize = (lado * 0.095f).comoLetra(),
        fontWeight = FontWeight.SemiBold,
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
