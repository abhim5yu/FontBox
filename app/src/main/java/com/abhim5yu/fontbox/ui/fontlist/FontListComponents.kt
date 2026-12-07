package com.abhim5yu.fontbox.ui.fontlist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abhim5yu.fontbox.data.local.FontEntity
import com.abhim5yu.fontbox.ui.components.BentoCard
import kotlin.math.roundToInt

@Composable
fun HeroRow(total: Int, favorites: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
        BentoCard(modifier = Modifier.weight(2f), tonal = true) {
            Column {
                Text("Saved fonts", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                Text("$total", style = MaterialTheme.typography.headlineSmall.copy(fontSize = 36.sp, fontWeight = FontWeight.ExtraBold))
            }
        }
        BentoCard(modifier = Modifier.weight(1f)) {
            Column {
                Text("Favorites", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                Text("$favorites", style = MaterialTheme.typography.headlineSmall.copy(fontSize = 28.sp, fontWeight = FontWeight.Bold))
            }
        }
    }
}

@Composable
fun PreviewCard(
    text: String,
    onTextChange: (String) -> Unit,
    onClear: () -> Unit,
    sizeSp: Float,
    onSizeChange: (Float) -> Unit
) {
    BentoCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Live preview", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedTextField(
                value = text,
                onValueChange = onTextChange,
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                shape = RoundedCornerShape(16.dp),
                trailingIcon = {
                    IconButton(onClick = onClear) { Icon(Icons.Rounded.Close, contentDescription = "Clear preview text") }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Tt", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Slider(
                    value = sizeSp,
                    onValueChange = onSizeChange,
                    valueRange = 14f..80f,
                    modifier = Modifier.width(0.dp).fillMaxWidth(1f).let { Modifier }.let { androidx.compose.foundation.layout.Box(Modifier) ; Modifier }.let { Modifier },
                    colors = SliderDefaults.colors(
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        thumbColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.surfaceContainer) {
                    Text("${sizeSp.roundToInt()} px", modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun SearchFilterBar(
    query: String,
    onQueryChange: (String) -> Unit,
    showPanel: Boolean,
    onToggle: () -> Unit,
    sortOrder: SortOrder,
    onSortChange: (SortOrder) -> Unit,
    filterMode: FilterMode,
    onFilterChange: (FilterMode) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth().let { Modifier.fillMaxWidth(1f) },
                placeholder = { Text("Search fonts") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) { Icon(Icons.Rounded.Close, contentDescription = "Clear search") }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )
            FilledTonalIconButton(onClick = onToggle, shape = RoundedCornerShape(14.dp)) {
                Icon(Icons.Rounded.Tune, contentDescription = "Sort and filter")
            }
        }
        if (showPanel) {
            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(Modifier.fillMaxWidth()) {
                        Text("Sort", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(6.dp))
                        SegmentedChips(
                            options = listOf("Name" to SortOrder.NAME, "Size" to SortOrder.SIZE),
                            selected = sortOrder,
                            onSelect = onSortChange
                        )
                        Spacer(Modifier.height(12.dp))
                        Text("Show", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(6.dp))
                        SegmentedChips(
                            options = listOf("All" to FilterMode.ALL, "Favorites" to FilterMode.FAVORITES),
                            selected = filterMode,
                            onSelect = onFilterChange
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun <T> SegmentedChips(options: List<Pair<String, T>>, selected: T, onSelect: (T) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (label, value) ->
            FilterChip(
                selected = value == selected,
                onClick = { onSelect(value) },
                label = { Text(label) },
                shape = RoundedCornerShape(50)
            )
        }
    }
}

@Composable
fun FontCard(
    font: FontEntity,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRename: (String) -> Unit,
    onDelete: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    BentoCard(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.fillMaxWidth(0.62f).clickable(onClick = onClick)) {
                Text(font.name, style = MaterialTheme.typography.titleMedium, maxLines = 2)
                Spacer(Modifier.height(4.dp))
                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.surfaceContainer) {
                    Text(
                        "${font.fileName.substringAfterLast('.').uppercase()} \u2022 ${(font.sizeBytes / 1024).coerceAtLeast(1)} KB",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    if (font.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    contentDescription = "Favorite",
                    tint = if (font.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = "Options for ${font.name}")
                }
                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                    DropdownMenuItem(text = { Text("Rename") }, onClick = { showMenu = false; showRenameDialog = true })
                    DropdownMenuItem(text = { Text("Delete") }, onClick = { showMenu = false; showDeleteConfirm = true })
                }
            }
        }
    }

    if (showRenameDialog) {
        var name by remember { mutableStateOf(font.name) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            confirmButton = { TextButton(onClick = { onRename(name); showRenameDialog = false }) { Text("Save") } },
            dismissButton = { TextButton(onClick = { showRenameDialog = false }) { Text("Cancel") } },
            title = { Text("Rename font") },
            text = { OutlinedTextField(value = name, onValueChange = { name = it }, singleLine = true) }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            confirmButton = { TextButton(onClick = { onDelete(); showDeleteConfirm = false }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") } },
            title = { Text("Delete ${font.name}?") },
            text = { Text("This cannot be undone.") }
        )
    }
}

@Composable
fun EmptyState(hasAnyFonts: Boolean) {
    BentoCard(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                Box(modifier = Modifier.size(72.dp), contentAlignment = Alignment.Center) {
                    Text("Aa", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold))
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                if (hasAnyFonts) "No fonts match your search or filter." else "No fonts saved yet",
                style = MaterialTheme.typography.titleMedium
            )
            if (!hasAnyFonts) {
                Spacer(Modifier.height(4.dp))
                Text(
                    "Tap Add font to import TTF, OTF, WOFF or WOFF2 files.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
