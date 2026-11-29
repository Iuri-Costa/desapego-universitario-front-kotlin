package com.marketplace.desapego.shared

import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import androidx.activity.result.ActivityResultLauncher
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

private var pendenteFoto: ((ArquivoFoto?) -> Unit)? = null
private var lancadorFoto: ActivityResultLauncher<String>? = null

fun registrarSeletorFoto(lancador: ActivityResultLauncher<String>) {
    lancadorFoto = lancador
}

actual fun escolherFoto(aoSelecionar: (ArquivoFoto?) -> Unit) {
    pendenteFoto = aoSelecionar
    val lancador = lancadorFoto
    if (lancador == null) aoSelecionar(null) else lancador.launch("image/*")
}

private fun tipoPorNome(nome: String): String = when {
    nome.endsWith(".jpg", true) || nome.endsWith(".jpeg", true) -> "image/jpeg"
    nome.endsWith(".png", true) -> "image/png"
    nome.endsWith(".webp", true) -> "image/webp"
    else -> ""
}

fun entregarFotoSelecionada(uri: Uri?, contexto: Context) {
    val callback = pendenteFoto
    pendenteFoto = null
    if (uri == null) {
        callback?.invoke(null)
        return
    }
    try {
        val resolver = contexto.contentResolver
        val nome = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME)) else "foto.jpg"
        } ?: "foto.jpg"
        val tipo = resolver.getType(uri)?.takeIf { it.startsWith("image/") } ?: tipoPorNome(nome)
        val conteudo = resolver.openInputStream(uri)?.use { it.readBytes() }
        val permitido = tipo in setOf("image/jpeg", "image/png", "image/webp")
        if (conteudo.isNullOrEmpty() || conteudo.size > 2 * 1024 * 1024 || !permitido) {
            callback?.invoke(null)
        } else {
            callback?.invoke(ArquivoFoto(nome, conteudo, tipo))
        }
    } catch (_: Exception) {
        callback?.invoke(null)
    }
}

actual val appVersion: String = BuildConfig.APP_VERSION

actual fun apiBaseUrlOverride(): String? = BuildConfig.API_BASE_URL.takeIf { it.isNotBlank() }
