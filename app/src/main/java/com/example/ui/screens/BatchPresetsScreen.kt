package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel

data class SocialPreset(
    val name: String,
    val ratioText: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val description: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatchPresetsScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    var selectedRatio by remember { mutableStateOf("1:1 Instagram") }
    var selectedFormat by remember { mutableStateOf("PNG Lossless") }
    var batchQueueCount by remember { mutableIntStateOf(3) }
    var isBatchProcessing by remember { mutableStateOf(false) }

    val presets = remember {
        listOf(
            SocialPreset("1:1 Instagram Post", "1:1 Aspect Ratio", Icons.Default.CropSquare, "Perfect square for feeds"),
            SocialPreset("9:16 Instagram Story / Reels", "9:16 Vertical", Icons.Default.CropPortrait, "Full vertical for Stories & TikTok"),
            SocialPreset("16:9 YouTube Thumbnail", "16:9 Landscape", Icons.Default.CropLandscape, "Standard widescreen video cover"),
            SocialPreset("WhatsApp Status / Story", "9:16 Full HD", Icons.Default.Chat, "Optimized mobile status format"),
            SocialPreset("Profile Avatar", "1:1 Square Circle", Icons.Default.AccountCircle, "Clean social profile photo")
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Batch Processing & Social Presets",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = "Process multiple watermarked photos at once and format them for social media platforms with 1 tap.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Social Media Preset Selector
        Text(
            text = "Target Social Media Format:",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        presets.forEach { preset ->
            val isSelected = selectedRatio.startsWith(preset.name.take(3))
            OutlinedCard(
                onClick = { selectedRatio = preset.name },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.outlinedCardColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    else MaterialTheme.colorScheme.surface
                ),
                border = if (isSelected) CardDefaults.outlinedCardBorder().copy(
                    brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.primary)
                ) else CardDefaults.outlinedCardBorder(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("preset_card_${preset.name}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    RadioButton(
                        selected = isSelected,
                        onClick = { selectedRatio = preset.name }
                    )
                    Icon(
                        imageVector = preset.icon,
                        contentDescription = preset.name,
                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                    Column {
                        Text(
                            text = preset.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${preset.ratioText} • ${preset.description}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Export Quality & Format Selector
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Export Image Format:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("PNG Lossless", "JPEG 100%", "WebP Ultra").forEach { fmt ->
                        val isSel = selectedFormat == fmt
                        FilterChip(
                            selected = isSel,
                            onClick = { selectedFormat = fmt },
                            label = { Text(fmt, fontSize = 12.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("format_chip_$fmt")
                        )
                    }
                }
            }
        }

        // Batch Queue Summary & Action
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Collections,
                            contentDescription = "Queue",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Batch Queue ($batchQueueCount Images Ready)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    IconButton(onClick = { batchQueueCount++ }) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add to Queue",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Button(
                    onClick = {
                        isBatchProcessing = true
                        viewModel.saveProcessedImageToGallery()
                        isBatchProcessing = false
                    },
                    enabled = !isBatchProcessing,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("run_batch_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isBatchProcessing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Processing Batch...")
                    } else {
                        Icon(imageVector = Icons.Default.FlashOn, contentDescription = "Batch Clean")
                        Spacer(Modifier.width(8.dp))
                        Text("Batch Clean All $batchQueueCount Photos Now", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
