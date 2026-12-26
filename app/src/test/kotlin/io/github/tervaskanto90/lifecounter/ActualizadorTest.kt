package io.github.tervaskanto90.lifecounter

import android.Manifest
import android.app.Application
import android.app.NotificationManager
import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.Intent
import android.content.pm.PackageInstaller
import android.content.pm.PackageInstaller.SessionParams
import java.io.IOException
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ActualizadorTest {
    private val app: Application = RuntimeEnvironment.getApplication()
    private val instalador = app.packageManager.packageInstaller
    private val pedidos = mutableListOf<String>()

    private fun respuesta(version: String) = """{"tag_name":"v$version","assets":[
        {"name":"1-inicio-41mm.png","browser_download_url":"https://ejemplo/captura"},
        {"name":"TerCounter-$version.apk","browser_download_url":"https://ejemplo/apk"}]}"""

    private fun actualizador(publicada: String, permiso: Boolean = true): Actualizador {
        shadowOf(app.packageManager).setCanRequestPackageInstalls(permiso)
        return Actualizador(app) { direccion ->
            pedidos += direccion
            (if (direccion == Actualizador.ULTIMA_VERSION) respuesta(publicada) else "contenido").byteInputStream()
        }
    }

    @Test
    fun `instala una version mas nueva sin pedir confirmacion`() {
        assertTrue(actualizador("99.0.0").actualizar { true })
        assertEquals(listOf(Actualizador.ULTIMA_VERSION, "https://ejemplo/apk"), pedidos)
        assertEquals(app.packageName, instalador.mySessions.single().appPackageName)
        assertEquals(
            SessionParams.USER_ACTION_NOT_REQUIRED,
            ReflectionHelpers.getField<Int>(Actualizador(app).pedidoDeInstalacion(), "requireUserAction"),
        )
    }

    @Test
    fun `no baja nada si ya esta al dia`() {
        val actualizador = actualizador(Actualizador(app).versionInstalada)
        assertFalse(actualizador.actualizar { true })
        assertEquals(listOf(Actualizador.ULTIMA_VERSION), pedidos)
        assertEquals(0, instalador.mySessions.size)
    }

    @Test
    fun `sin permiso o con la app a la vista ni se conecta`() {
        assertFalse(actualizador("99.0.0", permiso = false).actualizar { true })
        assertFalse(actualizador("99.0.0").actualizar { false })
        assertEquals(0, pedidos.size)
    }

    @Test
    fun `si se abre la app mientras baja, no instala`() {
        assertFalse(actualizador("99.0.0").actualizar { "https://ejemplo/apk" !in pedidos })
        assertEquals(0, instalador.mySessions.size)
    }

    @Test
    fun `si se corta la descarga no queda nada a medias`() {
        shadowOf(app.packageManager).setCanRequestPackageInstalls(true)
        val actualizador = Actualizador(app) {
            if (it == Actualizador.ULTIMA_VERSION) respuesta("99.0.0").byteInputStream() else throw IOException()
        }
        assertThrows(IOException::class.java) { actualizador.actualizar { true } }
        assertEquals(0, instalador.mySessions.size)
    }

    @Test
    fun `compara versiones por numero`() {
        assertTrue(Actualizador.esMasNueva("0.10.0", "0.9.0"))
        assertTrue(Actualizador.esMasNueva("1.0.0", "0.9.9"))
        assertFalse(Actualizador.esMasNueva("0.1.0", "0.1.0"))
        assertFalse(Actualizador.esMasNueva("0.0.9", "0.1.0"))
        assertFalse(Actualizador.esMasNueva("prueba", "0.1.0"))
    }

    @Test
    fun `una respuesta rara no rompe`() {
        assertNull(Actualizador.leerPublicada("no es json"))
        assertNull(Actualizador.leerPublicada("""{"tag_name":"v1.0.0","assets":[]}"""))
    }

    @Test
    fun `si el reloj pide confirmar deja un aviso`() {
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val pantalla = Intent("confirmar")
        ResultadoDeInstalacion().onReceive(
            app,
            Intent()
                .putExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_PENDING_USER_ACTION)
                .putExtra(Intent.EXTRA_INTENT, pantalla),
        )
        val aviso = app.getSystemService(NotificationManager::class.java).activeNotifications.single().notification
        assertEquals("confirmar", shadowOf(aviso.contentIntent).savedIntent.action)
    }

    @Test
    fun `al salir busca con prioridad`() {
        BuscarActualizacion.alSalir(app)
        val pedido = app.getSystemService(JobScheduler::class.java).allPendingJobs.single()
        assertTrue(pedido.isExpedited)
        assertEquals(JobInfo.NETWORK_TYPE_ANY, pedido.networkType)
    }

    @Test
    fun `el inicio muestra la version nueva y la instala`() = runTest {
        val novedades = Novedades(actualizador("99.0.0"), StandardTestDispatcher(testScheduler))
        novedades.buscar()
        assertEquals(Novedad("99.0.0"), novedades.actual)
        assertEquals(0, instalador.mySessions.size)
        novedades.instalar { true }
        assertEquals(Novedad("99.0.0", Novedad.Estado.Instalando), novedades.actual)
        assertEquals(1, instalador.mySessions.size)
    }

    @Test
    fun `si empieza una partida mientras baja no se instala y queda para despues`() = runTest {
        val novedades = Novedades(actualizador("99.0.0"), StandardTestDispatcher(testScheduler))
        novedades.buscar()
        novedades.instalar { "https://ejemplo/apk" !in pedidos }
        assertEquals(Novedad("99.0.0"), novedades.actual)
        assertEquals(0, instalador.mySessions.size)
    }

    @Test
    fun `si falla la descarga lo dice y se puede reintentar`() = runTest {
        shadowOf(app.packageManager).setCanRequestPackageInstalls(true)
        var hayConexion = true
        val novedades = Novedades(
            Actualizador(app) {
                if (!hayConexion) throw IOException()
                respuesta("99.0.0").byteInputStream()
            },
            StandardTestDispatcher(testScheduler),
        )
        novedades.buscar()
        hayConexion = false
        novedades.instalar { true }
        assertEquals(Novedad.Estado.Fallo, novedades.actual?.estado)
        novedades.buscar()
        assertEquals(Novedad.Estado.Fallo, novedades.actual?.estado)
        hayConexion = true
        novedades.instalar { true }
        assertEquals(Novedad.Estado.Instalando, novedades.actual?.estado)
    }

    @Test
    fun `al dia o sin permiso el inicio no muestra nada`() = runTest {
        for (actualizador in listOf(actualizador(Actualizador(app).versionInstalada), actualizador("99.0.0", permiso = false))) {
            val novedades = Novedades(actualizador, StandardTestDispatcher(testScheduler))
            novedades.buscar()
            assertNull(novedades.actual)
        }
    }

    @Test
    fun `queda programada una vez por dia mientras carga`() {
        BuscarActualizacion.programar(app)
        BuscarActualizacion.programar(app)
        val pedido = app.getSystemService(JobScheduler::class.java).allPendingJobs.single()
        assertTrue(pedido.isPeriodic && pedido.isRequireCharging && pedido.isPersisted)
    }
}
