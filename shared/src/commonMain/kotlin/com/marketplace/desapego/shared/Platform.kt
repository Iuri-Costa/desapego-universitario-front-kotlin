package com.marketplace.desapego.shared

expect fun platformName(): String

/**
 * Versão semver do cliente, definida em `gradle.properties` (`appVersion`).
 */
expect val appVersion: String

/**
 * Configuração por plataforma. Quando null, usa [ApiConfig.DEFAULT_BASE_URL].
 */
expect fun apiBaseUrlOverride(): String?
