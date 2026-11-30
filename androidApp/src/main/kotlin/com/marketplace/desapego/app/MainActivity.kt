package com.marketplace.desapego.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import com.marketplace.desapego.shared.App
import com.marketplace.desapego.shared.entregarFotoSelecionada
import com.marketplace.desapego.shared.iniciarArmazenamentoTokens
import com.marketplace.desapego.shared.registrarSeletorFoto

class MainActivity : ComponentActivity() {
    private val seletorFoto = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        entregarFotoSelecionada(uri, this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        iniciarArmazenamentoTokens(applicationContext)
        registrarSeletorFoto(seletorFoto::launch)
        setContent {
            App()
        }
    }
}
