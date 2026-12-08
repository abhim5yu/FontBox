package com.abhim5yu.fontbox.ui.playground

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Spacer
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.abhim5yu.fontbox.data.local.FontEntity
import com.abhim5yu.fontbox.ui.components.BentoCard
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaygroundScreen(viewModel: PlaygroundViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()

    Scaffold(topBar = { TopAppBar(title = { Text("Playground") }) }) { padding ->
        if (state.fonts.isEmpty()) {
            Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
                BentoCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Add at least one font in Library to try pairings here.")
                }
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                BentoCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Heading font", style = MaterialTheme.typography.titleMedium)
                        FontPicker(fonts = state.fonts, selected = state.headingFont, onSelect = { viewModel.onHeadingFontChange(it.id) })
                    }
                }
            }
            item {
                BentoCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Body font", style = MaterialTheme.typography.titleMedium)
                        FontPicker(fonts = state.fonts, selected = state.bodyFont, onSelect = { viewModel.onBodyFontChange(it.id) })
                    }
                }
            }
            item {
                BentoCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Line height: ${"%.1f".format(state.lineHeightMultiplier)}\u00d7", style = MaterialTheme.typography.bodyMedium)
                        Slider(value = state.lineHeightMultiplier, onValueChange = viewModel::onLineHeightChange, valueRange = 1f..2.2f)
                        Text("Letter spacing: ${"%.1f".format(state.letterSpacingSp)} sp", style = MaterialTheme.typography.bodyMedium)
                        Slider(value = state.letterSpacingSp, onValueChange = viewModel::onLetterSpacingChange, valueRange = 0f..8f)
                        Text("Weight: ${state.variableWeight.toInt()} (only visible on variable fonts)", style = MaterialTheme.typography.bodyMedium)
                        Slider(value = state.variableWeight, onValueChange = viewModel::onVariableWeightChange, valueRange = 100f..900f)
                    }
                }
            }
            item {
                val headingFamily = rememberVariableFamily(state.headingFont, state.variableWeight)
                val bodyFamily = rememberVariableFamily(state.bodyFont, state.variableWeight)
                BentoCard(modifier = Modifier.fillMaxWidth(), tonal = true) {
                    Column {
                        Text(
                            state.headingText,
                            fontFamily = headingFamily,
                            fontSize = 30.sp,
                            letterSpacing = state.letterSpacingSp.sp,
                            lineHeight = (30 * state.lineHeightMultiplier).sp
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            state.bodyText,
                            fontFamily = bodyFamily,
                            fontSize = 16.sp,
                            letterSpacing = state.letterSpacingSp.sp,
                            lineHeight = (16 * state.lineHeightMultiplier).sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun rememberVariableFamily(font: FontEntity?, weight: Float): FontFamily {
    return remember(font?.filePath, weight) {
        if (font == null) {
            FontFamily.Default
        } else {
            runCatching {
                FontFamily(
                    Font(
                        file = File(font.filePath),
                        variationSettings = FontVariation.Settings(FontVariation.weight(weight.toInt().coerceIn(1, 1000)))
                    )
                )
            }.getOrElse {
                runCatching { FontFamily(Font(File(font.filePath))) }.getOrDefault(FontFamily.Default)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FontPicker(fonts: List<FontEntity>, selected: FontEntity?, onSelect: (FontEntity) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    FilledTonalButton(onClick = { expanded = true }) {
        Text(selected?.name ?: "Choose a font")
    }
    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
        fonts.forEach { font ->
            DropdownMenuItem(text = { Text(font.name) }, onClick = { onSelect(font); expanded = false })
        }
    }
}
