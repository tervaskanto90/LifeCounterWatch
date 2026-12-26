package io.github.tervaskanto90.lifecounter

import android.Manifest
import android.app.Application
import android.app.NotificationManager
import android.os.PowerManager
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.lifecycle.Lifecycle.State
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** El ícono de partida en curso está solo mientras se usa la app. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SalirDeLaAppTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val app: Application = RuntimeEnvironment.getApplication()
    private val avisosPuestos get() = app.getSystemService(NotificationManager::class.java).activeNotifications.size
    private var hayPartida by mutableStateOf(true)

    @Before
    fun abrirConUnaPartida() {
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        compose.setContent { AvisoMientrasSeUsa(AvisoDePartida(app), hayPartida) }
        compose.waitForIdle()
        assertEquals(1, avisosPuestos)
    }

    @Test
    fun `al salir se va el icono y al volver reaparece`() {
        compose.activityRule.scenario.moveToState(State.CREATED)
        assertEquals(0, avisosPuestos)

        compose.activityRule.scenario.moveToState(State.RESUMED)
        compose.waitForIdle()
        assertEquals(1, avisosPuestos)
    }

    @Test
    fun `si solo se apaga la pantalla el aviso sigue`() {
        shadowOf(app.getSystemService(PowerManager::class.java)).turnScreenOn(false)
        compose.activityRule.scenario.moveToState(State.CREATED)
        assertEquals(1, avisosPuestos)
    }

    @Test
    fun `al terminar la partida se va`() {
        hayPartida = false
        compose.waitForIdle()
        assertEquals(0, avisosPuestos)
    }
}
