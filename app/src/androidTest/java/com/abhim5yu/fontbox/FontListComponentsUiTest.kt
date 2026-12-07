package com.abhim5yu.fontbox

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.abhim5yu.fontbox.ui.fontlist.EmptyState
import com.abhim5yu.fontbox.ui.theme.FontBoxTheme
import org.junit.Rule
import org.junit.Test

class FontListComponentsUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun emptyState_showsOnboardingCopy_whenNoFontsSaved() {
        composeRule.setContent {
            FontBoxTheme { EmptyState(hasAnyFonts = false) }
        }
        composeRule.onNodeWithText("No fonts saved yet").assertIsDisplayed()
    }

    @Test
    fun emptyState_showsNoMatchCopy_whenFilteredOut() {
        composeRule.setContent {
            FontBoxTheme { EmptyState(hasAnyFonts = true) }
        }
        composeRule.onNodeWithText("No fonts match your search or filter.").assertIsDisplayed()
    }
}
