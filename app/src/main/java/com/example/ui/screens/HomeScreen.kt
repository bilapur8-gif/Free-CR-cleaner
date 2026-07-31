package com.example.ui.screens

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.ToolType
import com.example.ui.MainViewModel
import com.example.ui.components.CompareCanvasView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onNavigateToBatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val originalBitmap by viewModel.originalBitmap.collectAsState()
    val processedBitmap by viewModel.processedBitmap.collectAsState()
    val isProcessing by viewModel.isProcessing.collectAsState()
    val currentTool by viewModel.currentTool.collectAsState()
    val brushRadius by viewModel.brushRadius.collectAsState()
    val sliderPosition by viewModel.compareSlider.collectAsState()
    val activeSampleIndex by viewModel.activeSampleIndex.collectAsState()

    var showShareSheet by remember { mutableStateOf(false) }

    // Device Gallery Photo Picker Launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            try {
                context.contentResolver.openInputStream(it)?.use { stream ->
                    val bitmap = BitmapFactory.decodeStream(stream)
                    if (bitmap != null) {
                        viewModel.setCustomBitmap(bitmap)
                    }
                }
            } catch (e: Exception) {
                // Handle fallback
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Sophisticated Dark Hero Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF4F46E5).copy(alpha = 0.25f),
                            Color(0xFF2563EB).copy(alpha = 0.12f),
                            Color(0xFF1C1F26)
                        )
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(28.dp))
                .testTag("free_banner_card")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = Color(0xFF10B981),
                            shape = CircleShape,
                            modifier = Modifier.size(8.dp)
                        ) {}
                        Text(
                            text = "CLOUD ENGINE: ACTIVE • 100% FREE PRO",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF60A5FA),
                            fontSize = 10.sp,
                            letterSpacing = 1.sp
                        )
                    }

                    Text(
                        text = "Faster AI Watermark & Logo Eraser",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Surface(
                            color = Color.White.copy(alpha = 0.06f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = "Engine Speed: 0.4s",
                                color = Color(0xFF94A3B8),
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            color = Color(0xFF10B981).copy(alpha = 0.18f),
                            shape = CircleShape
                        ) {
                            Text(
                                text = "Offline Ready",
                                color = Color(0xFF34D399),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { imagePickerLauncher.launch("image/*") },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF252932))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape)
                        .testTag("pick_gallery_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = "Pick Photo",
                        tint = Color(0xFF60A5FA)
                    )
                }
            }
        }

        // Live Compare Interactive Canvas View
        CompareCanvasView(
            original = originalBitmap,
            processed = processedBitmap,
            sliderPosition = sliderPosition,
            onSliderChange = { viewModel.setCompareSlider(it) }
        )

        // Sample Photo Selector Row for Instant 1-Tap Offline Testing
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Try Sample Watermarked Photos:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                TextButton(onClick = { imagePickerLauncher.launch("image/*") }) {
                    Icon(
                        imageVector = Icons.Outlined.UploadFile,
                        contentDescription = "Upload",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Upload Mine", fontSize = 12.sp)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val sampleNames = listOf("Sunset CR", "Product Stamp", "Neon Logo")
                sampleNames.forEachIndexed { index, name ->
                    val isSelected = activeSampleIndex == index
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.loadSampleImage(index) },
                        label = { Text(name, fontSize = 12.sp) },
                        leadingIcon = {
                            Icon(
                                imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Outlined.Image,
                                contentDescription = name,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sample_chip_$index")
                    )
                }
            }
        }

        // Tool Selector Tabs Bar
        Text(
            text = "Select Magic AI Tool:",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tools = listOf(
                Pair(ToolType.WATERMARK_REMOVER, "Watermark"),
                Pair(ToolType.OBJECT_ERASER, "Object Eraser"),
                Pair(ToolType.BACKGROUND_REMOVER, "BG Remover")
            )

            tools.forEach { (tool, label) ->
                val selected = currentTool == tool
                ElevatedFilterChip(
                    selected = selected,
                    onClick = { viewModel.setTool(tool) },
                    label = { Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
                    leadingIcon = {
                        Icon(
                            imageVector = when (tool) {
                                ToolType.WATERMARK_REMOVER -> Icons.Default.AutoFixHigh
                                ToolType.OBJECT_ERASER -> Icons.Default.Brush
                                ToolType.BACKGROUND_REMOVER -> Icons.Default.ContentCut
                                else -> Icons.Default.AutoAwesome
                            },
                            contentDescription = label,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    colors = FilterChipDefaults.elevatedFilterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tool_chip_${tool.name}")
                )
            }
        }

        // Tool Adjustments Card (Brush Radius & Processing Controls)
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
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Adjust",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Detection Precision & Brush Size",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Text(
                        text = "${brushRadius.toInt()} px",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Slider(
                    value = brushRadius,
                    onValueChange = { viewModel.setBrushRadius(it) },
                    valueRange = 8f..96f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("brush_radius_slider")
                )

                Button(
                    onClick = { viewModel.processCurrentImage() },
                    enabled = !isProcessing,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("process_action_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isProcessing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Cleaning Image...")
                    } else {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Magic Clean"
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Clean Image Now (Offline Engine)",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Action Buttons Row (Save HD & Social Export)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { viewModel.saveProcessedImageToGallery() },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("save_hd_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Download,
                    contentDescription = "Save HD"
                )
                Spacer(Modifier.width(6.dp))
                Text("Save HD Photo", fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = { showShareSheet = true },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("share_social_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Share"
                )
                Spacer(Modifier.width(6.dp))
                Text("Social Share", fontWeight = FontWeight.Bold)
            }
        }

        // Batch Mode Card Shortcut
        OutlinedCard(
            onClick = onNavigateToBatch,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("batch_mode_shortcut_card"),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Layers,
                        contentDescription = "Batch Mode",
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = "Batch Clean & Preset Cropper",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Export for Instagram (1:1), Story (9:16) & YouTube",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Default.ArrowForwardIos,
                    contentDescription = "Open Batch",
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }

    // Social Media Share Modal Sheet
    if (showShareSheet) {
        ModalBottomSheet(
            onDismissRequest = { showShareSheet = false },
            sheetState = rememberModalBottomSheetState()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Seamless Social Media Share",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Export watermark-free HD image directly to your social platforms:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val socialApps = listOf(
                    Triple("WhatsApp", Icons.Default.Send, Color(0xFF25D366)),
                    Triple("Instagram", Icons.Default.CameraAlt, Color(0xFFE1306C)),
                    Triple("Telegram", Icons.Default.Send, Color(0xFF0088CC)),
                    Triple("Twitter / X", Icons.Default.Tag, Color(0xFF1DA1F2)),
                    Triple("System Share", Icons.Default.Share, MaterialTheme.colorScheme.primary)
                )

                socialApps.forEach { (name, icon, color) ->
                    Surface(
                        onClick = {
                            viewModel.simulateSocialShare(name)
                            showShareSheet = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = name,
                                tint = color,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "Share to $name",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
