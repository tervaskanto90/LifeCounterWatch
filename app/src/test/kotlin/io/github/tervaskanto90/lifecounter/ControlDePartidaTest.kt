package io.github.tervaskanto90.lifecounter

import io.github.tervaskanto90.lifecounter.reglas.Configuracion
import io.github.tervaskanto90.lifecounter.reglas.Partida
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ControlDePartidaTest {
    private val almacen = AlmacenEnMemoria()

    private fun TestScope.control() = ControlDePartida(almacen, this, espera = 1500.milliseconds)

    @Test
    fun `los puntos se acumulan y se confirman juntos al dejar de tocar`() = runTest {
        val control = control().apply { empezar(40) }
        repeat(7) {
            control.cambiar(-1)
            advanceTimeBy(1000)
        }
        assertEquals(-7, control.acumulado)
        assertEquals(33, control.vida)
        assertEquals("todavía sin confirmar", 40, almacen.guardada?.vida(0))

        advanceTimeBy(501)
        assertEquals(0, control.acumulado)
        assertEquals(33, control.vida)
        assertEquals(listOf(-7), almacen.guardada?.historial?.map { it.cantidad })
    }

    @Test
    fun `deshacer a mitad de un cambio lo descarta sin tocar lo anterior`() = runTest {
        val control = control().apply { empezar(40); cambiar(-3); confirmar(); cambiar(-5) }
        control.deshacer()
        assertEquals(37, control.vida)
        control.deshacer()
        assertEquals(40, control.vida)
        assertFalse(control.puedeDeshacer)
        advanceTimeBy(5000)
        assertEquals(40, control.vida)
    }

    @Test
    fun `ir y volver al mismo numero no deja un cambio`() = runTest {
        val control = control().apply { empezar(40); cambiar(3); cambiar(-3); confirmar() }
        assertFalse(control.puedeDeshacer)
    }

    @Test
    fun `sigue donde estaba al volver a abrir`() = runTest {
        control().apply { empezar(40); cambiar(-7); confirmar() }
        val reabierta = control()
        assertEquals(33, reabierta.vida)
        assertTrue(reabierta.puedeDeshacer)
    }

    @Test
    fun `terminar borra la partida y lo que estaba a medio cargar`() = runTest {
        val control = control().apply { empezar(40); cambiar(-7); terminar() }
        advanceTimeBy(5000)
        assertNull(control.partida)
        assertNull(almacen.guardada)
    }

    @Test
    fun `en el limite avisa que no hubo cambio`() = runTest {
        almacen.guardada = Partida(Configuracion(999))
        val control = control()
        assertFalse(control.cambiar(1))
        assertTrue(control.cambiar(-1))
        assertEquals(998, control.vida)
        control.confirmar()
    }
}
