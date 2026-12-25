package io.github.tervaskanto90.lifecounter.reglas

import io.github.tervaskanto90.lifecounter.reglas.Contador.Comandante
import io.github.tervaskanto90.lifecounter.reglas.Contador.Veneno
import io.github.tervaskanto90.lifecounter.reglas.Contador.Vida
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TextoDePartidaTest {
    private val partida = Partida(Configuracion.para(40, jugadores = 1))
        .cambiar(0, Vida, -7).deshacer().cambiar(0, Comandante(2), 5).cambiar(0, Veneno, 1)

    @Test
    fun `lo que se guarda se vuelve a leer igual`() {
        assertEquals(partida, TextoDePartida.leer(TextoDePartida.escribir(partida)))
    }

    @Test
    fun `el formato guardado no cambia sin querer`() {
        assertEquals(
            "vidas 2\ninicio 40 1 3\nvida 0 -7\ndeshacer\ncomandante2 0 5\nveneno 0 1\n",
            TextoDePartida.escribir(partida),
        )
    }

    @Test
    fun `una partida guardada con la version anterior sigue despues de actualizar`() {
        assertEquals(
            Partida(Configuracion.para(40, jugadores = 1)).cambiar(0, Vida, -7),
            TextoDePartida.leer("vidas 1\ninicio 40 1\nvida 0 -7\n"),
        )
    }

    @Test
    fun `un archivo roto no rompe la app`() {
        val rotos = listOf(
            "",
            "cualquier cosa",
            "vidas 1",
            "vidas 2\ninicio 40 1\n",
            "vidas 3\ninicio 40 1 3\n",
            "vidas 1\ninicio 40\n",
            "vidas 1\ninicio cuarenta 1\n",
            "vidas 1\ninicio 40 1\nvida 0",
            "vidas 1\ninicio 40 1\nvida 5 -3\n",
            "vidas 1\ninicio 40 1\notra cosa\n",
            "vidas 2\ninicio 40 1 1\ncomandante3 0 5\n",
            "vidas 2\ninicio 40 1 1\ncomandante 0 5\n",
        )
        rotos.forEach { assertNull(it, TextoDePartida.leer(it)) }
    }
}
