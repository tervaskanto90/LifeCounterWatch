package io.github.tervaskanto90.lifecounter

import androidx.compose.foundation.focusable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.wear.compose.foundation.requestFocusOnHierarchyActive
import kotlin.math.sign

/**
 * Convierte el giro de la corona, que llega en píxeles, en puntos enteros. Lo que sobra queda para
 * el próximo giro, salvo que cambie el sentido o pase un rato: así no aparece un punto de la nada.
 */
class MedidorDeCorona(
    private val pixelesPorPunto: Float = PIXELES_POR_PUNTO,
    private val olvidoMs: Long = 500,
) {
    private var resto = 0f
    private var ultimo = 0L

    fun girar(pixeles: Float, momentoMs: Long): Int {
        if (momentoMs - ultimo > olvidoMs || sign(pixeles) != sign(resto)) resto = 0f
        ultimo = momentoMs
        resto += pixeles
        val puntos = (resto / pixelesPorPunto).toInt()
        resto -= puntos * pixelesPorPunto
        return puntos
    }

    companion object {
        /** Cada cuánto giro vale un punto. Más grande = corona más lenta. */
        const val PIXELES_POR_PUNTO = 48f
    }
}

/** Avisa cuántos puntos se giró la corona. Usarlo una sola vez por pantalla. */
@Composable
fun Modifier.corona(alGirar: (Int) -> Unit): Modifier {
    val medidor = remember { MedidorDeCorona() }
    val accion by rememberUpdatedState(alGirar)
    return this
        .onRotaryScrollEvent { evento ->
            val puntos = medidor.girar(evento.verticalScrollPixels, evento.uptimeMillis)
            if (puntos != 0) accion(puntos)
            true
        }
        .requestFocusOnHierarchyActive()
        .focusable()
}
