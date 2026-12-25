package io.github.tervaskanto90.lifecounter

import org.junit.Assert.assertEquals
import org.junit.Test

class MedidorDeCoronaTest {
    private val medidor = MedidorDeCorona(pixelesPorPunto = 48f, olvidoMs = 500)

    @Test
    fun `junta giros chicos hasta llegar a un punto`() {
        assertEquals(listOf(0, 0, 1, 0, 0, 1), List(6) { medidor.girar(16f, it * 10L) })
    }

    @Test
    fun `un giro grande vale varios puntos y guarda lo que sobra`() {
        assertEquals(2, medidor.girar(120f, 0))
        assertEquals(1, medidor.girar(24f, 10))
    }

    @Test
    fun `para el otro lado resta`() {
        assertEquals(-2, medidor.girar(-100f, 0))
    }

    @Test
    fun `al cambiar de sentido no arrastra lo anterior`() {
        medidor.girar(40f, 0)
        assertEquals(0, medidor.girar(-40f, 10))
        assertEquals(-1, medidor.girar(-8f, 20))
    }

    @Test
    fun `despues de un rato quieta arranca de cero`() {
        medidor.girar(40f, 0)
        assertEquals(0, medidor.girar(40f, 1000))
    }
}
