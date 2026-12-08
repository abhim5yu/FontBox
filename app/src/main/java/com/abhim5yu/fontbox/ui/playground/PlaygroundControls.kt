package com.abhim5yu.fontbox.ui.playground

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.abhim5yu.fontbox.ui.theme.CanvasTheme
import kotlin.math.roundToInt

class PlaygroundActions(
    val select: (String) -> Unit,
    val setText: (String, String) -> Unit,
    val setTheme: (CanvasTheme) -> Unit,
    val update: ((TextLayerState) -> TextLayerState) -> Unit,
    val shuffle: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaygroundControls(state: PlaygroundUiState, actions: PlaygroundActions) {
    val layer = state.draft.active
    val fonts = (state.fonts as? FontsState.Success)?.fonts.orEmpty()

    ChipRow(CanvasTheme.entries, state.draft.theme, { it.label }, actions.setTheme)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = actions.shuffle, enabled = fonts.isNotEmpty()) { Text("Shuffle Fonts") }
        FilterChip(
            selected = layer.isLocked,
            onClick = { actions.update { it.copy(isLocked = !it.isLocked) } },
            label = { Text(if (layer.isLocked) "${layer.label} locked" else "Lock ${layer.label}") }
        )
    }

    when {
        state.fonts is FontsState.Loading -> LinearProgressIndicator(Modifier.fillMaxWidth())
        state.fonts is FontsState.Error -> Text("Could not load fonts. Go back and try again.")
        fonts.isEmpty() -> Text("No TTF or OTF fonts yet. Add one from the font list.")
    }
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(listOf<FontOption?>(null) + fonts, key = { it?.path ?: "default" }) { option ->
            FilterChip(
                selected = layer.fontPath == option?.path,
                onClick = { actions.update { it.copy(fontPath = option?.path) } },
                label = { Text(option?.name ?: "Default", fontFamily = FontCache.get(option?.path)) }
            )
        }
    }

    LabeledSlider("Size: ${layer.fontSizeSp.roundToInt()} sp", layer.fontSizeSp, 10f..72f) { v ->
        actions.update { it.copy(fontSizeSp = v) }
    }
    LabeledSlider("Line height: %.2f×".format(layer.lineHeightMultiplier), layer.lineHeightMultiplier, 0.8f..2.2f) { v ->
        actions.update { it.copy(lineHeightMultiplier = v) }
    }
    LabeledSlider("Letter spacing: %.2f em".format(layer.letterSpacingEm), layer.letterSpacingEm, -0.05f..0.3f) { v ->
        actions.update { it.copy(letterSpacingEm = v) }
    }
    LabeledSlider("Weight: ${layer.fontWeight} (variable fonts)", layer.fontWeight.toFloat(), 100f..900f, steps = 31) { v ->
        actions.update { it.copy(fontWeight = (v / 25).roundToInt() * 25) }
    }

    ChipRow(LayerAlign.entries, layer.align, { it.label }) { a -> actions.update { it.copy(align = a) } }
    ChipRow(TextCase.entries, layer.textCase, { it.label }) { c -> actions.update { it.copy(textCase = c) } }
}

@Composable
private fun LabeledSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
    onChange: (Float) -> Unit
) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Slider(value = value, onValueChange = onChange, valueRange = range, steps = steps)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> ChipRow(options: List<T>, selected: T, label: (T) -> String, onSelect: (T) -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            FilterChip(selected = option == selected, onClick = { onSelect(option) }, label = { Text(label(option)) })
        }
    }
}
