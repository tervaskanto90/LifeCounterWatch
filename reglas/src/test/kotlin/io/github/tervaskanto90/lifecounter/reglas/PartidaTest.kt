package io.github.tervaskanto90.lifecounter.reglas

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class PartidaTest {
    private val commander = Partida(Configuracion(Configuracion.VIDA_COMMANDER))

    @Test
    fun `arranca con la vida del formato`() {
        assertEquals(40, commander.vida(0))
        assertEquals(20, Partida(Configuracion(Configuracion.VIDA_CLASICA)).vida(0))
        assertEquals(33, Partida(Configuracion(33)).vida(0))
        assertFalse(commander.puedeDeshacer)
    }

    @Test
    fun `suma y resta`() {
        val partida = commander.cambiarVida(0, -7).cambiarVida(0, 3)
        assertEquals(36, partida.vida(0))
    }

    @Test
    fun `deshacer anula el ultimo cambio`() {
        val partida = commander.cambiarVida(0, -7).cambiarVida(0, 3).deshacer()
        assertEquals(33, partida.vida(0))
    }

    @Test
    fun `deshacer varias veces llega hasta el principio y ahi se queda`() {
        val partida = commander.cambiarVida(0, -7).cambiarVida(0, 3).deshacer().deshacer().deshacer()
        assertEquals(40, partida.vida(0))
        assertFalse(partida.puedeDeshacer)
    }

    @Test
    fun `se puede seguir jugando despues de deshacer`() {
        val partida = commander.cambiarVida(0, -7).deshacer().cambiarVida(0, -2)
        assertEquals(38, partida.vida(0))
        assertEquals(listOf(Cambio(0, -2, 38)), partida.historial)
        assertEquals(40, partida.deshacer().vida(0))
    }

    @Test
    fun `el historial muestra cada cambio con la vida resultante`() {
        val partida = commander.cambiarVida(0, -7).cambiarVida(0, 3)
        assertEquals(listOf(Cambio(0, -7, 33), Cambio(0, 3, 36)), partida.historial)
    }

    @Test
    fun `un cambio de cero no deja rastro`() {
        assertEquals(commander, commander.cambiarVida(0, 0))
    }

    @Test
    fun `la vida puede quedar en cero o negativa`() {
        assertEquals(0, commander.cambiarVida(0, -40).vida(0))
        assertEquals(-5, commander.cambiarVida(0, -45).vida(0))
    }

    @Test
    fun `la vida se frena en los limites y deshacer vuelve al valor justo`() {
        val arriba = commander.cambiarVida(0, 5000)
        assertEquals(999, arriba.vida(0))
        assertEquals(arriba, arriba.cambiarVida(0, 1))
        assertEquals(40, arriba.deshacer().vida(0))
        assertEquals(-99, commander.cambiarVida(0, -5000).vida(0))
    }

    @Test
    fun `cada jugador tiene su vida`() {
        val partida = Partida(Configuracion(40, jugadores = 4)).cambiarVida(0, -7).cambiarVida(3, 2)
        assertEquals(listOf(33, 40, 40, 42), (0..3).map(partida::vida))
        assertEquals(listOf(33, 40, 40, 40), (0..3).map(partida.deshacer()::vida))
    }

    @Test
    fun `no acepta configuraciones ni jugadores imposibles`() {
        assertThrows(IllegalArgumentException::class.java) { Configuracion(0) }
        assertThrows(IllegalArgumentException::class.java) { Configuracion(1000) }
        assertThrows(IllegalArgumentException::class.java) { Configuracion(40, jugadores = 0) }
        assertThrows(IllegalArgumentException::class.java) {
            Partida(Configuracion(40), listOf(Evento.CambioDeVida(1, -1)))
        }
    }

    @Test
    fun `el estado depende solo de los eventos`() {
        val jugada = commander.cambiarVida(0, -7).deshacer().cambiarVida(0, 4)
        val rearmada = Partida(jugada.configuracion, jugada.eventos)
        assertEquals(jugada.vida(0), rearmada.vida(0))
        assertEquals(jugada.historial, rearmada.historial)
        assertTrue(rearmada.puedeDeshacer)
    }
}
