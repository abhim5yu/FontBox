package com.abhim5yu.fontbox

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.abhim5yu.fontbox.ui.navigation.FontBoxNavHost
import com.abhim5yu.fontbox.ui.theme.FontBoxTheme
import com.abhim5yu.fontbox.worker.FontMaintenanceWorker
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        FontMaintenanceWorker.schedule(applicationContext)
        setContent {
            FontBoxTheme {
                FontBoxNavHost()
            }
        }
    }
}
