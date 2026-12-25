package io.github.tervaskanto90.lifecounter

import io.github.tervaskanto90.lifecounter.reglas.Configuracion
import io.github.tervaskanto90.lifecounter.reglas.Contador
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

    @Test
    fun `al reabrir enseguida esta lo ultimo que se guardo`() {
        val almacen = AlmacenEnArchivo(archivo)
        var partida = Partida(Configuracion(40))
        repeat(50) {
            partida = partida.cambiar(0, Contador.Vida, -1)
            almacen.guardar(partida)
        }
        assertEquals(partida, AlmacenEnArchivo(archivo).leer())

        almacen.guardar(null)
        assertNull(AlmacenEnArchivo(archivo).leer())
    }

    @Test
    fun `sin archivo o con un archivo roto arranca sin partida`() {
        assertNull(AlmacenEnArchivo(archivo).leer())
        archivo.writeText("cualquier cosa")
        assertNull(AlmacenEnArchivo(archivo).leer())
    }
}
