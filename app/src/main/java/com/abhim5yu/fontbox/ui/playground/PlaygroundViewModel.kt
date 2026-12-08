package com.abhim5yu.fontbox.ui.playground

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhim5yu.fontbox.data.local.FontEntity
import com.abhim5yu.fontbox.data.repository.FontRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class PlaygroundUiState(
    val fonts: List<FontEntity> = emptyList(),
    val headingFontId: String? = null,
    val bodyFontId: String? = null,
    val headingText: String = "Design with confidence",
    val bodyText: String = "Pairing two fonts well is about contrast and rhythm \u2014 a bold heading next to a calm, readable body text.",
    val lineHeightMultiplier: Float = 1.3f,
    val letterSpacingSp: Float = 0f,
    val variableWeight: Float = 400f
) {
    val headingFont: FontEntity? get() = fonts.find { it.id == headingFontId } ?: fonts.firstOrNull()
    val bodyFont: FontEntity? get() = fonts.find { it.id == bodyFontId } ?: fonts.getOrNull(1) ?: fonts.firstOrNull()
}

@HiltViewModel
class PlaygroundViewModel @Inject constructor(
    repository: FontRepository
) : ViewModel() {

    private val _state = MutableStateFlow(PlaygroundUiState())
    val state: StateFlow<PlaygroundUiState> = _state.asStateFlow()

    init {
        repository.fonts.onEach { list -> _state.update { it.copy(fonts = list) } }.launchIn(viewModelScope)
    }

    fun onHeadingFontChange(id: String) = _state.update { it.copy(headingFontId = id) }
    fun onBodyFontChange(id: String) = _state.update { it.copy(bodyFontId = id) }
    fun onHeadingTextChange(text: String) = _state.update { it.copy(headingText = text) }
    fun onBodyTextChange(text: String) = _state.update { it.copy(bodyText = text) }
    fun onLineHeightChange(value: Float) = _state.update { it.copy(lineHeightMultiplier = value) }
    fun onLetterSpacingChange(value: Float) = _state.update { it.copy(letterSpacingSp = value) }
    fun onVariableWeightChange(value: Float) = _state.update { it.copy(variableWeight = value) }
}
