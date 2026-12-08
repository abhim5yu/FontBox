package com.abhim5yu.fontbox.ui.fontlist

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FontListScreen(
    onOpenFont: (String) -> Unit,
    viewModel: FontListViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showSearch by remember { mutableStateOf(false) }
    var showAddMenu by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }

    val importFilesLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris -> if (uris.isNotEmpty()) viewModel.onImport(uris) }

    val importZipLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let(viewModel::onImportZip) }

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
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("FontBox", fontWeight = FontWeight.ExtraBold)
                        Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.surfaceContainer) {
                            Text(
                                "${state.fonts.size} Fonts",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { showSearch = !showSearch }) {
                        Icon(Icons.Rounded.Search, contentDescription = "Search fonts")
                    }
                    Box {
                        FilledTonalButton(onClick = { showAddMenu = true }) {
                            Icon(Icons.Rounded.Add, contentDescription = null)
                            Text(" Add")
                        }
                        DropdownMenu(expanded = showAddMenu, onDismissRequest = { showAddMenu = false }) {
                            DropdownMenuItem(
                                text = { Text("Add font files") },
                                onClick = {
                                    showAddMenu = false
                                    importFilesLauncher.launch(
                                        arrayOf(
                                            "font/ttf", "font/otf", "font/woff", "font/woff2",
                                            "application/x-font-ttf", "application/octet-stream"
                                        )
                                    )
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Add from zip") },
                                onClick = {
                                    showAddMenu = false
                                    importZipLauncher.launch(arrayOf("application/zip", "application/x-zip-compressed"))
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SpecimenControls(
                    text = state.previewText,
                    onTextChange = viewModel::onPreviewTextChange,
                    onClear = viewModel::onClearPreviewText,
                    sizeSp = state.previewSizeSp,
                    onSizeChange = viewModel::onPreviewSizeChange
                )
            }
            if (showSearch) {
                item {
                    PlainSearchField(query = state.searchQuery, onQueryChange = viewModel::onSearchChange)
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Box {
                        IconButton(onClick = { showSortMenu = true }) {
                            Icon(Icons.Rounded.MoreVert, contentDescription = "Sort and filter")
                        }
                        DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                            DropdownMenuItem(
                                text = { Text("Sort by name") },
                                onClick = { showSortMenu = false; viewModel.onSortChange(SortOrder.NAME) }
                            )
                            DropdownMenuItem(
                                text = { Text("Sort by size") },
                                onClick = { showSortMenu = false; viewModel.onSortChange(SortOrder.SIZE) }
                            )
                            DropdownMenuItem(
                                text = { Text(if (state.filterMode == FilterMode.FAVORITES) "Show all fonts" else "Show favorites only") },
                                onClick = {
                                    showSortMenu = false
                                    viewModel.onFilterChange(if (state.filterMode == FilterMode.FAVORITES) FilterMode.ALL else FilterMode.FAVORITES)
                                }
                            )
                        }
                    }
                }
            }
            if (state.visibleFonts.isEmpty()) {
                item { EmptyState(hasAnyFonts = state.fonts.isNotEmpty()) }
            } else {
                items(state.visibleFonts, key = { it.id }) { font ->
                    FontSpecimenCard(
                        font = font,
                        previewText = state.previewText,
                        previewSizeSp = state.previewSizeSp,
                        onClick = { onOpenFont(font.id) },
                        onToggleFavorite = { viewModel.onToggleFavorite(font) }
                    )
                }
            }
        }
    }
}
