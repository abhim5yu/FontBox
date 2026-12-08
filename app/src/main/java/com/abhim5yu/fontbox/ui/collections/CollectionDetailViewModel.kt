package com.abhim5yu.fontbox.ui.collections

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhim5yu.fontbox.data.local.CollectionEntity
import com.abhim5yu.fontbox.data.local.FontEntity
import com.abhim5yu.fontbox.data.repository.CollectionRepository
import com.abhim5yu.fontbox.data.repository.FontRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CollectionDetailUiState(
    val collection: CollectionEntity? = null,
    val allFonts: List<FontEntity> = emptyList()
) {
    val fontsInCollection: List<FontEntity>
        get() = collection?.fontIds?.let { ids -> allFonts.filter { it.id in ids } } ?: emptyList()
}

@HiltViewModel
class CollectionDetailViewModel @Inject constructor(
    private val collectionRepository: CollectionRepository,
    fontRepository: FontRepository
) : ViewModel() {

    private var collectionId: String = ""
    private val _state = MutableStateFlow(CollectionDetailUiState())
    val state: StateFlow<CollectionDetailUiState> = _state.asStateFlow()

    init {
        fontRepository.fonts.onEach { list -> _state.update { it.copy(allFonts = list) } }.launchIn(viewModelScope)
    }

    fun load(id: String) {
        if (collectionId == id) return
        collectionId = id
        collectionRepository.collections.onEach { all ->
            _state.update { it.copy(collection = all.find { c -> c.id == id }) }
        }.launchIn(viewModelScope)
    }

    fun onAddFont(fontId: String) = viewModelScope.launch { collectionRepository.addFont(collectionId, fontId) }
    fun onRemoveFont(fontId: String) = viewModelScope.launch { collectionRepository.removeFont(collectionId, fontId) }
}
