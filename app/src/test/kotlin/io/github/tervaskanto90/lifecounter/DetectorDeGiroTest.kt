package io.github.tervaskanto90.lifecounter

import kotlin.math.PI
import kotlin.math.sin
import org.junit.Assert.assertEquals
import org.junit.Test

class DetectorDeGiroTest {
    private var ahora = 0L

    /** Mide cada 20 ms, como el reloj. Devuelve cuántos giros reconoció. */
    private fun DetectorDeGiro.durante(ms: Int, velocidad: (Int) -> Float): Int =
        (0 until ms step 20).count { t ->
            ahora += 20
            medir(velocidad(t), ahora)
        }

    private fun DetectorDeGiro.quieto(ms: Int = 400) = durante(ms) { if (it % 40 == 0) 0.4f else -0.4f }

    /** Una ida y vuelta completa en [ms], que llega a [pico]. */
    private fun DetectorDeGiro.giro(pico: Float, ms: Int = 400) = durante(ms) { pico * sin(2 * PI * it / ms).toFloat() }

    private fun detector(sensibilidad: Sensibilidad = Sensibilidad.Media) = DetectorDeGiro(sensibilidad.umbral)

    @Test
    fun `reconoce una ida y vuelta para cualquiera de los dos lados`() {
        for (pico in listOf(9f, -9f)) with(detector()) {
            assertEquals(1, quieto() + giro(pico) + quieto())
        }
    }

    @Test
    fun `barajar no cuenta, porque no hay pausa`() = with(detector()) {
        assertEquals(0, quieto() + durante(5000) { 9f * sin(2 * PI * it / 350).toFloat() } + quieto())
    }

    @Test
    fun `mirar el reloj o robar una carta no cuenta, porque no vuelve enseguida`() = with(detector()) {
        val ida = { t: Int -> 9f * sin(PI * t / 300).toFloat() }
        assertEquals(0, quieto() + durante(300, ida) + quieto(1000) + durante(300) { -ida(it) } + quieto())
    }

    @Test
    fun `un movimiento lento no cuenta`() = with(detector(Sensibilidad.Alta)) {
        assertEquals(0, quieto() + giro(5f, ms = 1600) + quieto())
    }

    @Test
    fun `sin quietud antes no cuenta`() = with(detector()) {
        assertEquals(0, quieto() + durante(1000) { 2f } + giro(9f) + quieto())
    }

    @Test
    fun `dos giros pegados cuentan una vez, y despues de la pausa vuelve a contar`() = with(detector()) {
        assertEquals(1, quieto() + giro(9f) + quieto() + giro(9f) + quieto())
        assertEquals(1, quieto(1200) + giro(9f) + quieto())
    }

    @Test
    fun `la sensibilidad cambia la fuerza que hace falta`() {
        val reconocidos = Sensibilidad.entries.map { with(detector(it)) { quieto() + giro(6f) + quieto() } }
        assertEquals(listOf(0, 1, 1), reconocidos)
        assertEquals(1, with(detector(Sensibilidad.Alta)) { quieto() + giro(4f) + quieto() })
    }
}
