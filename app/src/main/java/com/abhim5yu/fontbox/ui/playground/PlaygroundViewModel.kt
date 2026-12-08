package com.abhim5yu.fontbox.ui.playground

import android.graphics.Typeface
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhim5yu.fontbox.data.local.FontDao
import com.abhim5yu.fontbox.ui.theme.CanvasTheme
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
enum class TextCase(val label: String) { Normal("Normal"), Upper("UPPERCASE"), Title("Title Case") }

@Serializable
enum class LayerAlign(val label: String) { Left("Left"), Center("Center"), Right("Right") }

@Serializable
data class TextLayerState(
    val id: String,
    val label: String,
    val text: String,
    val fontPath: String? = null,
    val fontSizeSp: Float = 24f,
    val fontWeight: Int = 400,
    val letterSpacingEm: Float = 0f,
    val lineHeightMultiplier: Float = 1.2f,
    val align: LayerAlign = LayerAlign.Left,
    val textCase: TextCase = TextCase.Normal,
    val isLocked: Boolean = false
)

@Serializable
data class Draft(
    val layers: List<TextLayerState> = listOf(
        TextLayerState("h", "Headline", "Type with character", fontSizeSp = 36f, fontWeight = 700),
        TextLayerState("s", "Subheading", "Pair fonts that work together", fontSizeSp = 22f),
        TextLayerState("b", "Body", "The quick brown fox jumps over the lazy dog. 0123456789", fontSizeSp = 16f, lineHeightMultiplier = 1.5f)
    ),
    val activeId: String = "h",
    val theme: CanvasTheme = CanvasTheme.Light
) {
    val active: TextLayerState get() = layers.first { it.id == activeId }
}

data class FontOption(val name: String, val path: String)

sealed interface FontsState {
    data object Loading : FontsState
    data class Success(val fonts: List<FontOption>) : FontsState
    data object Error : FontsState
}

data class PlaygroundUiState(val draft: Draft = Draft(), val fonts: FontsState = FontsState.Loading)

@HiltViewModel
class PlaygroundViewModel @Inject constructor(
    dao: FontDao,
    private val saved: SavedStateHandle
) : ViewModel() {
    private val restored = saved.get<String>(KEY)
        ?.let { runCatching { Json.decodeFromString<Draft>(it) }.getOrNull() }
    private val _state = MutableStateFlow(PlaygroundUiState(draft = restored ?: Draft()))
    val state = _state.asStateFlow()
    private val checked = HashMap<String, Boolean>()

    init {
        viewModelScope.launch {
            dao.observeAll()
                .map<_, FontsState> { list ->
                    // Parse off the main thread; corrupt or unsupported files are left out
                    FontsState.Success(
                        list.filter { isUsable(File(it.filePath)) }
                            .map { FontOption(it.name, it.filePath) }
                    )
                }
                .flowOn(Dispatchers.IO)
                .catch { emit(FontsState.Error) }
                .collect { fonts -> _state.update { it.copy(fonts = fonts) } }
        }
    }

    private fun isUsable(file: File): Boolean =
        file.extension.lowercase() in setOf("ttf", "otf") && file.isFile &&
            checked.getOrPut("${file.path}_${file.lastModified()}") {
                runCatching { Typeface.Builder(file).build() != null }.getOrDefault(false)
            }

    private fun edit(change: (Draft) -> Draft) {
        _state.update { it.copy(draft = change(it.draft)) }
        saved[KEY] = Json.encodeToString(_state.value.draft)
    }

    private fun editLayer(id: String, change: (TextLayerState) -> TextLayerState) =
        edit { d -> d.copy(layers = d.layers.map { if (it.id == id) change(it) else it }) }

    fun select(id: String) = edit { it.copy(activeId = id) }
    fun setTheme(theme: CanvasTheme) = edit { it.copy(theme = theme) }
    fun setText(id: String, text: String) = editLayer(id) { it.copy(text = text) }
    fun updateActive(change: (TextLayerState) -> TextLayerState) =
        editLayer(_state.value.draft.activeId, change)

    fun shuffle() {
        val paths = (_state.value.fonts as? FontsState.Success)?.fonts?.map { it.path }.orEmpty()
        if (paths.isEmpty()) return
        edit { d ->
            d.copy(layers = d.layers.map { layer ->
                if (layer.isLocked) layer
                else layer.copy(fontPath = paths.filter { it != layer.fontPath }.ifEmpty { paths }.random())
            })
        }
    }

    private companion object {
        const val KEY = "draft"
    }
}
