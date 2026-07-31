package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

@Composable
fun CompareCanvasView(
    original: Bitmap?,
    processed: Bitmap?,
    sliderPosition: Float,
    onSliderChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(380.dp)
            .clip(MaterialTheme.shapes.extraLarge)
            .background(Color(0xFF111827))
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale = (scale * zoom).coerceIn(1f, 4f)
                    offset = if (scale > 1f) offset + pan else Offset.Zero
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (original == null) {
            Text(
                text = "No image loaded",
                color = Color.Gray,
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            val origImg = remember(original) { original.asImageBitmap() }
            val procImg = remember(processed) { processed?.asImageBitmap() }

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("compare_canvas")
            ) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                val splitX = canvasWidth * sliderPosition.coerceIn(0f, 1f)

                // Calculate image scale & center position
                val imgAspect = origImg.width.toFloat() / origImg.height.toFloat()
                val canvasAspect = canvasWidth / canvasHeight

                val drawWidth: Float
                val drawHeight: Float
                if (imgAspect > canvasAspect) {
                    drawWidth = canvasWidth
                    drawHeight = canvasWidth / imgAspect
                } else {
                    drawHeight = canvasHeight
                    drawWidth = canvasHeight * imgAspect
                }

                val leftOffset = (canvasWidth - drawWidth) / 2f + offset.x
                val topOffset = (canvasHeight - drawHeight) / 2f + offset.y

                val dstSize = IntSize(drawWidth.toInt(), drawHeight.toInt())

                // Draw Processed (Cleaned) Image on RIGHT or FULL
                if (procImg != null) {
                    drawImage(
                        image = procImg,
                        dstOffset = androidx.compose.ui.unit.IntOffset(leftOffset.toInt(), topOffset.toInt()),
                        dstSize = dstSize
                    )
                }

                // Clip and Draw Original (Watermarked) Image on LEFT
                clipRect(
                    left = 0f,
                    top = 0f,
                    right = splitX,
                    bottom = canvasHeight
                ) {
                    drawImage(
                        image = origImg,
                        dstOffset = androidx.compose.ui.unit.IntOffset(leftOffset.toInt(), topOffset.toInt()),
                        dstSize = dstSize
                    )
                }

                // Draw Vertical Comparison Slider Line
                drawLine(
                    color = Color.White,
                    start = Offset(splitX, 0f),
                    end = Offset(splitX, canvasHeight),
                    strokeWidth = 3.dp.toPx()
                )
            }

            // Slider Drag Handle Knob
            Slider(
                value = sliderPosition,
                onValueChange = onSliderChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("compare_slider"),
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.secondary,
                    activeTrackColor = MaterialTheme.colorScheme.secondary,
                    inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                )
            )

            // Labels for Original vs Cleaned
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = Color.Black.copy(alpha = 0.7f),
                    shape = CircleShape
                ) {
                    Text(
                        text = "BEFORE (WITH CR)",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = CircleShape
                ) {
                    Text(
                        text = "AFTER (CLEAN AI)",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
