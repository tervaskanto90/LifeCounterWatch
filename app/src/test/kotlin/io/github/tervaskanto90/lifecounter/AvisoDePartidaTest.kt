package io.github.tervaskanto90.lifecounter

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import androidx.wear.ongoing.OngoingActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AvisoDePartidaTest {
    private val app: Application = RuntimeEnvironment.getApplication()
    private val avisos = app.getSystemService(NotificationManager::class.java)
    private val aviso = AvisoDePartida(app)

    @Test
    fun `con permiso queda fijo y abre la partida, y se puede quitar`() {
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        aviso.mostrar()
        aviso.mostrar()
        val puesto = avisos.activeNotifications.single().notification
        assertTrue(puesto.flags and Notification.FLAG_ONGOING_EVENT != 0)
        assertNotNull(OngoingActivity.recoverOngoingActivity(app))
        assertEquals(
            MainActivity::class.java.name,
            shadowOf(puesto.contentIntent).savedIntent.component?.className,
        )
        aviso.quitar()
        assertEquals(0, avisos.activeNotifications.size)
    }

    @Test
    fun `sin permiso no rompe`() {
        shadowOf(app).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
        aviso.mostrar()
        assertEquals(0, avisos.activeNotifications.size)
    }
}
