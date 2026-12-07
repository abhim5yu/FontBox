package com.abhim5yu.fontbox.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhim5yu.fontbox.data.local.FontDao
import com.abhim5yu.fontbox.data.local.FontEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FontDetailUiState(val font: FontEntity? = null)

@HiltViewModel
class FontDetailViewModel @Inject constructor(
    private val dao: FontDao
) : ViewModel() {
    private val _state = MutableStateFlow(FontDetailUiState())
    val state: StateFlow<FontDetailUiState> = _state.asStateFlow()

    fun load(id: String) {
        viewModelScope.launch {
            _state.value = FontDetailUiState(font = dao.getById(id))
        }
    }
}
