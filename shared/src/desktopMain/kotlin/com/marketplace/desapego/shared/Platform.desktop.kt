package com.marketplace.desapego.shared

actual fun platformName(): String = "Desktop (JVM)"

actual fun apiBaseUrlOverride(): String? =
    (System.getenv("DESAPEGO_API_URL") ?: System.getProperty("desapego.api.url"))
        ?.takeIf { it.isNotBlank() }
