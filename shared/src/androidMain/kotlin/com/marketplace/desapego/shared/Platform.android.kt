package com.marketplace.desapego.shared

import android.os.Build
import com.marketplace.desapego.app.BuildConfig

actual fun platformName(): String = "Android ${Build.VERSION.RELEASE}"

actual fun apiBaseUrlOverride(): String? = BuildConfig.API_BASE_URL.takeIf { it.isNotBlank() }
