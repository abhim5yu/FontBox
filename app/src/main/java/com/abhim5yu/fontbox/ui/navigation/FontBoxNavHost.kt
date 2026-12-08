package com.abhim5yu.fontbox.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.abhim5yu.fontbox.ui.collections.CollectionDetailScreen
import com.abhim5yu.fontbox.ui.collections.CollectionsScreen
import com.abhim5yu.fontbox.ui.detail.FontDetailScreen
import com.abhim5yu.fontbox.ui.fontlist.FontListScreen
import com.abhim5yu.fontbox.ui.playground.PlaygroundScreen
import com.abhim5yu.fontbox.ui.settings.SettingsScreen

private data class BottomTab(val route: Any, val label: String, val icon: @Composable () -> Unit)

@Composable
fun FontBoxNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val tabs = listOf(
        BottomTab(FontList, "Library") { Icon(Icons.Rounded.LibraryBooks, contentDescription = null) },
        BottomTab(Playground, "Playground") { Icon(Icons.Rounded.Tune, contentDescription = null) },
        BottomTab(Collections, "Collections") { Icon(Icons.Rounded.Folder, contentDescription = null) },
        BottomTab(Settings, "Settings") { Icon(Icons.Rounded.Settings, contentDescription = null) }
    )
    val showBottomBar = tabs.any { tab -> currentDestination?.hasRoute(tab.route::class) == true }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentDestination?.hasRoute(tab.route::class) == true,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = tab.icon,
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = FontList,
            modifier = Modifier.padding(bottom = padding.calculateBottomPadding())
        ) {
            composable<FontList> {
                FontListScreen(onOpenFont = { id -> navController.navigate(FontDetail(id)) })
            }
            composable<FontDetail> { entry ->
                val detail = entry.toRoute<FontDetail>()
                FontDetailScreen(fontId = detail.fontId, onBack = { navController.popBackStack() })
            }
            composable<Playground> { PlaygroundScreen() }
            composable<Collections> {
                CollectionsScreen(onOpenCollection = { id -> navController.navigate(CollectionDetail(id)) })
            }
            composable<CollectionDetail> { entry ->
                val detail = entry.toRoute<CollectionDetail>()
                CollectionDetailScreen(collectionId = detail.collectionId, onBack = { navController.popBackStack() })
            }
            composable<Settings> { SettingsScreen(onBack = { navController.popBackStack() }) }
        }
    }
}
