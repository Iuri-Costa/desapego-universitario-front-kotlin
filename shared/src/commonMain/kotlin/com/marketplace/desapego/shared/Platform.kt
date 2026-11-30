package com.marketplace.desapego.shared

expect fun platformName(): String

data class ArquivoFoto(
    val nome: String,
    val conteudo: ByteArray,
    val tipo: String,
)

data class TokensSalvos(val accessToken: String, val refreshToken: String)

expect fun carregarTokensSalvos(): TokensSalvos?

expect fun persistirTokensSalvos(accessToken: String?, refreshToken: String?)

expect fun escolherFoto(aoSelecionar: (ArquivoFoto?) -> Unit)

expect val appVersion: String

expect fun apiBaseUrlOverride(): String?

expect fun urlImagemProxy(url: String): String
