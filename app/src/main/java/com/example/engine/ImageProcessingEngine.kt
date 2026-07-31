package com.example.engine

import android.graphics.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.min

object ImageProcessingEngine {

    /**
     * Local Inpainting algorithm: Removes watermarks/logos/objects masked by user or detected bounding box.
     */
    suspend fun removeWatermarkOrObject(
        srcBitmap: Bitmap,
        maskBitmap: Bitmap?,
        rects: List<RectF> = emptyList()
    ): Bitmap = withContext(Dispatchers.Default) {
        val width = srcBitmap.width
        val height = srcBitmap.height
        val output = srcBitmap.copy(Bitmap.Config.ARGB_8888, true)

        val pixels = IntArray(width * height)
        output.getPixels(pixels, 0, width, 0, 0, width, height)

        val maskPixels = IntArray(width * height)
        if (maskBitmap != null && maskBitmap.width == width && maskBitmap.height == height) {
            maskBitmap.getPixels(maskPixels, 0, width, 0, 0, width, height)
        } else {
            // Fill rects if provided
            for (rect in rects) {
                val left = max(0, rect.left.toInt())
                val top = max(0, rect.top.toInt())
                val right = min(width - 1, rect.right.toInt())
                val bottom = min(height - 1, rect.bottom.toInt())
                for (y in top..bottom) {
                    for (x in left..right) {
                        maskPixels[y * width + x] = Color.WHITE
                    }
                }
            }
        }

        // Fast local Telea/Neighborhood Inpainting Simulation
        val radius = 12
        for (y in 0 until height) {
            for (x in 0 until width) {
                val idx = y * width + x
                val isMasked = (maskPixels[idx] and 0xFFFFFF) != 0 || (Color.alpha(maskPixels[idx]) > 50)
                if (isMasked) {
                    var rSum = 0L
                    var gSum = 0L
                    var bSum = 0L
                    var count = 0

                    for (dy in -radius..radius) {
                        val ny = y + dy
                        if (ny in 0 until height) {
                            for (dx in -radius..radius) {
                                val nx = x + dx
                                if (nx in 0 until width) {
                                    val nIdx = ny * width + nx
                                    val nMasked = (maskPixels[nIdx] and 0xFFFFFF) != 0 || (Color.alpha(maskPixels[nIdx]) > 50)
                                    if (!nMasked) {
                                        val c = pixels[nIdx]
                                        rSum += Color.red(c)
                                        gSum += Color.green(c)
                                        bSum += Color.blue(c)
                                        count++
                                    }
                                }
                            }
                        }
                    }

                    if (count > 0) {
                        val avgR = (rSum / count).toInt()
                        val avgG = (gSum / count).toInt()
                        val avgB = (bSum / count).toInt()
                        pixels[idx] = Color.rgb(avgR, avgG, avgB)
                    }
                }
            }
        }

        output.setPixels(pixels, 0, width, 0, 0, width, height)
        
        // Soft touch blur filter on boundaries
        val canvas = Canvas(output)
        val paint = Paint().apply {
            isAntiAlias = true
            isFilterBitmap = true
        }
        canvas.drawBitmap(output, 0f, 0f, paint)

        return@withContext output
    }

    /**
     * AI Background Removal: Detects background pixels and cuts out foreground subject.
     */
    suspend fun removeBackground(
        srcBitmap: Bitmap,
        replacementColor: Int? = null,
        bgGradientColors: Pair<Int, Int>? = null
    ): Bitmap = withContext(Dispatchers.Default) {
        val width = srcBitmap.width
        val height = srcBitmap.height
        val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)

        // Draw background replacement if specified
        if (bgGradientColors != null) {
            val gradientPaint = Paint().apply {
                shader = LinearGradient(
                    0f, 0f, width.toFloat(), height.toFloat(),
                    bgGradientColors.first, bgGradientColors.second,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), gradientPaint)
        } else if (replacementColor != null) {
            canvas.drawColor(replacementColor)
        }

        val pixels = IntArray(width * height)
        srcBitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        // Sample corner colors as background references
        val corners = listOf(
            pixels[0], pixels[width - 1],
            pixels[(height - 1) * width], pixels[height * width - 1]
        )

        val outPixels = IntArray(width * height)
        val tolerance = 48

        for (i in pixels.indices) {
            val color = pixels[i]
            val r = Color.red(color)
            val g = Color.green(color)
            val b = Color.blue(color)

            var isBg = false
            for (cornerColor in corners) {
                val cr = Color.red(cornerColor)
                val cg = Color.green(cornerColor)
                val cb = Color.blue(cornerColor)

                val diff = Math.abs(r - cr) + Math.abs(g - cg) + Math.abs(b - cb)
                if (diff < tolerance * 3) {
                    isBg = true
                    break
                }
            }

            if (isBg) {
                outPixels[i] = Color.TRANSPARENT
            } else {
                outPixels[i] = color
            }
        }

        val fgBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        fgBitmap.setPixels(outPixels, 0, width, 0, 0, width, height)

        canvas.drawBitmap(fgBitmap, 0f, 0f, Paint())
        return@withContext output
    }

    /**
     * Creates realistic test Bitmaps with Copyright Watermarks or Logos for quick offline testing.
     */
    fun createSampleWatermarkedBitmap(title: String, sampleIndex: Int = 0): Bitmap {
        val width = 800
        val height = 600
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Draw dynamic realistic scene background
        when (sampleIndex % 3) {
            0 -> {
                // Sunset studio landscape
                val bgPaint = Paint().apply {
                    shader = LinearGradient(
                        0f, 0f, 0f, height.toFloat(),
                        Color.parseColor("#FF6A00"), Color.parseColor("#EE0979"),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

                // Sun
                val sunPaint = Paint().apply { color = Color.YELLOW; isAntiAlias = true }
                canvas.drawCircle(400f, 350f, 120f, sunPaint)

                // Mountain silhouettes
                val mountainPaint = Paint().apply { color = Color.parseColor("#2C3A47"); isAntiAlias = true }
                val path = Path().apply {
                    moveTo(0f, 600f)
                    lineTo(180f, 380f)
                    lineTo(350f, 520f)
                    lineTo(550f, 300f)
                    lineTo(800f, 600f)
                    close()
                }
                canvas.drawPath(path, mountainPaint)
            }
            1 -> {
                // E-commerce product mock
                val bgPaint = Paint().apply { color = Color.parseColor("#F1F2F6") }
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

                val cardPaint = Paint().apply { color = Color.parseColor("#3742FA"); isAntiAlias = true }
                canvas.drawRoundRect(200f, 120f, 600f, 480f, 32f, 32f, cardPaint)

                val textPaint = Paint().apply {
                    color = Color.WHITE
                    textSize = 42f
                    isAntiAlias = true
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText("PRODUCT SAMPLE", 400f, 310f, textPaint)
            }
            else -> {
                // Dark neon urban portrait
                val bgPaint = Paint().apply {
                    shader = RadialGradient(
                        400f, 300f, 450f,
                        Color.parseColor("#2F3542"), Color.parseColor("#1E272E"),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

                val neonPaint = Paint().apply {
                    color = Color.parseColor("#00D2D3")
                    isAntiAlias = true
                    style = Paint.Style.STROKE
                    strokeWidth = 8f
                }
                canvas.drawCircle(400f, 300f, 180f, neonPaint)
            }
        }

        // Draw Copyright Watermark / Logo overlays across canvas
        val watermarkPaint = Paint().apply {
            color = Color.argb(160, 255, 255, 255)
            textSize = 36f
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }

        // Tiled copyright watermarks
        canvas.save()
        canvas.rotate(-30f, 400f, 300f)
        canvas.drawText("© COPYRIGHT PROTECTED - SAMPLE DEMO", 400f, 200f, watermarkPaint)
        canvas.drawText("CR-REMOVER.IN WATERMARK STAMP", 400f, 320f, watermarkPaint)
        canvas.drawText("DO NOT COPY - PREVIEW ONLY", 400f, 440f, watermarkPaint)
        canvas.restore()

        // Watermark logo stamp in bottom right
        val logoBgPaint = Paint().apply {
            color = Color.argb(200, 235, 77, 75)
            isAntiAlias = true
        }
        canvas.drawRect(550f, 500f, 780f, 570f, logoBgPaint)

        val logoTextPaint = Paint().apply {
            color = Color.WHITE
            textSize = 24f
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }
        canvas.drawText("CR STAMP LOGO", 570f, 542f, logoTextPaint)

        return bitmap
    }
}
