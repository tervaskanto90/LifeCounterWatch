package io.github.tervaskanto90.lifecounter

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.util.Log
import androidx.core.app.NotificationCompat
import java.io.IOException
import kotlin.time.Duration.Companion.hours
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** La búsqueda de versiones nuevas, que corre sin abrir la app. */
class BuscarActualizacion : JobService() {
    private var trabajo: Job? = null

    override fun onStartJob(datos: JobParameters): Boolean {
        trabajo = CoroutineScope(Dispatchers.IO).launch {
            val fallo = try {
                Actualizador(applicationContext).actualizar(sePuede = { !MainActivity.aLaVista })
                false
            } catch (e: IOException) {
                Log.w(ETIQUETA, "No se pudo buscar o bajar la versión nueva", e)
                true
            }
            jobFinished(datos, fallo)
        }
        return true
    }

    override fun onStopJob(datos: JobParameters): Boolean {
        trabajo?.cancel()
        return true
    }

    companion object {
        private const val CADA_DIA = 1
        private const val AL_SALIR = 2

        /** Una vez por día, mientras el reloj carga: no gasta batería ni molesta. */
        fun programar(contexto: Context) {
            val agenda = contexto.getSystemService(JobScheduler::class.java)
            if (agenda.getPendingJob(CADA_DIA) != null) return
            agenda.schedule(
                pedido(contexto, CADA_DIA)
                    .setPeriodic(24.hours.inWholeMilliseconds)
                    .setRequiresCharging(true)
                    .setPersisted(true)
                    .build(),
            )
        }

        /**
         * Al salir de la app sin una partida en curso. Va con prioridad porque, con la pantalla apagada,
         * el reloj posterga lo demás. Si ya se usó toda la prioridad permitida, va sin ella.
         */
        fun alSalir(contexto: Context) {
            val agenda = contexto.getSystemService(JobScheduler::class.java)
            val conPrioridad = pedido(contexto, AL_SALIR).setExpedited(true).build()
            if (agenda.schedule(conPrioridad) != JobScheduler.RESULT_SUCCESS) {
                agenda.schedule(pedido(contexto, AL_SALIR).build())
            }
        }

        private fun pedido(contexto: Context, id: Int) =
            JobInfo.Builder(id, ComponentName(contexto, BuscarActualizacion::class.java))
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
    }
}

/** El sistema avisa acá cómo terminó. Si salió bien, la app ya se cerró y no hay nada que hacer. */
class ResultadoDeInstalacion : BroadcastReceiver() {
    override fun onReceive(contexto: Context, aviso: Intent) {
        when (val estado = aviso.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)) {
            PackageInstaller.STATUS_SUCCESS -> Unit
            PackageInstaller.STATUS_PENDING_USER_ACTION ->
                aviso.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)?.let { pedirConfirmacion(contexto, it) }
            else -> Log.w(ETIQUETA, "Instalación: $estado ${aviso.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)}")
        }
    }

    /** Si el reloj no deja instalar en silencio, queda un aviso: se toca y se confirma. */
    private fun pedirConfirmacion(contexto: Context, confirmar: Intent) {
        val avisos = contexto.getSystemService(NotificationManager::class.java)
        val titulo = contexto.getString(R.string.version_nueva)
        avisos.createNotificationChannel(NotificationChannel(CANAL, titulo, NotificationManager.IMPORTANCE_DEFAULT))
        avisos.notify(
            ID,
            NotificationCompat.Builder(contexto, CANAL)
                .setSmallIcon(R.drawable.icono_aviso)
                .setContentTitle(titulo)
                .setContentText(contexto.getString(R.string.toca_para_instalar))
                .setContentIntent(PendingIntent.getActivity(contexto, 0, confirmar, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))
                .setAutoCancel(true)
                .build(),
        )
    }

    private companion object {
        const val CANAL = "version"
        const val ID = 2
    }
}

private const val ETIQUETA = "TerCounter"
