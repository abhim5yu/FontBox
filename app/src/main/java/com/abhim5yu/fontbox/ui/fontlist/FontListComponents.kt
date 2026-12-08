package com.abhim5yu.fontbox.ui.fontlist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abhim5yu.fontbox.data.local.FontEntity
import com.abhim5yu.fontbox.ui.components.BentoCard
import com.abhim5yu.fontbox.ui.theme.cardHueFor
import java.io.File

@Composable
fun SpecimenControls(
    text: String,
    onTextChange: (String) -> Unit,
    onClear: () -> Unit,
    sizeSp: Float,
    onSizeChange: (Float) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier.weight(1f),
            placeholder = { Text("Type custom specimen text\u2026") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            trailingIcon = {
                if (text.isNotEmpty()) {
                    IconButton(onClick = onClear) { Icon(Icons.Rounded.Close, contentDescription = "Clear specimen text") }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            )
        )
        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp)) {
                Text("${sizeSp.toInt()} PX", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 8.dp))
                IconButton(onClick = { onSizeChange((sizeSp - 2f).coerceAtLeast(14f)) }) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease specimen size")
                }
                IconButton(onClick = { onSizeChange((sizeSp + 2f).coerceAtMost(80f)) }) {
                    Icon(Icons.Rounded.Add, contentDescription = "Increase specimen size")
                }
            }
        }
    }
}

@Composable
fun PlainSearchField(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("Search fonts by name") },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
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
}

@Composable
fun FontSpecimenCard(
    font: FontEntity,
    previewText: String,
    previewSizeSp: Float,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val hue = remember(font.id) { cardHueFor(font.id) }
    val isDark = isSystemInDarkTheme()
    val background = if (isDark) hue.dark else hue.light
    val onBackground = if (isDark) hue.darkOn else hue.lightOn

    val family = remember(font.filePath) {
        runCatching { FontFamily(Font(File(font.filePath))) }.getOrNull() ?: FontFamily.Default
    }

    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = background,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    font.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = onBackground,
                    modifier = Modifier.weight(1f)
                )
                Surface(shape = RoundedCornerShape(50), color = onBackground.copy(alpha = 0.12f)) {
                    Text(
                        "${font.fileName.substringAfterLast('.').uppercase()} \u2022 ${(font.sizeBytes / 1024).coerceAtLeast(1)} KB",
                        style = MaterialTheme.typography.bodyMedium,
                        color = onBackground,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        if (font.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = "Favorite",
                        tint = onBackground
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                previewText.ifBlank { "The quick brown fox jumps over the lazy dog." },
                fontFamily = family,
                fontSize = previewSizeSp.sp,
                color = onBackground,
                maxLines = 3
            )
        }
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
                    "Tap + Add to import TTF, OTF, WOFF, WOFF2 files, or a zip of them.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
