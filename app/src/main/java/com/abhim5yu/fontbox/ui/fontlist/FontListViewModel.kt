package com.abhim5yu.fontbox.ui.fontlist

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhim5yu.fontbox.data.local.FontEntity
import com.abhim5yu.fontbox.data.repository.FontRepository
import com.abhim5yu.fontbox.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FontListViewModel @Inject constructor(
    private val repository: FontRepository,
    private val settings: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(FontListUiState())
    val state: StateFlow<FontListUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val defaultText = settings.defaultPreviewText.first()
            if (!defaultText.isNullOrBlank()) _state.update { it.copy(previewText = defaultText) }
        }
        viewModelScope.launch {
            repository.fonts.collect { list ->
                _state.update { it.copy(fonts = list, isLoading = false) }
            }
        }
    }

    fun onImport(uris: List<Uri>) {
        viewModelScope.launch {
            var added = 0
            val failures = mutableListOf<String>()
            uris.forEach { uri ->
                repository.importFont(uri)
                    .onSuccess { added++ }
                    .onFailure { failures += it.message ?: "Unknown error" }
            }
            val msg = buildString {
                append("Added $added of ${uris.size}.")
                if (failures.isNotEmpty()) append(" Could not add: ${failures.joinToString()}")
            }
            _state.update { it.copy(message = msg, isError = failures.isNotEmpty()) }
        }
    }

    fun onImportZip(uri: Uri) {
        viewModelScope.launch {
            repository.importZip(uri)
                .onSuccess { imported -> _state.update { it.copy(message = "Imported ${imported.size} font(s) from the zip.") } }
                .onFailure { e -> _state.update { it.copy(message = e.message, isError = true) } }
        }
    }

    fun onSearchChange(query: String) = _state.update { it.copy(searchQuery = query) }
    fun onSortChange(sort: SortOrder) = _state.update { it.copy(sortOrder = sort) }
    fun onFilterChange(filter: FilterMode) = _state.update { it.copy(filterMode = filter) }
    fun onPreviewTextChange(text: String) = _state.update { it.copy(previewText = text) }
    fun onPreviewSizeChange(size: Float) = _state.update { it.copy(previewSizeSp = size) }
    fun onClearPreviewText() = _state.update { it.copy(previewText = "") }
    fun onMessageShown() = _state.update { it.copy(message = null, isError = false) }

    fun onToggleFavorite(font: FontEntity) = viewModelScope.launch { repository.toggleFavorite(font) }

    fun onRename(font: FontEntity, newName: String) = viewModelScope.launch {
        if (newName.isNotBlank()) repository.rename(font.id, newName.trim())
    }

    fun onDelete(font: FontEntity) = viewModelScope.launch { repository.delete(font) }
}
