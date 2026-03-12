package io.github.joaomcl.boks2d.cmpapp

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "boks2d Physics Demo",
        state = rememberWindowState(width = 800.dp, height = 600.dp)
    ) {
        App()
    }
}