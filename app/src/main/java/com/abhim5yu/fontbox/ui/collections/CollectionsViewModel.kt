package com.abhim5yu.fontbox.ui.collections

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhim5yu.fontbox.data.local.CollectionEntity
import com.abhim5yu.fontbox.data.repository.CollectionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CollectionsUiState(val collections: List<CollectionEntity> = emptyList())

@HiltViewModel
class CollectionsViewModel @Inject constructor(
    private val repository: CollectionRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CollectionsUiState())
    val state: StateFlow<CollectionsUiState> = _state.asStateFlow()

    init {
        repository.collections.onEach { list -> _state.update { it.copy(collections = list) } }.launchIn(viewModelScope)
    }

    fun onCreate(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch { repository.create(name.trim()) }
    }

    fun onDelete(id: String) = viewModelScope.launch { repository.delete(id) }
}
