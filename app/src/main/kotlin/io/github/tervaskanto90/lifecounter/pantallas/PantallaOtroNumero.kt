package io.github.tervaskanto90.lifecounter.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.wear.compose.material3.Text
import io.github.tervaskanto90.lifecounter.R
import io.github.tervaskanto90.lifecounter.Vibracion
import io.github.tervaskanto90.lifecounter.corona
import io.github.tervaskanto90.lifecounter.reglas.Configuracion

/** Elegir una vida inicial cualquiera, con los mismos gestos que en la partida. */
@Composable
internal fun PantallaOtroNumero(vibracion: Vibracion, alEmpezar: (Int) -> Unit) {
    var numero by rememberSaveable { mutableIntStateOf(30) }
    val cambiar = { puntos: Int ->
        val nuevo = (numero + puntos).coerceIn(Configuracion.VIDA_INICIAL_POSIBLE)
        if (nuevo != numero) vibracion.tic()
        numero = nuevo
    }
    PantallaRedonda(Modifier.background(Color.Black).corona(cambiar)) { lado ->
        ZonasMasMenos(cambiar)
        Signos(lado, ColorPrincipal)
        Numero(numero, lado * 0.46f, Modifier.align(Alignment.Center))
        Text(
            text = stringResource(R.string.vida_inicial),
            modifier = Modifier.align(Alignment.TopCenter).padding(top = lado * 0.14f),
            color = Color.White,
            fontSize = (lado * 0.08f).comoLetra(),
        )
        Text(
            text = stringResource(R.string.empezar),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = lado * 0.08f)
                .clip(CircleShape)
                .background(ColorPrincipal)
                .clickable(role = Role.Button) { alEmpezar(numero) }
                .padding(horizontal = lado * 0.07f, vertical = lado * 0.045f),
            color = Color.Black,
            fontSize = (lado * 0.09f).comoLetra(),
            fontWeight = FontWeight.Bold,
        )
    }
}
