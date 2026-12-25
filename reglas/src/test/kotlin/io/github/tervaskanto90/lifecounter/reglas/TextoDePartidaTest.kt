package io.github.tervaskanto90.lifecounter.reglas

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TextoDePartidaTest {
    @Test
    fun `lo que se guarda se vuelve a leer igual`() {
        val partida = Partida(Configuracion(40, jugadores = 2))
            .cambiarVida(0, -7).cambiarVida(1, 3).deshacer().cambiarVida(1, -45)
        assertEquals(partida, TextoDePartida.leer(TextoDePartida.escribir(partida)))
    }

    @Test
    fun `el formato guardado no cambia sin querer`() {
        val texto = TextoDePartida.escribir(Partida(Configuracion(40)).cambiarVida(0, -7).deshacer())
        assertEquals("vidas 1\ninicio 40 1\nvida 0 -7\ndeshacer\n", texto)
    }

    @Test
    fun `un archivo roto no rompe la app`() {
        val rotos = listOf(
            "",
            "cualquier cosa",
            "vidas 1",
            "vidas 2\ninicio 40 1\n",
            "vidas 1\ninicio 40\n",
            "vidas 1\ninicio cuarenta 1\n",
            "vidas 1\ninicio 40 1\nvida 0",
            "vidas 1\ninicio 40 1\nvida 5 -3\n",
            "vidas 1\ninicio 40 1\notra cosa\n",
        )
        rotos.forEach { assertNull(it, TextoDePartida.leer(it)) }
    }
}
