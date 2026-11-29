package com.marketplace.desapego.shared

import java.util.prefs.Preferences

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

actual fun escolherFoto(aoSelecionar: (ArquivoFoto?) -> Unit) = aoSelecionar(null)

actual val appVersion: String =
    (System.getProperty("desapego.app.version") ?: "1.1.0").takeIf { it.isNotBlank() } ?: "1.1.0"

actual fun apiBaseUrlOverride(): String? =
    (System.getenv("DESAPEGO_API_URL") ?: System.getProperty("desapego.api.url"))
        ?.takeIf { it.isNotBlank() }
