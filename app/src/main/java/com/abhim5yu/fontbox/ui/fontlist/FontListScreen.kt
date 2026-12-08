package com.abhim5yu.fontbox.ui.fontlist

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FontListScreen(
    onOpenFont: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPlayground: () -> Unit,
    viewModel: FontListViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showFilterPanel by remember { mutableStateOf(false) }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris -> if (uris.isNotEmpty()) viewModel.onImport(uris) }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onMessageShown()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                title = { Text("FontBox", fontWeight = FontWeight.ExtraBold) },
                actions = {
                    IconButton(onClick = onOpenPlayground) {
                        Icon(Icons.Rounded.TextFields, contentDescription = "Playground")
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Settings")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    importLauncher.launch(
                        arrayOf(
                            "font/ttf", "font/otf", "font/woff", "font/woff2",
                            "application/x-font-ttf", "application/octet-stream"
                        )
                    )
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(50),
                elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Add font")
            }
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 160.dp),
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 96.dp, top = 4.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(14.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(14.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                HeroRow(total = state.fonts.size, favorites = state.fonts.count { it.isFavorite })
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                PreviewCard(
                    text = state.previewText,
                    onTextChange = viewModel::onPreviewTextChange,
                    onClear = viewModel::onClearPreviewText,
                    sizeSp = state.previewSizeSp,
                    onSizeChange = viewModel::onPreviewSizeChange
                )
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                SearchFilterBar(
                    query = state.searchQuery,
                    onQueryChange = viewModel::onSearchChange,
                    showPanel = showFilterPanel,
                    onToggle = { showFilterPanel = !showFilterPanel },
                    sortOrder = state.sortOrder,
                    onSortChange = viewModel::onSortChange,
                    filterMode = state.filterMode,
                    onFilterChange = viewModel::onFilterChange
                )
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    "Saved fonts (${state.visibleFonts.size})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (state.visibleFonts.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    EmptyState(hasAnyFonts = state.fonts.isNotEmpty())
                }
            } else {
                items(state.visibleFonts, key = { it.id }) { font ->
                    FontCard(
                        font = font,
                        onClick = { onOpenFont(font.id) },
                        onToggleFavorite = { viewModel.onToggleFavorite(font) },
                        onRename = { viewModel.onRename(font, it) },
                        onDelete = { viewModel.onDelete(font) }
                    )
                }
            }
        }
    }
}
