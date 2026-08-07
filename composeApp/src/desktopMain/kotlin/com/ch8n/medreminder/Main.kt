package com.ch8n.medreminder

import App
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.ch8n.medreminder.di.applicationModules
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin

/** Phone-ish frame for Compose Hot Reload (portrait ~9:19.5). */
private val MobileWindowSize = DpSize(width = 390.dp, height = 844.dp)

fun main() = application {
    if (GlobalContext.getOrNull() == null) {
        startKoin {
            modules(applicationModules())
        }
    }
    val windowState = rememberWindowState(size = MobileWindowSize)
    Window(
        onCloseRequest = ::exitApplication,
        state = windowState,
        alwaysOnTop = true,
        resizable = true,
        title = "Med Reminder (Hot Reload)",
    ) {
        App()
    }
}
