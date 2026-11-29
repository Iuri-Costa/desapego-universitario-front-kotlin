package com.marketplace.desapego.shared

import android.content.Context
import android.os.Build
import com.marketplace.desapego.shared.BuildConfig

private const val PREFERENCIAS_SESSAO = "desapego_sessao"
private const val CHAVE_ACESSO = "accessToken"
private const val CHAVE_RENOVACAO = "refreshToken"

private lateinit var contextoAplicativo: Context

/** Chamado pela Activity antes de montar a UI para habilitar a persistência da sessão. */
fun iniciarArmazenamentoTokens(contexto: Context) {
    contextoAplicativo = contexto.applicationContext
}

private fun preferencias() = contextoAplicativo.getSharedPreferences(PREFERENCIAS_SESSAO, Context.MODE_PRIVATE)

actual fun carregarTokensSalvos(): TokensSalvos? {
    if (!::contextoAplicativo.isInitialized) return null
    val dados = preferencias()
    val access = dados.getString(CHAVE_ACESSO, null)
    val refresh = dados.getString(CHAVE_RENOVACAO, null)
    return if (!access.isNullOrBlank() && !refresh.isNullOrBlank()) TokensSalvos(access, refresh) else null
}

actual fun persistirTokensSalvos(accessToken: String?, refreshToken: String?) {
    if (!::contextoAplicativo.isInitialized) return
    preferencias().edit().apply {
        if (accessToken.isNullOrBlank()) remove(CHAVE_ACESSO) else putString(CHAVE_ACESSO, accessToken)
        if (refreshToken.isNullOrBlank()) remove(CHAVE_RENOVACAO) else putString(CHAVE_RENOVACAO, refreshToken)
    }.apply()
}

actual fun platformName(): String = "Android ${Build.VERSION.RELEASE}"

actual fun escolherFoto(aoSelecionar: (ArquivoFoto?) -> Unit) = aoSelecionar(null)

actual val appVersion: String = BuildConfig.APP_VERSION

actual fun apiBaseUrlOverride(): String? = BuildConfig.API_BASE_URL.takeIf { it.isNotBlank() }
