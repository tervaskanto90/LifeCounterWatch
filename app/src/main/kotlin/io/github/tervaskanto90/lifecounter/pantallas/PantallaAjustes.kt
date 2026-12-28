package io.github.tervaskanto90.lifecounter.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SwitchButton
import androidx.wear.compose.material3.Text
import io.github.tervaskanto90.lifecounter.Ajustes
import io.github.tervaskanto90.lifecounter.AlGirarLaMuneca
import io.github.tervaskanto90.lifecounter.Giroscopio
import io.github.tervaskanto90.lifecounter.R
import io.github.tervaskanto90.lifecounter.Sensibilidad
import io.github.tervaskanto90.lifecounter.Vibracion
import kotlinx.coroutines.delay

/** El gesto de girar la muñeca, que se prueba ahí mismo, y el dictado. */
@Composable
internal fun PantallaAjustes(ajustes: Ajustes, giroscopio: Giroscopio, vibracion: Vibracion) {
    var giros by remember { mutableIntStateOf(0) }
    var detectado by remember { mutableStateOf(false) }
    AlGirarLaMuneca(ajustes, giroscopio) {
        vibracion.tic()
        giros++
    }
    LaunchedEffect(giros) {
        if (giros == 0) return@LaunchedEffect
        detectado = true
        delay(1500)
        detectado = false
    }

    val lista = rememberTransformingLazyColumnState()
    ScreenScaffold(scrollState = lista, modifier = Modifier.background(Color.Black)) { margen ->
        TransformingLazyColumn(state = lista, contentPadding = margen) {
            item {
                Text(
                    text = stringResource(R.string.gesto_experimental),
                    modifier = Modifier.fillMaxWidth(),
                    color = ColorPrincipal,
                    fontSize = 17.sp,
                    textAlign = TextAlign.Center,
                )
            }
            item {
                SwitchButton(
                    checked = ajustes.gestos,
                    onCheckedChange = ajustes::usarGestos,
                    modifier = Modifier.fillMaxWidth(),
                    secondaryLabel = { Text(stringResource(R.string.pasa_de_contador)) },
                ) {
                    Text(stringResource(R.string.girar_la_muneca))
                }
            }
            if (ajustes.gestos) {
                item {
                    val opciones = Sensibilidad.entries
                    Button(
                        onClick = {
                            ajustes.elegirSensibilidad(opciones[(ajustes.sensibilidad.ordinal + 1) % opciones.size])
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FondoBoton,
                            contentColor = Color.White,
                            secondaryContentColor = ColorPrincipal,
                        ),
                        secondaryLabel = { Text(stringResource(ajustes.sensibilidad.nombre)) },
                    ) {
                        Text(stringResource(R.string.sensibilidad))
                    }
                }
                item {
                    Text(
                        text = stringResource(if (detectado) R.string.giro_detectado else R.string.proba_el_giro),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                        color = if (detectado) ColorPrincipal else Color.LightGray,
                        fontSize = 17.sp,
                        fontWeight = if (detectado) FontWeight.Bold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            item {
                SwitchButton(
                    checked = ajustes.dictado,
                    onCheckedChange = ajustes::usarDictado,
                    modifier = Modifier.fillMaxWidth(),
                    secondaryLabel = { Text(stringResource(R.string.audio_a_google), maxLines = 3) },
                ) {
                    Text(stringResource(R.string.dictar))
                }
            }
            item {
                Button(
                    onClick = { vibracion.contar(VIDA_DE_PRUEBA) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FondoBoton,
                        contentColor = Color.White,
                        secondaryContentColor = ColorPrincipal,
                    ),
                    secondaryLabel = { Text(stringResource(R.string.probar_sentir, VIDA_DE_PRUEBA)) },
                ) {
                    Text(stringResource(R.string.sentir_la_vida))
                }
            }
            item {
                Text(
                    text = stringResource(R.string.como_sentir_la_vida),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                    color = Color.LightGray,
                    fontSize = 17.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** Dos largas y tres cortas. */
private const val VIDA_DE_PRUEBA = 23

private val Sensibilidad.nombre: Int
    get() = when (this) {
        Sensibilidad.Baja -> R.string.sensibilidad_baja
        Sensibilidad.Media -> R.string.sensibilidad_media
        Sensibilidad.Alta -> R.string.sensibilidad_alta
    }
