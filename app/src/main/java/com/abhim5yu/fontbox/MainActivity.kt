package com.abhim5yu.fontbox

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.abhim5yu.fontbox.data.repository.AppThemeMode
import com.abhim5yu.fontbox.ui.navigation.FontBoxNavHost
import com.abhim5yu.fontbox.ui.theme.FontBoxTheme
import com.abhim5yu.fontbox.ui.theme.ThemeViewModel
import com.abhim5yu.fontbox.worker.FontMaintenanceWorker
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        FontMaintenanceWorker.schedule(applicationContext)
        setContent {
            val themeViewModel: ThemeViewModel = hiltViewModel()
            val mode by themeViewModel.themeMode.collectAsState()
            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (mode) {
                AppThemeMode.SYSTEM -> systemDark
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }
            FontBoxTheme(darkTheme = darkTheme) {
                FontBoxNavHost()
            }
        }
    }
}
