package io.github.tervaskanto90.lifecounter

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.wear.ongoing.OngoingActivity
import androidx.wear.ongoing.Status

/**
 * Le dice al reloj que hay una partida en curso ("Ongoing Activity"). Con eso el sistema no vuelve
 * solo a la carátula, y si se sale a mano queda un acceso directo para volver.
 */
class AvisoDePartida(private val contexto: Context) {
    private val avisos = contexto.getSystemService(NotificationManager::class.java)

    val tienePermiso: Boolean
        get() = contexto.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    fun mostrar() {
        if (!tienePermiso) return
        val texto = contexto.getString(R.string.partida_en_curso)
        val canal = NotificationChannel(CANAL, texto, NotificationManager.IMPORTANCE_DEFAULT).apply {
            setSound(null, null)
            enableVibration(false)
        }
        avisos.createNotificationChannel(canal)

        val abrir = PendingIntent.getActivity(
            contexto,
            0,
            Intent(contexto, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val aviso = NotificationCompat.Builder(contexto, CANAL)
            .setSmallIcon(R.drawable.icono_aviso)
            .setContentTitle(texto)
            .setContentIntent(abrir)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setOnlyAlertOnce(true)
            .setOngoing(true)
        OngoingActivity.Builder(contexto, ID, aviso)
            .setStaticIcon(R.drawable.icono_aviso)
            .setTouchIntent(abrir)
            .setStatus(Status.Builder().addTemplate(texto).build())
            .build()
            .apply(contexto)
        avisos.notify(ID, aviso.build())
    }

    fun quitar() = avisos.cancel(ID)

    private companion object {
        const val CANAL = "partida"
        const val ID = 1
    }
}
