package io.github.tervaskanto90.lifecounter

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller.SessionParams
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONException
import org.json.JSONObject

data class VersionPublicada(val nombre: String, val apk: String)

/**
 * Busca la última versión publicada en GitHub y la instala encima de esta. Android solo la acepta si
 * está firmada con la misma clave, así que un archivo cambiado por otro no entra.
 */
class Actualizador(
    private val contexto: Context,
    private val abrir: (String) -> InputStream = ::abrirDeInternet,
) {
    /** El permiso que se da una sola vez, a mano, en los ajustes del reloj. */
    val tienePermiso: Boolean get() = contexto.packageManager.canRequestPackageInstalls()

    val versionInstalada: String
        get() = contexto.packageManager.getPackageInfo(contexto.packageName, 0).versionName.orEmpty()

    /**
     * Devuelve true si mandó a instalar una versión nueva. Instalar cierra la app: por eso pregunta
     * [sePuede] antes de empezar y otra vez justo antes de instalar.
     */
    fun actualizar(sePuede: () -> Boolean): Boolean {
        if (!sePuede()) return false
        return instalar(buscar() ?: return false, sePuede)
    }

    /** La última versión publicada, si es más nueva que esta y se puede instalar. */
    fun buscar(): VersionPublicada? {
        if (!tienePermiso) return null
        return leerPublicada(abrir(ULTIMA_VERSION).use { it.readBytes().decodeToString() })
            ?.takeIf { esMasNueva(it.nombre, versionInstalada) }
    }

    private fun instalar(version: VersionPublicada, sePuede: () -> Boolean): Boolean {
        val instalador = contexto.packageManager.packageInstaller
        val id = instalador.createSession(pedidoDeInstalacion())
        var mandado = false
        try {
            instalador.openSession(id).use { sesion ->
                sesion.openWrite("tercounter.apk", 0, -1).use { destino ->
                    abrir(version.apk).use { it.copyTo(destino) }
                    sesion.fsync(destino)
                }
                if (sePuede()) {
                    sesion.commit(avisoDeResultado(id).intentSender)
                    mandado = true
                }
            }
        } finally {
            if (!mandado) instalador.abandonSession(id)
        }
        return mandado
    }

    /** Solo puede reemplazar a esta misma app, y pide no preguntar. */
    internal fun pedidoDeInstalacion() = SessionParams(SessionParams.MODE_FULL_INSTALL).apply {
        setAppPackageName(contexto.packageName)
        setRequireUserAction(SessionParams.USER_ACTION_NOT_REQUIRED)
    }

    // Tiene que ser modificable: el sistema le agrega el resultado.
    private fun avisoDeResultado(id: Int) = PendingIntent.getBroadcast(
        contexto,
        id,
        Intent(contexto, ResultadoDeInstalacion::class.java),
        PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    companion object {
        const val ULTIMA_VERSION =
            "https://api.github.com/repos/tervaskanto90/LifeCounterWatch/releases/latest"

        fun leerPublicada(texto: String): VersionPublicada? = try {
            val datos = JSONObject(texto)
            val archivos = datos.getJSONArray("assets")
            (0 until archivos.length()).map(archivos::getJSONObject)
                .firstOrNull { it.getString("name").endsWith(".apk") }
                ?.let { VersionPublicada(datos.getString("tag_name").removePrefix("v"), it.getString("browser_download_url")) }
        } catch (_: JSONException) {
            null
        }

        /** Compara por partes: 0.10.0 es más nueva que 0.9.0. */
        fun esMasNueva(publicada: String, instalada: String): Boolean {
            val nueva = partes(publicada) ?: return false
            val actual = partes(instalada) ?: return false
            val distinta = nueva.zip(actual).firstOrNull { (a, b) -> a != b } ?: return false
            return distinta.first > distinta.second
        }

        private fun partes(version: String): List<Int>? =
            version.split(".").map { it.toIntOrNull() ?: return null }.takeIf { it.size == 3 }

        private fun abrirDeInternet(direccion: String): InputStream {
            val conexion = URL(direccion).openConnection() as HttpURLConnection
            conexion.connectTimeout = 15_000
            conexion.readTimeout = 30_000
            conexion.setRequestProperty("User-Agent", "TerCounter")
            if (conexion.responseCode != HttpURLConnection.HTTP_OK) {
                conexion.disconnect()
                throw IOException("Respuesta ${conexion.responseCode}")
            }
            return conexion.inputStream
        }
    }
}
