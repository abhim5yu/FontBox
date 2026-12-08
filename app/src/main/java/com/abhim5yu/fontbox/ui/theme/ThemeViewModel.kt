package com.abhim5yu.fontbox.ui.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhim5yu.fontbox.data.repository.AppThemeMode
import com.abhim5yu.fontbox.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** Tiny, screen-independent ViewModel so MainActivity can apply the saved theme mode at the root. */
@HiltViewModel
class ThemeViewModel @Inject constructor(
    settings: SettingsRepository
) : ViewModel() {
    val themeMode: StateFlow<AppThemeMode> = settings.themeMode.stateIn(
        viewModelScope, SharingStarted.Eagerly, AppThemeMode.SYSTEM
    )
}
