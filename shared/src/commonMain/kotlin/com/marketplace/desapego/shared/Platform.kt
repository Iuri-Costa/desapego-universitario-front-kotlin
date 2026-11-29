package com.marketplace.desapego.shared

expect fun platformName(): String

data class ArquivoFoto(
    val nome: String,
    val conteudo: ByteArray,
    val tipo: String,
)

/** Tokens restaurados do armazenamento local na inicialização do app. */
data class TokensSalvos(val accessToken: String, val refreshToken: String)

expect fun carregarTokensSalvos(): TokensSalvos?

/** Persiste o par de tokens; com ambos nulos, limpa a sessão salva. */
expect fun persistirTokensSalvos(accessToken: String?, refreshToken: String?)

expect fun escolherFoto(aoSelecionar: (ArquivoFoto?) -> Unit)

/**
 * Versão semver do cliente, definida em `gradle.properties` (`appVersion`).
 */
expect val appVersion: String

/**
 * Configuração por plataforma. Quando null, usa [ApiConfig.DEFAULT_BASE_URL].
 */
expect fun apiBaseUrlOverride(): String?
