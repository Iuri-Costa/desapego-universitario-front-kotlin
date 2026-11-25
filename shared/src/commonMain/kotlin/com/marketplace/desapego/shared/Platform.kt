package com.marketplace.desapego.shared

expect fun platformName(): String

/**
 * Configuração por plataforma. Quando null, usa [ApiConfig.DEFAULT_BASE_URL].
 */
expect fun apiBaseUrlOverride(): String?
