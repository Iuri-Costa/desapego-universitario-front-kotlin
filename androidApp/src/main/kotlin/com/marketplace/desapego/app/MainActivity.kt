package com.marketplace.desapego.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.marketplace.desapego.shared.App
import com.marketplace.desapego.shared.iniciarArmazenamentoTokens

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        iniciarArmazenamentoTokens(applicationContext)
        setContent {
            App()
        }
    }
}
