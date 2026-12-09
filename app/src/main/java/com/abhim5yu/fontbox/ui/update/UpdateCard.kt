package com.abhim5yu.fontbox.ui.update

import android.content.Intent
import android.net.Uri
import android.provider.Settings as SystemSettings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.abhim5yu.fontbox.ui.components.BentoCard

@Composable
fun UpdateCard(viewModel: UpdateViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()

    val installPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        val status = state.status
        if (viewModel.canRequestInstallPackages() && status is UpdateStatus.ReadyToInstall) {
            context.startActivity(viewModel.installIntentFor(status.file))
        }
    }

    BentoCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("App updates", style = MaterialTheme.typography.titleMedium)
            Text(
                "Installed build: ${state.installedTag}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            when (val status = state.status) {
                UpdateStatus.Idle -> {
                    FilledTonalButton(onClick = viewModel::onCheck) { Text("Check for updates") }
                }
                UpdateStatus.Checking -> {
                    Text("Checking GitHub Releases\u2026", style = MaterialTheme.typography.bodyMedium)
                }
                UpdateStatus.UpToDate -> {
                    Text("You're on the latest release.", style = MaterialTheme.typography.bodyMedium)
                    FilledTonalButton(onClick = viewModel::onCheck) { Text("Check again") }
                }
                is UpdateStatus.Available -> {
                    Text("Update available: ${status.release.tagName}", style = MaterialTheme.typography.bodyMedium)
                    FilledTonalButton(onClick = { viewModel.onDownload(status.release) }) { Text("Download") }
                }
                is UpdateStatus.Downloading -> {
                    Text("Downloading\u2026 ${(status.progress * 100).toInt()}%", style = MaterialTheme.typography.bodyMedium)
                    LinearProgressIndicator(progress = { status.progress }, modifier = Modifier.fillMaxWidth())
                }
                is UpdateStatus.ReadyToInstall -> {
                    Text("Downloaded and verified. Ready to install.", style = MaterialTheme.typography.bodyMedium)
                    FilledTonalButton(onClick = {
                        if (viewModel.canRequestInstallPackages()) {
                            context.startActivity(viewModel.installIntentFor(status.file))
                        } else {
                            installPermissionLauncher.launch(
                                Intent(
                                    SystemSettings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                    Uri.parse("package:${context.packageName}")
                                )
                            )
                        }
                    }) { Text("Install update") }
                }
                is UpdateStatus.Error -> {
                    Text("Error: ${status.message}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                    FilledTonalButton(onClick = viewModel::onCheck) { Text("Try again") }
                }
            }
        }
    }
}
