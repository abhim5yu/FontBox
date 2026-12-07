package com.abhim5yu.fontbox.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.abhim5yu.fontbox.ui.detail.FontDetailScreen
import com.abhim5yu.fontbox.ui.fontlist.FontListScreen

@Composable
fun FontBoxNavHost() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = FontBoxDestinations.LIST) {
        composable(FontBoxDestinations.LIST) {
            FontListScreen(onOpenFont = { id -> navController.navigate(FontBoxDestinations.detail(id)) })
        }
        composable(
            route = FontBoxDestinations.DETAIL,
            arguments = listOf(navArgument("fontId") { type = NavType.StringType })
        ) { backStackEntry ->
            val fontId = backStackEntry.arguments?.getString("fontId").orEmpty()
            FontDetailScreen(fontId = fontId, onBack = { navController.popBackStack() })
        }
    }
}
