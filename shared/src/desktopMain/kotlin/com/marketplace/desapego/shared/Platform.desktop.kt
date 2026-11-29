package com.marketplace.desapego.shared

actual fun platformName(): String = "Desktop (JVM)"

actual fun escolherFoto(aoSelecionar: (ArquivoFoto?) -> Unit) = aoSelecionar(null)

actual val appVersion: String =
    (System.getProperty("desapego.app.version") ?: "1.1.0").takeIf { it.isNotBlank() } ?: "1.1.0"

actual fun apiBaseUrlOverride(): String? =
    (System.getenv("DESAPEGO_API_URL") ?: System.getProperty("desapego.api.url"))
        ?.takeIf { it.isNotBlank() }
