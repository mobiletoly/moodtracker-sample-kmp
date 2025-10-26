package dev.goquick.sample.moodtracker

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "MoodTracker",
    ) {
        App()
    }
}