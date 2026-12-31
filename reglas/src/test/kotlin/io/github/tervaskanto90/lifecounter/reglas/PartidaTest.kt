package io.github.tervaskanto90.lifecounter.reglas

import io.github.tervaskanto90.lifecounter.reglas.Contador.Comandante
import io.github.tervaskanto90.lifecounter.reglas.Contador.Impuesto
import io.github.tervaskanto90.lifecounter.reglas.Contador.Veneno
import io.github.tervaskanto90.lifecounter.reglas.Contador.Vida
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
        val partida = commander.cambiar(0, Vida, -7).cambiar(0, Vida, 3)
        assertEquals(36, partida.vida(0))
    }

    @Test
    fun `deshacer anula el ultimo cambio`() {
        val partida = commander.cambiar(0, Vida, -7).cambiar(0, Vida, 3).deshacer()
        assertEquals(33, partida.vida(0))
    }

    @Test
    fun `deshacer varias veces llega hasta el principio y ahi se queda`() {
        val partida = commander.cambiar(0, Vida, -7).cambiar(0, Vida, 3).deshacer().deshacer().deshacer()
        assertEquals(40, partida.vida(0))
        assertFalse(partida.puedeDeshacer)
    }

    @Test
    fun `se puede seguir jugando despues de deshacer`() {
        val partida = commander.cambiar(0, Vida, -7).deshacer().cambiar(0, Vida, -2)
        assertEquals(38, partida.vida(0))
        assertEquals(listOf(Renglon(0, Vida, -2, 38)), partida.historial)
        assertEquals(40, partida.deshacer().vida(0))
    }

    @Test
    fun `el historial muestra cada cambio con la vida resultante`() {
        val partida = commander.cambiar(0, Vida, -7).cambiar(0, Vida, 3)
        assertEquals(listOf(Renglon(0, Vida, -7, 33), Renglon(0, Vida, 3, 36)), partida.historial)
    }

    @Test
    fun `un cambio de cero no deja rastro`() {
        assertEquals(commander, commander.cambiar(0, Vida, 0))
    }

    @Test
    fun `la vida puede quedar en cero o negativa`() {
        assertEquals(0, commander.cambiar(0, Vida, -40).vida(0))
        assertEquals(-5, commander.cambiar(0, Vida, -45).vida(0))
    }

    @Test
    fun `la vida se frena en los limites y deshacer vuelve al valor justo`() {
        val arriba = commander.cambiar(0, Vida, 5000)
        assertEquals(999, arriba.vida(0))
        assertEquals(arriba, arriba.cambiar(0, Vida, 1))
        assertEquals(40, arriba.deshacer().vida(0))
        assertEquals(-99, commander.cambiar(0, Vida, -5000).vida(0))
    }

    @Test
    fun `cada jugador tiene su vida`() {
        val partida = Partida(Configuracion(40, jugadores = 4)).cambiar(0, Vida, -7).cambiar(3, Vida, 2)
        assertEquals(listOf(33, 40, 40, 42), (0..3).map(partida::vida))
        assertEquals(listOf(33, 40, 40, 40), (0..3).map(partida.deshacer()::vida))
    }

    @Test
    fun `no acepta configuraciones ni jugadores imposibles`() {
        assertThrows(IllegalArgumentException::class.java) { Configuracion(0) }
        assertThrows(IllegalArgumentException::class.java) { Configuracion(1000) }
        assertThrows(IllegalArgumentException::class.java) { Configuracion(40, jugadores = 0) }
        assertThrows(IllegalArgumentException::class.java) {
            Partida(Configuracion(40), listOf(Evento.Cambio(1, Vida, -1)))
        }
    }

    @Test
    fun `el estado depende solo de los eventos`() {
        val jugada = commander.cambiar(0, Vida, -7).deshacer().cambiar(0, Vida, 4)
        val rearmada = Partida(jugada.configuracion, jugada.eventos)
        assertEquals(jugada.vida(0), rearmada.vida(0))
        assertEquals(jugada.historial, rearmada.historial)
        assertTrue(rearmada.puedeDeshacer)
    }

    private val mesaDeCuatro = Partida(Configuracion.para(40, jugadores = 1))

    @Test
    fun `cada formato lleva los contadores que usa`() {
        assertEquals(listOf(Veneno, Vida), Configuracion.para(20, jugadores = 2).contadores)
        assertEquals(listOf(Impuesto, Veneno, Vida, Comandante(0)), Configuracion.para(40, jugadores = 2).contadores)
        assertEquals(
            listOf(Impuesto, Veneno, Vida, Comandante(0), Comandante(1), Comandante(2)),
            mesaDeCuatro.configuracion.contadores,
        )
    }

    @Test
    fun `la cantidad de rivales vale con un jugador y con comandantes`() {
        assertEquals(5, Configuracion.para(40, jugadores = 1, rivales = 5).rivales)
        assertEquals(1, Configuracion.para(40, jugadores = 2, rivales = 5).rivales)
        assertEquals(0, Configuracion.para(20, jugadores = 1, rivales = 5).rivales)
        val partida = Partida(Configuracion.para(40, jugadores = 1, rivales = 5)).cambiar(0, Comandante(4), 21)
        assertEquals(listOf(Comandante(4)), partida.avisos(0))
        assertEquals(partida, TextoDePartida.leer(TextoDePartida.escribir(partida)))
    }

    @Test
    fun `el dano de comandante tambien baja la vida y se deshace junto`() {
        val partida = mesaDeCuatro.cambiar(0, Comandante(1), 5)
        assertEquals(5, partida.valor(0, Comandante(1)))
        assertEquals(0, partida.valor(0, Comandante(0)))
        assertEquals(35, partida.vida(0))
        assertEquals(listOf(Renglon(0, Comandante(1), 5, 5)), partida.historial)
        assertEquals(40, partida.deshacer().vida(0))
        assertEquals(0, partida.deshacer().valor(0, Comandante(1)))
    }

    @Test
    fun `corregir dano de comandante devuelve la vida`() {
        val partida = mesaDeCuatro.cambiar(0, Comandante(0), 5).cambiar(0, Comandante(0), -2)
        assertEquals(3, partida.valor(0, Comandante(0)))
        assertEquals(37, partida.vida(0))
        assertEquals(40, partida.cambiar(0, Comandante(0), -50).vida(0))
    }

    @Test
    fun `el veneno no toca la vida ni baja de cero`() {
        val partida = mesaDeCuatro.cambiar(0, Veneno, 3)
        assertEquals(3, partida.valor(0, Veneno))
        assertEquals(40, partida.vida(0))
        assertEquals(0, partida.cambiar(0, Veneno, -9).valor(0, Veneno))
    }

    @Test
    fun `avisa con vida cero, diez venenos o 21 del mismo comandante`() {
        assertEquals(emptyList<Contador>(), mesaDeCuatro.cambiar(0, Vida, -39).cambiar(0, Veneno, 9).avisos(0))
        assertEquals(listOf(Vida), mesaDeCuatro.cambiar(0, Vida, -40).avisos(0))
        assertEquals(listOf(Veneno), mesaDeCuatro.cambiar(0, Veneno, 10).avisos(0))
        assertEquals(listOf(Comandante(2)), mesaDeCuatro.cambiar(0, Comandante(2), 21).avisos(0))
        // 20 de uno y 15 de otro no matan: tiene que ser el mismo.
        assertEquals(
            emptyList<Contador>(),
            mesaDeCuatro.cambiar(0, Comandante(0), 20).cambiar(0, Comandante(1), 15).avisos(0),
        )
    }

    @Test
    fun `los avisos son de cada jugador`() {
        val partida = Partida(Configuracion.para(40, jugadores = 2)).cambiar(1, Comandante(0), 21)
        assertEquals(emptyList<Contador>(), partida.avisos(0))
        assertEquals(listOf(Comandante(0)), partida.avisos(1))
        assertEquals(19, partida.vida(1))
    }
}
