package io.github.tervaskanto90.lifecounter.reglas

import io.github.tervaskanto90.lifecounter.reglas.Contador.Comandante
import io.github.tervaskanto90.lifecounter.reglas.Contador.Impuesto
import io.github.tervaskanto90.lifecounter.reglas.Contador.Veneno
import io.github.tervaskanto90.lifecounter.reglas.Contador.Vida
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FinalDePartidaTest {
    private val deADos = Partida(Configuracion.para(40, jugadores = 2))
    private val solo = Partida(Configuracion.para(40, jugadores = 1), empezo = 1_000_000)

    @Test
    fun `el impuesto sube de a dos por vez y no toca la vida ni hace perder`() {
        val partida = solo.cambiar(0, Impuesto, 1).cambiar(0, Impuesto, 1)
        assertEquals(4, partida.recargo(0))
        assertEquals(40, partida.vida(0))
        assertEquals(emptyList<Contador>(), solo.cambiar(0, Impuesto, 50).avisos(0))
        assertEquals(false, Impuesto in Configuracion.para(20, jugadores = 1).contadores)
    }

    @Test
    fun `el resumen sigue la vida, el golpe mas grande y cuando se dio vuelta`() {
        val resumen = Resumen(
            deADos.cambiar(0, Vida, -10).cambiar(1, Vida, -99).deshacer().cambiar(1, Comandante(0), 14)
                .cambiar(0, Veneno, 3).cambiar(0, Vida, 2),
        )
        assertEquals(listOf(listOf(40, 30, 30, 30, 32), listOf(40, 40, 26, 26, 26)), resumen.curvas)
        assertEquals(Resumen.Golpe(jugador = 1, paso = 2, cantidad = -14), resumen.golpe)
        assertEquals(2, resumen.vuelta)
        assertEquals(30, resumen.minimo(0))
    }

    @Test
    fun `una partida sin cambios tambien tiene resumen`() {
        val resumen = Resumen(deADos)
        assertEquals(listOf(listOf(40), listOf(40)), resumen.curvas)
        assertNull(resumen.golpe)
        assertNull(resumen.vuelta)
    }

    @Test
    fun `el peligro crece con menos de un cuarto de la vida y termina al perder`() {
        fun con(vida: Int) = solo.cambiar(0, Vida, vida - 40)
        assertEquals(listOf(0f, 0.1f, 1f, 0f), listOf(11, 10, 1, 0).map { con(it).peligro(0) })
        assertEquals(0f, con(5).cambiar(0, Veneno, 10).peligro(0))
    }

    @Test
    fun `el tiempo no se inventa`() {
        assertEquals(35, solo.minutos(1_000_000 + 35 * 60_000 + 5))
        assertNull("sin hora de inicio", deADos.minutos(5))
        assertNull("quedó abierta varios días", solo.minutos(1_000_000 + 48 * 3_600_000L))
        assertNull("cambió la hora del reloj", solo.minutos(1_000_000 - 120_000))
    }

    @Test
    fun `la hora de inicio y el impuesto se guardan`() {
        val partida = solo.cambiar(0, Impuesto, 1)
        val texto = TextoDePartida.escribir(partida)
        assertEquals("vidas 2\ninicio 40 1 3\nempezo 1000000\nimpuesto 0 1\n", texto)
        assertEquals(partida, TextoDePartida.leer(texto))
        assertNull(TextoDePartida.leer("vidas 2\ninicio 40 1 3\nempezo ayer\n"))
    }

    private fun jugada(gane: Boolean, mazo: String = "Cian") = Registro(solo.cambiar(0, Vida, -3), gane, mazo, 2_000_000)

    @Test
    fun `el historial se vuelve a leer igual y saltea lo roto`() {
        val registros = listOf(jugada(true), jugada(false, "Rosa"))
        val texto = TextoDeHistorial.escribir(registros)
        assertEquals("2000000|gane|Cian|vidas 2;inicio 40 1 3;empezo 1000000;vida 0 -3", texto.lines().first())
        assertEquals(registros, TextoDeHistorial.leer("cualquier cosa\n\n1|gane|Cian|roto\nx|gane|Cian|vidas 2\n$texto"))
    }

    @Test
    fun `cuenta ganadas, racha y mejor mazo`() {
        val registros = listOf(jugada(true), jugada(false), jugada(false, "Rosa"), jugada(true, "Rosa"), jugada(true, "Rosa"))
        assertEquals(Balance(3, 2), registros.balance())
        assertEquals(2, registros.racha())
        assertEquals(0, emptyList<Registro>().racha())
        assertEquals(listOf("Rosa" to Balance(2, 1), "Cian" to Balance(1, 1)), registros.porMazo())
    }

    @Test
    fun `entiende lo dictado`() {
        val casos = mapOf(
            "menos siete" to Orden(-7),
            "-7" to Orden(-7),
            "− 12" to Orden(-12),
            "más tres" to Orden(3),
            "+3" to Orden(3),
            "gané veintitrés" to Orden(23),
            "treinta y cinco" to Orden(-35),
            "ciento veinte" to Orden(-120),
            "Veneno dos" to Orden(2, Veneno),
            "el rival menos 5" to Orden(-5, esDelRival = true),
        )
        for ((texto, orden) in casos) assertEquals(texto, orden, Orden.entender(texto))
        for (texto in listOf("", "hola qué tal", "menos", "cero", "5000", "99999999999")) assertNull(texto, Orden.entender(texto))
    }

    @Test
    fun `la vida se cuenta con vibraciones`() {
        assertArrayEquals(
            longArrayOf(0, 320, 200, 320, 200, 320, 200, 320, 550, 100, 200, 100),
            golpecitos(42),
        )
        assertArrayEquals(longArrayOf(0, 700, 550, 100), golpecitos(101))
        assertArrayEquals(longArrayOf(0, 320), golpecitos(10))
        assertArrayEquals(longArrayOf(0, 1200), golpecitos(0))
        assertArrayEquals(longArrayOf(0, 1200), golpecitos(-3))
    }
}
