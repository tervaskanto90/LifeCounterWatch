package io.github.tervaskanto90.lifecounter

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.tervaskanto90.lifecounter.reglas.Configuracion
import io.github.tervaskanto90.lifecounter.reglas.Contador
import io.github.tervaskanto90.lifecounter.reglas.Partida
import kotlin.random.Random
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Qué pasó al cargar puntos, para saber cómo vibrar. */
enum class Efecto { Ninguno, Punto, Aviso }

/**
 * La partida en curso y el cambio que se está cargando. Los puntos se acumulan mientras se gira la
 * corona o se toca, y se confirman juntos después de [espera] sin tocar nada.
 */
class ControlDePartida(
    private val almacen: Almacen,
    private val alcance: CoroutineScope,
    private val espera: Duration = 1500.milliseconds,
    private val azar: Random = Random.Default,
    private val ahora: () -> Long = System::currentTimeMillis,
) {
    /** Lo confirmado hasta ahora. null cuando todavía no empezó ninguna. */
    private var confirmada: Partida? by mutableStateOf(almacen.leer())

    /** Qué se está cambiando: de quién y cuál de sus contadores. */
    var jugador: Int by mutableIntStateOf(YO)
        private set
    var contador: Contador by mutableStateOf(Contador.Vida)
        private set

    var acumulado: Int by mutableIntStateOf(0)
        private set

    /** Lo que se muestra: ya incluye el cambio que se está cargando. */
    val partida: Partida? by derivedStateOf { confirmada?.cambiar(jugador, contador, acumulado) }

    /** A quién le tocó empezar. Con uno solo en el reloj no se sortea. No se guarda. */
    var sorteado: Int? by mutableStateOf(null)
        private set

    /** Solo se dice hasta el primer cambio. */
    val diceQuienEmpieza: Boolean get() = sorteado != null && partida?.eventos?.isEmpty() == true

    private var confirmacion: Job? = null

    fun empezar(configuracion: Configuracion) {
        reemplazar(Partida(configuracion, empezo = ahora()))
        if (configuracion.jugadores > 1) sorteado = azar.nextInt(configuracion.jugadores)
    }

    fun terminar() = reemplazar(null)

    /** Cambia de lado o de contador. Lo que se estaba cargando en el anterior queda confirmado. */
    fun elegir(jugador: Int = this.jugador, contador: Contador = this.contador) {
        if (jugador == this.jugador && contador == this.contador) return
        confirmar()
        this.jugador = jugador
        this.contador = contador
    }

    fun cambiar(puntos: Int): Efecto {
        val base = confirmada ?: return Efecto.Ninguno
        val anterior = acumulado
        val avisosAntes = partida?.avisos(jugador).orEmpty()
        acumulado = base.recortar(jugador, contador, acumulado + puntos)
        confirmacion?.cancel()
        confirmacion = alcance.launch {
            delay(espera)
            confirmar()
        }
        val avisos = partida?.avisos(jugador).orEmpty()
        return when {
            acumulado == anterior -> Efecto.Ninguno
            avisosAntes.containsAll(avisos) -> Efecto.Punto
            else -> Efecto.Aviso
        }
    }

    /** Un cambio que ya viene confirmado, como el dictado. No mueve lo que está elegido. */
    fun aplicar(jugador: Int, contador: Contador, cantidad: Int): Efecto {
        confirmar()
        val antes = confirmada ?: return Efecto.Ninguno
        val puntos = antes.recortar(jugador, contador, cantidad)
        if (puntos == 0) return Efecto.Ninguno
        val despues = antes.cambiar(jugador, contador, puntos)
        guardar(despues)
        return if (antes.avisos(jugador).containsAll(despues.avisos(jugador))) Efecto.Punto else Efecto.Aviso
    }

    /** Pasa lo acumulado a la partida, sin esperar. */
    fun confirmar() {
        confirmacion?.cancel()
        val puntos = acumulado
        acumulado = 0
        if (puntos != 0) confirmada?.let { guardar(it.cambiar(jugador, contador, puntos)) }
    }

    /** Si hay un cambio a medio cargar, lo descarta. Si no, anula el último confirmado. */
    fun deshacer() {
        confirmacion?.cancel()
        if (acumulado != 0) {
            acumulado = 0
        } else {
            confirmada?.let { guardar(it.deshacer()) }
        }
    }

    private fun reemplazar(nueva: Partida?) {
        confirmacion?.cancel()
        acumulado = 0
        sorteado = null
        jugador = YO
        contador = Contador.Vida
        guardar(nueva)
    }

    private fun guardar(nueva: Partida?) {
        confirmada = nueva
        almacen.guardar(nueva)
    }

    companion object {
        const val YO = 0
        const val RIVAL = 1
    }
}
