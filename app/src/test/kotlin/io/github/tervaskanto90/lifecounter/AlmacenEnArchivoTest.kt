package io.github.tervaskanto90.lifecounter

import io.github.tervaskanto90.lifecounter.reglas.Configuracion
import io.github.tervaskanto90.lifecounter.reglas.Partida
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AlmacenEnArchivoTest {
    @get:Rule
    val carpeta = TemporaryFolder()

    private val archivo by lazy { File(carpeta.root, "partida.txt") }

    private fun esperar(condicion: () -> Boolean) {
        val limite = System.nanoTime() + 5_000_000_000
        while (!condicion() && System.nanoTime() < limite) Thread.sleep(5)
    }

    @Test
    fun `queda la ultima partida guardada`() {
        val almacen = AlmacenEnArchivo(archivo)
        var partida = Partida(Configuracion(40))
        repeat(50) {
            partida = partida.cambiarVida(0, -1)
            almacen.guardar(partida)
        }
        esperar { AlmacenEnArchivo(archivo).leer() == partida }
        assertEquals(partida, AlmacenEnArchivo(archivo).leer())

        almacen.guardar(null)
        esperar { !archivo.exists() }
        assertNull(AlmacenEnArchivo(archivo).leer())
    }

    @Test
    fun `sin archivo o con un archivo roto arranca sin partida`() {
        assertNull(AlmacenEnArchivo(archivo).leer())
        archivo.writeText("cualquier cosa")
        assertNull(AlmacenEnArchivo(archivo).leer())
    }
}
