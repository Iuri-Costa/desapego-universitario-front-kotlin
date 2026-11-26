package com.marketplace.desapego.shared

import kotlinx.browser.document
import kotlinx.browser.window

actual fun platformName(): String = "Web (Wasm)"

actual val appVersion: String =
    document.querySelector("meta[name='desapego-app-version']")
        ?.getAttribute("content")
        ?.takeIf { it.isNotBlank() }
        ?: "1.0.0"

actual fun apiBaseUrlOverride(): String? {
    val daMeta = document.querySelector("meta[name='desapego-api-url']")
        ?.getAttribute("content")
        ?.takeIf { it.isNotBlank() }

    val daQuery = window.location.search
        .trimStart('?')
        .split('&')
        .firstNotNullOfOrNull { parametro ->
            val partes = parametro.split('=', limit = 2)
            if (partes.size == 2 && partes[0] == "api") partes[1].takeIf { it.isNotBlank() } else null
        }

    return daQuery ?: daMeta
}
