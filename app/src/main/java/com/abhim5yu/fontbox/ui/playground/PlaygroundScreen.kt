package com.abhim5yu.fontbox.ui.playground

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abhim5yu.fontbox.ui.theme.FontBoxTheme

@Composable
fun PlaygroundScreen(onBack: () -> Unit, viewModel: PlaygroundViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    PlaygroundContent(
        state = state,
        onBack = onBack,
        actions = PlaygroundActions(
            select = viewModel::select,
            setText = viewModel::setText,
            setTheme = viewModel::setTheme,
            update = viewModel::updateActive,
            shuffle = viewModel::shuffle
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlaygroundContent(state: PlaygroundUiState, onBack: () -> Unit, actions: PlaygroundActions) {
    val draft = state.draft
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Playground") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = draft.theme.background,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth().weight(1f)
            ) {
                Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
                    draft.layers.forEach { layer -> key(layer.id) { LayerField(layer, draft, actions) } }
                }
            }
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) { PlaygroundControls(state, actions) }
        }
    }
}

@Composable
private fun LayerField(layer: TextLayerState, draft: Draft, actions: PlaygroundActions) {
    val selected = draft.activeId == layer.id
    val color = draft.theme.content
    Column(Modifier.fillMaxWidth().clickable { actions.select(layer.id) }.padding(vertical = 8.dp)) {
        Text(
            layer.label + (if (selected) " • editing" else "") + (if (layer.isLocked) " • locked" else ""),
            color = color,
            style = MaterialTheme.typography.labelMedium
        )
        BasicTextField(
            value = layer.text,
            onValueChange = { actions.setText(layer.id, it) },
            textStyle = TextStyle(
                color = color,
                fontFamily = FontCache.get(layer.fontPath, layer.fontWeight),
                fontWeight = FontWeight(layer.fontWeight),
                fontSynthesis = FontSynthesis.None,
                fontSize = layer.fontSizeSp.sp,
                lineHeight = (layer.fontSizeSp * layer.lineHeightMultiplier).sp,
                letterSpacing = layer.letterSpacingEm.em,
                textAlign = when (layer.align) {
                    LayerAlign.Left -> TextAlign.Left
                    LayerAlign.Center -> TextAlign.Center
                    LayerAlign.Right -> TextAlign.Right
                }
            ),
            visualTransformation = caseTransform(layer.textCase),
            cursorBrush = SolidColor(color),
            modifier = Modifier.fillMaxWidth().onFocusChanged { if (it.isFocused) actions.select(layer.id) }
        )
    }
}

/** Display only, one char for one char, so cursor offsets stay valid. */
private fun caseTransform(case: TextCase) = VisualTransformation { source ->
    val raw = source.text
    val shown = when (case) {
        TextCase.Normal -> raw
        TextCase.Upper -> String(CharArray(raw.length) { raw[it].uppercaseChar() })
        TextCase.Title -> String(CharArray(raw.length) {
            if (it == 0 || raw[it - 1].isWhitespace()) raw[it].titlecaseChar() else raw[it].lowercaseChar()
        })
    }
    TransformedText(AnnotatedString(shown), OffsetMapping.Identity)
}

@Preview(showBackground = true, name = "Light")
@Preview(showBackground = true, name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PlaygroundPreview() {
    FontBoxTheme {
        PlaygroundContent(
            state = PlaygroundUiState(fonts = FontsState.Success(emptyList())),
            onBack = {},
            actions = PlaygroundActions({}, { _, _ -> }, {}, {}, {})
        )
    }
}
