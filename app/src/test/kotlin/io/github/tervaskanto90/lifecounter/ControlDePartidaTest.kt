package io.github.tervaskanto90.lifecounter

import io.github.tervaskanto90.lifecounter.reglas.Configuracion
import io.github.tervaskanto90.lifecounter.reglas.Contador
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
        val control = control().apply { empezar(Configuracion(40)) }
        repeat(7) {
            control.cambiar(-1)
            advanceTimeBy(1000)
        }
        assertEquals(-7, control.acumulado)
        assertEquals(33, control.partida?.vida(0))
        assertEquals("todavía sin confirmar", 40, almacen.guardada?.vida(0))

        advanceTimeBy(501)
        assertEquals(0, control.acumulado)
        assertEquals(33, control.partida?.vida(0))
        assertEquals(listOf(-7), almacen.guardada?.historial?.map { it.cantidad })
    }

    @Test
    fun `deshacer a mitad de un cambio lo descarta sin tocar lo anterior`() = runTest {
        val control = control().apply { empezar(Configuracion(40)); cambiar(-3); confirmar(); cambiar(-5) }
        control.deshacer()
        assertEquals(37, control.partida?.vida(0))
        control.deshacer()
        assertEquals(40, control.partida?.vida(0))
        assertFalse(control.partida!!.puedeDeshacer)
        advanceTimeBy(5000)
        assertEquals(40, control.partida?.vida(0))
    }

    @Test
    fun `ir y volver al mismo numero no deja un cambio`() = runTest {
        val control = control().apply { empezar(Configuracion(40)); cambiar(3); cambiar(-3); confirmar() }
        assertFalse(control.partida!!.puedeDeshacer)
    }

    @Test
    fun `sigue donde estaba al volver a abrir`() = runTest {
        control().apply { empezar(Configuracion(40)); cambiar(-7); confirmar() }
        val reabierta = control()
        assertEquals(33, reabierta.partida?.vida(0))
        assertTrue(reabierta.partida!!.puedeDeshacer)
    }

    @Test
    fun `terminar borra la partida y lo que estaba a medio cargar`() = runTest {
        val control = control().apply { empezar(Configuracion(40)); cambiar(-7); terminar() }
        advanceTimeBy(5000)
        assertNull(control.partida)
        assertNull(almacen.guardada)
    }

    @Test
    fun `en el limite avisa que no hubo cambio`() = runTest {
        almacen.guardada = Partida(Configuracion(999))
        val control = control()
        assertEquals(Efecto.Ninguno, control.cambiar(1))
        assertEquals(Efecto.Punto, control.cambiar(-1))
        assertEquals(998, control.partida?.vida(0))
        control.confirmar()
    }

    @Test
    fun `al pasar al otro jugador se confirma lo del primero`() = runTest {
        val control = control().apply { empezar(Configuracion.para(40, jugadores = 2)) }
        control.cambiar(-3)
        control.elegir(jugador = 1)
        assertEquals(0, control.acumulado)
        assertEquals(37, almacen.guardada?.vida(0))
        control.cambiar(-5)
        control.confirmar()
        assertEquals(listOf(37, 35), listOf(0, 1).map { almacen.guardada!!.vida(it) })
    }

    @Test
    fun `avisa una sola vez al llegar a cero`() = runTest {
        val control = control().apply { empezar(Configuracion(3)) }
        assertEquals(
            listOf(Efecto.Punto, Efecto.Punto, Efecto.Aviso, Efecto.Punto),
            List(4) { control.cambiar(-1) },
        )
        control.confirmar()
    }

    @Test
    fun `una partida nueva arranca con mi vida elegida`() = runTest {
        val control = control().apply { empezar(Configuracion.para(40, jugadores = 2)) }
        control.elegir(jugador = 1, contador = Contador.Veneno)
        control.empezar(Configuracion(20))
        assertEquals(0 to Contador.Vida, control.jugador to control.contador)
    }

    @Test
    fun `de a dos sortea quien empieza y deja de decirlo con el primer cambio`() = runTest {
        for (aQuien in 0..1) {
            val control = ControlDePartida(almacen, this, azar = AzarFijo(aQuien))
            control.empezar(Configuracion.para(40, jugadores = 2))
            assertEquals(aQuien, control.sorteado)
            assertTrue(control.diceQuienEmpieza)
            control.elegir(jugador = 1)
            assertTrue("elegir un lado no es un cambio", control.diceQuienEmpieza)
            control.cambiar(-1)
            assertFalse(control.diceQuienEmpieza)
            control.confirmar()
            assertFalse(control.diceQuienEmpieza)
        }
    }

    @Test
    fun `con uno solo no se sortea`() = runTest {
        val control = control().apply { empezar(Configuracion.para(40, jugadores = 2)) }
        control.empezar(Configuracion.para(40, jugadores = 1))
        assertNull(control.sorteado)
        assertFalse(control.diceQuienEmpieza)
    }
}
