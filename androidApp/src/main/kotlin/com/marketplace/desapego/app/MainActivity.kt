package com.marketplace.desapego.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import com.marketplace.desapego.shared.App
import com.marketplace.desapego.shared.entregarFotoSelecionada
import com.marketplace.desapego.shared.entregarResultadoGoogle
import com.marketplace.desapego.shared.iniciarArmazenamentoTokens
import com.marketplace.desapego.shared.registrarLoginGoogle
import com.marketplace.desapego.shared.registrarSeletorFoto

class MainActivity : ComponentActivity() {
    private val seletorFoto = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        entregarFotoSelecionada(uri, this)
    }
    private val loginGoogle = registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { resultado ->
        entregarResultadoGoogle(resultado.data)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        iniciarArmazenamentoTokens(applicationContext)
        registrarSeletorFoto(seletorFoto::launch)
        registrarLoginGoogle { pendingIntent ->
            loginGoogle.launch(IntentSenderRequest.Builder(pendingIntent.intentSender).build())
        }
        setContent {
            App()
        }
    }
}
