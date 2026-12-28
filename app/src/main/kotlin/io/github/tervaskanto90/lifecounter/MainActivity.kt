package io.github.tervaskanto90.lifecounter

import android.Manifest
import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.viewModelScope
import androidx.wear.compose.foundation.LocalAmbientModeManager
import androidx.wear.compose.foundation.rememberAmbientModeManager
import io.github.tervaskanto90.lifecounter.pantallas.AppVidas
import java.io.File
import kotlinx.coroutines.launch

class ModeloDePartida(aplicacion: Application) : AndroidViewModel(aplicacion) {
    val control = ControlDePartida(
        almacen = AlmacenEnArchivo(File(aplicacion.filesDir, "partida.txt")),
        alcance = viewModelScope,
    )
    val ajustes = Ajustes(aplicacion)
    val historial = Historial(File(aplicacion.filesDir, "historial.txt"))
    val novedades = Novedades(Actualizador(aplicacion))

    fun buscarNovedades() {
        viewModelScope.launch { novedades.buscar() }
    }

    fun instalarNovedad() {
        viewModelScope.launch { novedades.instalar(sePuede = { control.partida == null }) }
    }
}

class MainActivity : ComponentActivity() {
    private val modelo: ModeloDePartida by viewModels()
    private val aviso by lazy { AvisoDePartida(this) }
    private val actualizador by lazy { Actualizador(this) }
    private val oido = OidoDelReloj(this)
    private var seActualizaSola by mutableStateOf(true)
    private val pedirPermiso = registerForActivityResult(RequestPermission()) { aviso.mostrar() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        BuscarActualizacion.programar(this)
        val control = modelo.control
        val vibracion = VibracionDelReloj(this)
        val giroscopio = GiroscopioDelReloj(this)
        setContent {
            val hayPartida = control.partida != null
            LaunchedEffect(hayPartida) {
                if (hayPartida && !aviso.tienePermiso) pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            AvisoMientrasSeUsa(aviso, hayPartida)
            LifecycleStartEffect(hayPartida) {
                if (!hayPartida) modelo.buscarNovedades()
                onStopOrDispose {}
            }
            CompositionLocalProvider(LocalAmbientModeManager provides rememberAmbientModeManager()) {
                AppVidas(
                    control = control,
                    ajustes = modelo.ajustes,
                    historial = modelo.historial,
                    oido = oido,
                    giroscopio = giroscopio,
                    vibracion = vibracion,
                    version = actualizador.versionInstalada,
                    seActualizaSola = seActualizaSola,
                    novedad = modelo.novedades.actual,
                    alActualizar = modelo::instalarNovedad,
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        aLaVista = true
    }

    override fun onResume() {
        super.onResume()
        seActualizaSola = actualizador.tienePermiso
    }

    override fun onStop() {
        super.onStop()
        aLaVista = false
        modelo.control.confirmar()
        if (modelo.control.partida == null) BuscarActualizacion.alSalir(this)
    }

    companion object {
        /** Mientras se ve la app no se instala nada sin que lo pidan, porque instalar la cierra. */
        @Volatile
        var aLaVista = false
            private set
    }
}
