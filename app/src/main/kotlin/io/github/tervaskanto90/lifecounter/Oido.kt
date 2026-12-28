package io.github.tervaskanto90.lifecounter

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult

/** Escucha una frase y la devuelve escrita, o null si se canceló. */
fun interface Oido {
    fun escuchar(alTerminar: (String?) -> Unit)
}

/** El dictado del reloj: abre su propia pantalla y usa su propio permiso para el micrófono. */
class OidoDelReloj(actividad: ComponentActivity) : Oido {
    private var alTerminar: (String?) -> Unit = {}
    private val pedido = actividad.registerForActivityResult(StartActivityForResult()) { resultado ->
        val dicho = resultado.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        alTerminar(dicho.takeIf { resultado.resultCode == Activity.RESULT_OK })
    }

    override fun escuchar(alTerminar: (String?) -> Unit) {
        this.alTerminar = alTerminar
        val intencion = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-AR")
            // Si el reloj sabe entenderlo solo, que no use internet.
            .putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
        try {
            pedido.launch(intencion)
        } catch (_: ActivityNotFoundException) {
            // Sin dictado en el reloj: que se vea que no anduvo.
            alTerminar("")
        }
    }
}
