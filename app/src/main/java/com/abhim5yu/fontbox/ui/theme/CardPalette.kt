package com.abhim5yu.fontbox.ui.theme

import androidx.compose.ui.graphics.Color

data class CardHue(val light: Color, val lightOn: Color, val dark: Color, val darkOn: Color)

private val CardHues = listOf(
    CardHue(light = Color(0xFFCFE0CB), lightOn = Color(0xFF1C2B19), dark = Color(0xFF2B3A28), darkOn = Color(0xFFDCEBD8)), // sage
    CardHue(light = Color(0xFFDCD2EC), lightOn = Color(0xFF261F3A), dark = Color(0xFF362D4D), darkOn = Color(0xFFE6DEF5)), // lavender
    CardHue(light = Color(0xFFE2D4BE), lightOn = Color(0xFF332A18), dark = Color(0xFF473B27), darkOn = Color(0xFFEFE2CB)), // tan
    CardHue(light = Color(0xFFEFE1BE), lightOn = Color(0xFF362F15), dark = Color(0xFF4D4324), darkOn = Color(0xFFF5EACB)), // cream
    CardHue(light = Color(0xFFC6DCE6), lightOn = Color(0xFF17282E), dark = Color(0xFF263B42), darkOn = Color(0xFFD6EAF2)), // powder blue
    CardHue(light = Color(0xFFE8CFDA), lightOn = Color(0xFF331E27), dark = Color(0xFF4A2E3A), darkOn = Color(0xFFF3DEE8))  // dusty pink
)

/** Deterministic per-font hue so a card's color stays stable across recompositions and restarts. */
fun cardHueFor(fontId: String): CardHue {
    val h = fontId.hashCode().let { if (it < 0) -it else it }
    return CardHues[h % CardHues.size]
}
