package com.abhim5yu.fontbox.ui.fontlist

import com.abhim5yu.fontbox.data.local.FontEntity

enum class SortOrder { NAME, SIZE }
enum class FilterMode { ALL, FAVORITES }

data class FontListUiState(
    val fonts: List<FontEntity> = emptyList(),
    val searchQuery: String = "",
    val sortOrder: SortOrder = SortOrder.NAME,
    val filterMode: FilterMode = FilterMode.ALL,
    val previewText: String = "The quick brown fox jumps over the lazy dog. 0123456789",
    val previewSizeSp: Float = 28f,
    val isLoading: Boolean = true,
    val message: String? = null,
    val isError: Boolean = false
) {
    val visibleFonts: List<FontEntity>
        get() = fonts
            .filter { it.name.contains(searchQuery, ignoreCase = true) }
            .filter { filterMode == FilterMode.ALL || it.isFavorite }
            .sortedWith(
                compareByDescending<FontEntity> { it.isFavorite }
                    .then(
                        if (sortOrder == SortOrder.SIZE) compareByDescending { it.sizeBytes }
                        else compareBy { it.name.lowercase() }
                    )
            )
}
