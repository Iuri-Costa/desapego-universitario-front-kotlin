package com.marketplace.desapego.shared

import android.os.Build
import com.marketplace.desapego.shared.BuildConfig

actual fun platformName(): String = "Android ${Build.VERSION.RELEASE}"

actual fun escolherFoto(aoSelecionar: (ArquivoFoto?) -> Unit) = aoSelecionar(null)

actual val appVersion: String = BuildConfig.APP_VERSION

actual fun apiBaseUrlOverride(): String? = BuildConfig.API_BASE_URL.takeIf { it.isNotBlank() }
