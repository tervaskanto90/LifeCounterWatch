package io.github.tervaskanto90.lifecounter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PantallaNumero(
                numero = BuildConfig.VERSION_CODE,
                version = BuildConfig.VERSION_NAME,
            )
        }
    }
}
