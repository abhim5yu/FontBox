package com.abhim5yu.fontbox.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.abhim5yu.fontbox.ui.components.BentoCard
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FontDetailScreen(
    fontId: String,
    onBack: () -> Unit,
    viewModel: FontDetailViewModel = hiltViewModel()
) {
    LaunchedEffect(fontId) { viewModel.load(fontId) }
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.font?.name ?: "Font") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Back") }
                }
            )
        }
    ) { padding ->
        val font = state.font
        if (font == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        val family = remember(font.filePath) {
            runCatching { FontFamily(Font(File(font.filePath))) }.getOrNull() ?: FontFamily.Default
        }
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "The quick brown fox jumps over the lazy dog. 0123456789",
                    fontFamily = family,
                    fontSize = 32.sp
                )
            }
            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "ABCDEFGHIJKLMNOPQRSTUVWXYZ\nabcdefghijklmnopqrstuvwxyz\n0123456789 !?&@#\u20B9$%",
                    fontFamily = family,
                    fontSize = 22.sp,
                    lineHeight = 32.sp
                )
            }
            MaterialTheme
        }
    }
}
