package com.marketplace.desapego.shared

import kotlin.coroutines.resume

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

/** Client ID OAuth configurado na plataforma; vazio desabilita o botão de login com Google. */
expect fun googleClientId(): String

/** Abre o fluxo do Google e devolve o ID token (ou null se cancelado/indisponível). */
expect fun solicitarIdTokenGoogle(aoReceber: (String?) -> Unit)

suspend fun entrarComGoogle(): String? = kotlin.coroutines.suspendCoroutine { continuacao ->
    solicitarIdTokenGoogle { token -> continuacao.resume(token) }
}
