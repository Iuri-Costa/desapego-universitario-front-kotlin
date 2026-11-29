package com.marketplace.desapego.shared

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import com.google.android.gms.auth.api.identity.GetSignInIntentRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.ApiException
import com.marketplace.desapego.shared.BuildConfig

private const val PREFERENCIAS_SESSAO = "desapego_sessao"
private const val CHAVE_ACESSO = "accessToken"
private const val CHAVE_RENOVACAO = "refreshToken"

private lateinit var contextoAplicativo: Context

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
private var lancadorFoto: ((String) -> Unit)? = null

fun registrarSeletorFoto(lancador: (String) -> Unit) {
    lancadorFoto = lancador
}

actual fun escolherFoto(aoSelecionar: (ArquivoFoto?) -> Unit) {
    pendenteFoto = aoSelecionar
    val lancador = lancadorFoto
    if (lancador == null) aoSelecionar(null) else lancador("image/*")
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
        if (conteudo == null || conteudo.isEmpty() || conteudo.size > 2 * 1024 * 1024 || !permitido) {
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

actual fun urlImagemProxy(url: String): String = url

actual fun googleClientId(): String = BuildConfig.GOOGLE_CLIENT_ID

private var pendenteGoogle: ((String?) -> Unit)? = null
private var lancadorGoogle: ((PendingIntent) -> Unit)? = null

fun registrarLoginGoogle(lancador: (PendingIntent) -> Unit) {
    lancadorGoogle = lancador
}

actual fun solicitarIdTokenGoogle(aoReceber: (String?) -> Unit) {
    val cliente = googleClientId()
    val lancador = lancadorGoogle
    if (cliente.isBlank() || !::contextoAplicativo.isInitialized || lancador == null) {
        aoReceber(null)
        return
    }
    pendenteGoogle = aoReceber
    try {
        val requisicao = GetSignInIntentRequest.builder().setServerClientId(cliente).build()
        Identity.getSignInClient(contextoAplicativo)
            .getSignInIntent(requisicao)
            .addOnSuccessListener { intent -> lancador(intent) }
            .addOnFailureListener {
                pendenteGoogle = null
                aoReceber(null)
            }
    } catch (_: Exception) {
        pendenteGoogle = null
        aoReceber(null)
    }
}

fun entregarResultadoGoogle(intent: Intent?) {
    val resposta = pendenteGoogle
    pendenteGoogle = null
    if (intent == null || !::contextoAplicativo.isInitialized) {
        resposta?.invoke(null)
        return
    }
    try {
        val credencial = Identity.getSignInClient(contextoAplicativo).getSignInCredentialFromIntent(intent)
        resposta?.invoke(credencial.googleIdToken)
    } catch (_: ApiException) {
        resposta?.invoke(null)
    }
}
