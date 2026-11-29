package com.marketplace.desapego.shared

import java.util.prefs.Preferences
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter

private val preferencias = Preferences.userRoot().node("/desapego/universitario/sessao")

actual fun platformName(): String = "Desktop (JVM)"

actual fun carregarTokensSalvos(): TokensSalvos? {
    val access = preferencias.get("accessToken", null)
    val refresh = preferencias.get("refreshToken", null)
    return if (!access.isNullOrBlank() && !refresh.isNullOrBlank()) TokensSalvos(access, refresh) else null
}

actual fun persistirTokensSalvos(accessToken: String?, refreshToken: String?) {
    if (accessToken.isNullOrBlank() || refreshToken.isNullOrBlank()) {
        preferencias.remove("accessToken")
        preferencias.remove("refreshToken")
    } else {
        preferencias.put("accessToken", accessToken)
        preferencias.put("refreshToken", refreshToken)
    }
}

private fun tipoPorNome(nome: String): String = when {
    nome.endsWith(".jpg", true) || nome.endsWith(".jpeg", true) -> "image/jpeg"
    nome.endsWith(".png", true) -> "image/png"
    nome.endsWith(".webp", true) -> "image/webp"
    else -> ""
}

actual fun escolherFoto(aoSelecionar: (ArquivoFoto?) -> Unit) {
    val seletor = JFileChooser().apply {
        dialogTitle = "Escolher foto do anúncio"
        fileFilter = FileNameExtensionFilter("Imagens JPEG, PNG e WebP", "jpg", "jpeg", "png", "webp")
    }
    if (seletor.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) {
        aoSelecionar(null)
        return
    }
    try {
        val arquivo = seletor.selectedFile
        val conteudo = arquivo.readBytes()
        val tipo = tipoPorNome(arquivo.name)
        if (conteudo.isEmpty() || conteudo.size > 2 * 1024 * 1024 || tipo.isBlank()) {
            aoSelecionar(null)
        } else {
            aoSelecionar(ArquivoFoto(arquivo.name, conteudo, tipo))
        }
    } catch (_: Exception) {
        aoSelecionar(null)
    }
}

actual val appVersion: String =
    (System.getProperty("desapego.app.version") ?: "1.1.0").takeIf { it.isNotBlank() } ?: "1.1.0"

actual fun apiBaseUrlOverride(): String? =
    (System.getenv("DESAPEGO_API_URL") ?: System.getProperty("desapego.api.url"))
        ?.takeIf { it.isNotBlank() }

actual fun urlImagemProxy(url: String): String = url

actual fun googleClientId(): String =
    (System.getenv("GOOGLE_CLIENT_ID") ?: System.getProperty("desapego.google.client.id") ?: "")
        .takeIf { it.isNotBlank() } ?: ""

actual fun solicitarIdTokenGoogle(aoReceber: (String?) -> Unit) {
    // O desktop não tem fluxo OAuth nativo neste cliente; o login continua disponível por senha.
    aoReceber(null)
}
