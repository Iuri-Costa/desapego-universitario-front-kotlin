package com.marketplace.desapego.app

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.marketplace.desapego.shared.App

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Desapego Universitário",
    ) {
        App()
    }
}
