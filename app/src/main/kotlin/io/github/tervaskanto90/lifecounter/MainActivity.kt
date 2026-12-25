package io.github.tervaskanto90.lifecounter

import android.Manifest
import android.app.Application
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.net.toUri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.wear.compose.foundation.LocalAmbientModeManager
import androidx.wear.compose.foundation.rememberAmbientModeManager
import io.github.tervaskanto90.lifecounter.pantallas.AppVidas
import java.io.File

class ModeloDePartida(aplicacion: Application) : AndroidViewModel(aplicacion) {
    val control = ControlDePartida(
        almacen = AlmacenEnArchivo(File(aplicacion.filesDir, "partida.txt")),
        alcance = viewModelScope,
    )
}

class MainActivity : ComponentActivity() {
    private val modelo: ModeloDePartida by viewModels()
    private val aviso by lazy { AvisoDePartida(this) }
    private val actualizador by lazy { Actualizador(this) }
    private var seActualizaSola by mutableStateOf(true)
    private val pedirPermiso = registerForActivityResult(RequestPermission()) { aviso.mostrar() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        BuscarActualizacion.programar(this)
        val control = modelo.control
        val vibracion = VibracionDelReloj(this)
        setContent {
            val hayPartida = control.partida != null
            LaunchedEffect(hayPartida) {
                when {
                    !hayPartida -> aviso.quitar()
                    aviso.tienePermiso -> aviso.mostrar()
                    else -> pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            CompositionLocalProvider(LocalAmbientModeManager provides rememberAmbientModeManager()) {
                AppVidas(
                    control = control,
                    vibracion = vibracion,
                    version = actualizador.versionInstalada,
                    alActivarActualizacion = if (seActualizaSola) null else ::abrirPermisoDeActualizacion,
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

    private fun abrirPermisoDeActualizacion() {
        try {
            startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, "package:$packageName".toUri()))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.sin_ajuste, Toast.LENGTH_LONG).show()
        }
    }

    companion object {
        /** Mientras se ve la app no se instala nada, porque instalar la cierra. */
        @Volatile
        var aLaVista = false
            private set
    }
}
