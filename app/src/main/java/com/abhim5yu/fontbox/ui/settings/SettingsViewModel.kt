package com.abhim5yu.fontbox.ui.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhim5yu.fontbox.data.local.FontEntity
import com.abhim5yu.fontbox.data.repository.AppThemeMode
import com.abhim5yu.fontbox.data.repository.FontRepository
import com.abhim5yu.fontbox.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val folderUri: String? = null,
    val folderDisplayName: String? = null,
    val autoImportEnabled: Boolean = false,
    val duplicateGroups: List<List<FontEntity>> = emptyList(),
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val defaultPreviewText: String = "",
    val totalStorageBytes: Long = 0L,
    val message: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settings: SettingsRepository,
    private val repository: FontRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    init {
        settings.folderUri.combine(settings.folderDisplayName) { uri, name -> uri to name }
            .combine(settings.autoImportEnabled) { (uri, name), auto -> Triple(uri, name, auto) }
            .onEach { (uri, name, auto) -> _state.update { it.copy(folderUri = uri, folderDisplayName = name, autoImportEnabled = auto) } }
            .launchIn(viewModelScope)

        settings.themeMode.onEach { mode -> _state.update { it.copy(themeMode = mode) } }.launchIn(viewModelScope)
        settings.defaultPreviewText.onEach { text -> _state.update { it.copy(defaultPreviewText = text.orEmpty()) } }.launchIn(viewModelScope)
        repository.fonts.onEach { list -> _state.update { it.copy(totalStorageBytes = list.sumOf { f -> f.sizeBytes }) } }.launchIn(viewModelScope)
    }

    fun onFolderPicked(uri: Uri) = viewModelScope.launch { settings.setFolderUri(uri) }

    fun onAutoImportToggled(enabled: Boolean) = viewModelScope.launch { settings.setAutoImportEnabled(enabled) }

    fun onImportZip(uri: Uri) {
        viewModelScope.launch {
            repository.importZip(uri)
                .onSuccess { imported -> _state.update { it.copy(message = "Imported ${imported.size} font(s) from the zip.") } }
                .onFailure { e -> _state.update { it.copy(message = e.message) } }
        }
    }

    fun onScanDuplicates() {
        viewModelScope.launch {
            val groups = repository.findDuplicateGroups()
            _state.update { it.copy(duplicateGroups = groups, message = if (groups.isEmpty()) "No duplicates found." else null) }
        }
    }

    fun onRemoveDuplicates() {
        viewModelScope.launch {
            val removed = repository.removeDuplicates()
            _state.update { it.copy(duplicateGroups = emptyList(), message = "Removed $removed duplicate font(s).") }
        }
    }

    fun onDismissDuplicates() = _state.update { it.copy(duplicateGroups = emptyList()) }

    fun onThemeModeChange(mode: AppThemeMode) = viewModelScope.launch { settings.setThemeMode(mode) }

    fun onDefaultPreviewTextChange(text: String) = _state.update { it.copy(defaultPreviewText = text) }

    fun onSaveDefaultPreviewText() {
        val text = _state.value.defaultPreviewText
        viewModelScope.launch {
            settings.setDefaultPreviewText(text)
            _state.update { it.copy(message = "Saved default specimen text.") }
        }
    }

    fun onMessageShown() = _state.update { it.copy(message = null) }
}
