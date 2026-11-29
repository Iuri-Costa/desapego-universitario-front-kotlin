import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

val apiUrl = (findProperty("desapego.api.url") as? String?)
    ?: System.getenv("DESAPEGO_API_URL")
    ?: "https://desapego-universitario-be.onrender.com"
val apiUrlLiteral = apiUrl.replace("\\", "\\\\").replace("\"", "\\\"")
val googleClientId = (findProperty("desapego.google.client.id") as? String?)
    ?: System.getenv("GOOGLE_CLIENT_ID")
    ?: ""
val googleClientIdLiteral = googleClientId.replace("\\", "\\\\").replace("\"", "\\\"")

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.jetbrainsCompose)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    jvm("desktop")

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
        binaries.executable()
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.animation)
            implementation(libs.compose.material3)

            api(libs.ktor.client.core)
            api(libs.ktor.client.engine.defaults)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.json)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor3)
        }

        androidMain.dependencies {
            implementation("com.google.android.gms:play-services-auth:22.0.0")
        }

        wasmJsMain.dependencies {
            implementation(libs.kotlinx.browser)
        }
    }
}

android {
    namespace = "com.marketplace.desapego.shared"
    compileSdk = 37

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        minSdk = 23
        buildConfigField(
            "String",
            "APP_VERSION",
            "\"${providers.gradleProperty("appVersion").get()}\"",
        )
        buildConfigField("String", "API_BASE_URL", "\"$apiUrlLiteral\"")
        buildConfigField("String", "GOOGLE_CLIENT_ID", "\"$googleClientIdLiteral\"")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
