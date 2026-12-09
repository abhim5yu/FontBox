package com.abhim5yu.fontbox.ui.settings

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings as SystemSettings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.abhim5yu.fontbox.data.repository.AppThemeMode
import com.abhim5yu.fontbox.ui.components.BentoCard
import com.abhim5yu.fontbox.ui.update.UpdateCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    val folderPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri -> uri?.let(viewModel::onFolderPicked) }

    val zipPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let(viewModel::onImportZip) }

    // API <=29: a normal runtime permission dialog is enough.
    val legacyStoragePermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> if (granted) viewModel.onAutoImportToggled(true) }

    // API 30+: "All files access" can only be granted from system Settings, never a
    // normal permission dialog — this just sends the user there and re-checks on return.
    val allFilesAccessLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (Environment.isExternalStorageManager()) viewModel.onAutoImportToggled(true)
    }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onMessageShown()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Back") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            UpdateCard()

            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Theme", style = MaterialTheme.typography.titleMedium)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(AppThemeMode.SYSTEM to "System", AppThemeMode.LIGHT to "Light", AppThemeMode.DARK to "Dark").forEach { (mode, label) ->
                            if (state.themeMode == mode) {
                                FilledTonalButton(onClick = { viewModel.onThemeModeChange(mode) }, modifier = Modifier.weight(1f)) { Text(label) }
                            } else {
                                OutlinedButton(onClick = { viewModel.onThemeModeChange(mode) }, modifier = Modifier.weight(1f)) { Text(label) }
                            }
                        }
                    }
                }
            }

            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Default specimen text", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Shown in Library when you haven't typed custom specimen text.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = state.defaultPreviewText,
                        onValueChange = viewModel::onDefaultPreviewTextChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("The quick brown fox jumps over the lazy dog.") }
                    )
                    FilledTonalButton(onClick = viewModel::onSaveDefaultPreviewText) { Text("Save") }
                }
            }

            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Storage", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${formatBytes(state.totalStorageBytes)} used by saved fonts",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Fonts folder", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (state.folderUri != null) "New imports are moved here instead of app storage."
                        else "Not set \u2014 imported fonts stay in app-private storage.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (state.folderUri != null) {
                        Text(
                            "Selected: ${state.folderDisplayName ?: "(name unavailable)"}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    FilledTonalButton(onClick = { folderPicker.launch(null) }) {
                        Text(if (state.folderUri == null) "Choose folder" else "Change folder")
                    }
                }
            }

            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Import a zip of fonts", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Every TTF, OTF, WOFF or WOFF2 file inside the zip is imported; anything else inside it is skipped.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FilledTonalButton(onClick = { zipPicker.launch(arrayOf("application/zip", "application/x-zip-compressed")) }) {
                        Text("Pick a .zip file")
                    }
                }
            }

            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text("Auto-import new downloads", style = MaterialTheme.typography.titleMedium)
                            Text(
                                buildString {
                                    append("Checks Downloads roughly every 15 min for new font files and zips of fonts.")
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                        append(" Needs \"All files access\" \u2014 you'll be sent to system Settings to grant it.")
                                    }
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = state.autoImportEnabled,
                            onCheckedChange = { enabled ->
                                when {
                                    !enabled -> viewModel.onAutoImportToggled(false)
                                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> {
                                        if (Environment.isExternalStorageManager()) {
                                            viewModel.onAutoImportToggled(true)
                                        } else {
                                            allFilesAccessLauncher.launch(
                                                Intent(
                                                    SystemSettings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                                                    Uri.fromParts("package", context.packageName, null)
                                                )
                                            )
                                        }
                                    }
                                    else -> legacyStoragePermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
                                }
                            }
                        )
                    }
                }
            }

            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Duplicate fonts", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Finds fonts with identical content, even if renamed, and keeps only the oldest copy.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FilledTonalButton(onClick = viewModel::onScanDuplicates) {
                        Text("Scan for duplicates")
                    }
                }
            }
        }
    }

    if (state.duplicateGroups.isNotEmpty()) {
        val groups = state.duplicateGroups
        val extraCount = groups.sumOf { it.size - 1 }
        AlertDialog(
            onDismissRequest = viewModel::onDismissDuplicates,
            confirmButton = {
                TextButton(onClick = viewModel::onRemoveDuplicates) { Text("Remove $extraCount") }
            },
            dismissButton = { TextButton(onClick = viewModel::onDismissDuplicates) { Text("Cancel") } },
            title = { Text("Found ${groups.size} duplicate group(s)") },
            text = { Text("$extraCount extra copy/copies will be removed, keeping the oldest import of each.") }
        )
    }
}

private fun formatBytes(bytes: Long): String = when {
    bytes >= 1_048_576 -> "%.1f MB".format(bytes / 1_048_576.0)
    bytes >= 1024 -> "%.0f KB".format(bytes / 1024.0)
    else -> "$bytes B"
}
