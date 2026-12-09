package com.abhim5yu.fontbox.ui.update

import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhim5yu.fontbox.data.repository.ReleaseInfo
import com.abhim5yu.fontbox.data.repository.UpdateCheckResult
import com.abhim5yu.fontbox.data.repository.UpdateRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

sealed interface UpdateStatus {
    object Idle : UpdateStatus
    object Checking : UpdateStatus
    object UpToDate : UpdateStatus
    data class Available(val release: ReleaseInfo) : UpdateStatus
    data class Downloading(val progress: Float) : UpdateStatus
    data class ReadyToInstall(val file: File) : UpdateStatus
    data class Error(val message: String) : UpdateStatus
}

data class UpdateUiState(
    val installedTag: String,
    val status: UpdateStatus = UpdateStatus.Idle
)

@HiltViewModel
class UpdateViewModel @Inject constructor(
    private val repository: UpdateRepository
) : ViewModel() {

    private val _state = MutableStateFlow(UpdateUiState(installedTag = repository.installedTag))
    val state: StateFlow<UpdateUiState> = _state.asStateFlow()

    fun onCheck() {
        _state.update { it.copy(status = UpdateStatus.Checking) }
        viewModelScope.launch {
            when (val result = repository.checkForUpdate()) {
                is UpdateCheckResult.Available -> _state.update { it.copy(status = UpdateStatus.Available(result.release)) }
                UpdateCheckResult.UpToDate -> _state.update { it.copy(status = UpdateStatus.UpToDate) }
                is UpdateCheckResult.Error -> _state.update { it.copy(status = UpdateStatus.Error(result.message)) }
            }
        }
    }

    fun onDownload(release: ReleaseInfo) {
        viewModelScope.launch {
            _state.update { it.copy(status = UpdateStatus.Downloading(0f)) }
            repository.download(release) { progress ->
                _state.update { it.copy(status = UpdateStatus.Downloading(progress)) }
            }.onSuccess { file ->
                repository.verifyPackage(file)
                    .onSuccess { _state.update { it.copy(status = UpdateStatus.ReadyToInstall(file)) } }
                    .onFailure { e -> _state.update { it.copy(status = UpdateStatus.Error(e.message ?: "Verification failed")) } }
            }.onFailure { e ->
                _state.update { it.copy(status = UpdateStatus.Error(e.message ?: "Download failed")) }
            }
        }
    }

    fun installIntentFor(file: File): Intent {
        val uri: Uri = repository.contentUriFor(file)
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun canRequestInstallPackages(): Boolean = repository.canRequestInstallPackages()

    fun onReset() = _state.update { it.copy(status = UpdateStatus.Idle) }
}
