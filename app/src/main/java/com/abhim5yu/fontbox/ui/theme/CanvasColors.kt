package com.abhim5yu.fontbox.ui.theme

import androidx.compose.ui.graphics.Color

/** Fixed preview surfaces for the playground, independent of the app theme. */
enum class CanvasTheme(val label: String, val background: Color, val content: Color) {
    Light("Light", Color(0xFFFFFFFF), Color(0xFF1B1C18)),
    Dark("Dark", Color(0xFF151719), Color(0xFFF1F2EE)),
    Paper("Warm Paper", Color(0xFFF3E9D2), Color(0xFF3B3024))
}
