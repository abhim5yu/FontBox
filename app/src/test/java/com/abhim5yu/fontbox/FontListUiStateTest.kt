package com.abhim5yu.fontbox

import com.abhim5yu.fontbox.data.local.FontEntity
import com.abhim5yu.fontbox.ui.fontlist.FilterMode
import com.abhim5yu.fontbox.ui.fontlist.FontListUiState
import com.abhim5yu.fontbox.ui.fontlist.SortOrder
import org.junit.Assert.assertEquals
import org.junit.Test

class FontListUiStateTest {

    private fun font(name: String, size: Long, fav: Boolean = false) =
        FontEntity(id = name, name = name, fileName = "$name.ttf", filePath = "/tmp/$name.ttf", sizeBytes = size, isFavorite = fav)

    @Test
    fun `visible fonts are filtered by search query`() {
        val state = FontListUiState(
            fonts = listOf(font("Inter", 1000), font("Roboto", 2000)),
            searchQuery = "int"
        )
        assertEquals(listOf("Inter"), state.visibleFonts.map { it.name })
    }

    @Test
    fun `favorites are shown first regardless of sort order`() {
        val state = FontListUiState(
            fonts = listOf(font("Alpha", 500), font("Zeta", 100, fav = true))
        )
        assertEquals(listOf("Zeta", "Alpha"), state.visibleFonts.map { it.name })
    }

    @Test
    fun `sort by size orders largest first within favorite groups`() {
        val state = FontListUiState(
            fonts = listOf(font("Small", 100), font("Large", 5000)),
            sortOrder = SortOrder.SIZE
        )
        assertEquals(listOf("Large", "Small"), state.visibleFonts.map { it.name })
    }

    @Test
    fun `favorites filter hides non-favorite fonts`() {
        val state = FontListUiState(
            fonts = listOf(font("Alpha", 100), font("Beta", 100, fav = true)),
            filterMode = FilterMode.FAVORITES
        )
        assertEquals(listOf("Beta"), state.visibleFonts.map { it.name })
    }
}
