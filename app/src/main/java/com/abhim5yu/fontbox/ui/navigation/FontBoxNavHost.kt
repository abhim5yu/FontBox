package com.abhim5yu.fontbox.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.abhim5yu.fontbox.ui.detail.FontDetailScreen
import com.abhim5yu.fontbox.ui.fontlist.FontListScreen
import com.abhim5yu.fontbox.ui.playground.PlaygroundScreen
import com.abhim5yu.fontbox.ui.settings.SettingsScreen

@Composable
fun FontBoxNavHost() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = FontList) {
        composable<FontList> {
            FontListScreen(
                onOpenFont = { id -> navController.navigate(FontDetail(id)) },
                onOpenSettings = { navController.navigate(Settings) },
                onOpenPlayground = { navController.navigate(Playground) }
            )
        }
        composable<FontDetail> { backStackEntry ->
            val detail = backStackEntry.toRoute<FontDetail>()
            FontDetailScreen(fontId = detail.fontId, onBack = { navController.popBackStack() })
        }
        composable<Settings> {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
        composable<Playground> {
            PlaygroundScreen(onBack = { navController.popBackStack() })
        }
    }
}
