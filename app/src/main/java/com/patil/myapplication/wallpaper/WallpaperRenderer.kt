package com.patil.myapplication.wallpaper

import android.app.WallpaperManager
import android.content.ContentValues
import android.content.Context
import android.graphics.*
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.util.DisplayMetrics
import android.view.WindowManager
import androidx.core.content.res.ResourcesCompat
import com.patil.myapplication.R
import com.patil.myapplication.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min

object WallpaperRenderer {

    private fun getScreenDimensions(context: Context): Pair<Int, Int> {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = wm.currentWindowMetrics.bounds
            val w = bounds.width().coerceAtLeast(1080)
            val h = bounds.height().coerceAtLeast(1920)
            w to h
        } else {
            val dm = DisplayMetrics()
            @Suppress("DEPRECATION")
            wm.defaultDisplay.getRealMetrics(dm)
            dm.widthPixels.coerceAtLeast(1080) to dm.heightPixels.coerceAtLeast(1920)
        }
    }

    fun renderWallpaperBitmap(
        context: Context,
        wall: NoteWall,
        targetWidth: Int? = null,
        targetHeight: Int? = null
    ): Bitmap {
        val (screenW, screenH) = getScreenDimensions(context)
        val width = targetWidth ?: screenW
        val height = targetHeight ?: screenH
        val scale = width / 1080f

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val theme = wall.theme

        drawBackground(canvas, width, height, theme)

        val visibleNotes = wall.notes
            .filter { it.text.isNotBlank() && (theme.showCompletedOnWall || !it.isDone) }

        if (visibleNotes.isEmpty() && !theme.showWallTitleOnWall) {
            return bitmap
        }

        val typeface = resolveTypeface(context, theme.fontStyle)
        val prefersLightInk = WallPresets.prefersLightInk(theme)
        val horizontalMargin = 96f * scale
        val maxContentWidth = (width - horizontalMargin * 2).toInt().coerceAtLeast(100)
        var currentY = height * theme.verticalPosition.topFraction

        // Optional Wall Title above notes
        if (theme.showWallTitleOnWall) {
            val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                this.typeface = ResourcesCompat.getFont(context, R.font.attractive_italic)
                    ?: Typeface.create(Typeface.SERIF, Typeface.ITALIC)
                textSize = 44f * scale
                color = if (prefersLightInk) Color.argb(215, 255, 255, 255) else Color.argb(200, 28, 26, 24)
                if (theme.boxStyle == HighlightBoxStyle.PLAIN_TEXT && prefersLightInk) {
                    setShadowLayer(8f * scale, 0f, 2f * scale, Color.argb(100, 0, 0, 0))
                }
            }
            val titleLayout = buildStaticLayout(wall.name, titlePaint, maxContentWidth, theme.textAlignment)
            canvas.save()
            canvas.translate(horizontalMargin, currentY)
            titleLayout.draw(canvas)
            canvas.restore()
            currentY += titleLayout.height + 28f * scale
        }

        val baseTextSp = theme.textSize.spValue
        val textSizePx = baseTextSp * 2.55f * scale
        val pillPadH = 34f * scale
        val pillPadV = 18f * scale
        val pillRadius = 22f * scale
        val itemSpacing = when (theme.boxStyle) {
            HighlightBoxStyle.PLAIN_TEXT -> 20f * scale
            else -> 18f * scale
        }

        val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.5f * scale
        }

        val maxBottomY = height * 0.86f

        for (note in visibleNotes) {
            if (currentY > maxBottomY) break

            val displayText = if (theme.fontStyle == WallFontStyle.BOLD_CAPS) {
                note.text.uppercase()
            } else {
                note.text
            }

            val textColor = resolveNoteTextColor(
                boxStyle = theme.boxStyle,
                isDone = note.isDone,
                prefersLightInk = prefersLightInk,
                inkOverride = theme.textInkOverride
            )
            val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                this.typeface = typeface
                textSize = textSizePx
                color = textColor
                if (note.isDone) {
                    flags = flags or Paint.STRIKE_THRU_TEXT_FLAG
                }
                if (theme.boxStyle == HighlightBoxStyle.PLAIN_TEXT && prefersLightInk) {
                    setShadowLayer(10f * scale, 0f, 2f * scale, Color.argb(110, 0, 0, 0))
                }
            }

            val isBoxed = theme.boxStyle != HighlightBoxStyle.PLAIN_TEXT
            val availableTextWidth = if (isBoxed) {
                (maxContentWidth - (pillPadH * 2).toInt()).coerceAtLeast(80)
            } else {
                maxContentWidth
            }

            // Measure single-line vs multi-line width so pills hug short notes cleanly!
            val measuredLineWidth = textPaint.measureText(displayText)
            val layoutWidth = if (isBoxed) {
                min(availableTextWidth.toFloat(), measuredLineWidth + 4f * scale).toInt().coerceAtLeast(1)
            } else {
                availableTextWidth
            }

            val layout = buildStaticLayout(
                displayText,
                textPaint,
                if (isBoxed && layoutWidth < availableTextWidth) layoutWidth else availableTextWidth,
                if (isBoxed) Layout.Alignment.ALIGN_NORMAL else toLayoutAlignment(theme.textAlignment)
            )

            val contentW = (0 until layout.lineCount).maxOfOrNull { layout.getLineWidth(it) } ?: 0f
            val boxW = if (isBoxed) {
                contentW + pillPadH * 2 + (if (theme.boxStyle == HighlightBoxStyle.ACCENT_BAR) 16f * scale else 0f)
            } else contentW
            val boxH = if (isBoxed) layout.height + pillPadV * 2 else layout.height.toFloat()

            val drawX = when (theme.textAlignment) {
                WallTextAlignment.LEFT -> horizontalMargin
                WallTextAlignment.CENTER -> (width - boxW) / 2f
                WallTextAlignment.RIGHT -> width - horizontalMargin - boxW
            }

            if (isBoxed) {
                val rect = RectF(drawX, currentY, drawX + boxW, currentY + boxH)
                when (theme.boxStyle) {
                    HighlightBoxStyle.DARK_PILL -> {
                        boxPaint.color = if (note.isDone) Color.argb(120, 28, 25, 24) else Color.argb(218, 28, 25, 24)
                        canvas.drawRoundRect(rect, pillRadius, pillRadius, boxPaint)
                    }
                    HighlightBoxStyle.LIGHT_PILL -> {
                        boxPaint.color = if (note.isDone) Color.argb(150, 255, 255, 255) else Color.argb(235, 255, 255, 255)
                        canvas.drawRoundRect(rect, pillRadius, pillRadius, boxPaint)
                    }
                    HighlightBoxStyle.GLASS_OUTLINE -> {
                        boxPaint.color = if (prefersLightInk) {
                            if (note.isDone) Color.argb(35, 255, 255, 255) else Color.argb(65, 255, 255, 255)
                        } else {
                            if (note.isDone) Color.argb(25, 0, 0, 0) else Color.argb(45, 0, 0, 0)
                        }
                        canvas.drawRoundRect(rect, pillRadius, pillRadius, boxPaint)
                        strokePaint.color = if (prefersLightInk) Color.argb(145, 255, 255, 255) else Color.argb(115, 28, 26, 24)
                        canvas.drawRoundRect(rect, pillRadius, pillRadius, strokePaint)
                    }
                    HighlightBoxStyle.ACCENT_TAG -> {
                        boxPaint.color = if (note.isDone) Color.argb(135, 201, 74, 30) else Color.argb(235, 201, 74, 30)
                        canvas.drawRoundRect(rect, pillRadius, pillRadius, boxPaint)
                    }
                    HighlightBoxStyle.ACCENT_BAR -> {
                        boxPaint.color = if (note.isDone) Color.argb(130, 28, 25, 24) else Color.argb(220, 28, 25, 24)
                        canvas.drawRoundRect(rect, pillRadius, pillRadius, boxPaint)
                        val barW = 10f * scale
                        val barPad = 12f * scale
                        val barRect = RectF(
                            drawX + barPad,
                            currentY + barPad,
                            drawX + barPad + barW,
                            currentY + boxH - barPad
                        )
                        boxPaint.color = if (note.isDone) Color.argb(140, 244, 123, 84) else Color.rgb(244, 123, 84)
                        canvas.drawRoundRect(barRect, barW / 2f, barW / 2f, boxPaint)
                    }
                    HighlightBoxStyle.SOFT_CREAM -> {
                        boxPaint.color = if (note.isDone) Color.argb(175, 247, 244, 239) else Color.argb(242, 247, 244, 239)
                        canvas.drawRoundRect(rect, pillRadius, pillRadius, boxPaint)
                    }
                    HighlightBoxStyle.SAGE_TINT -> {
                        boxPaint.color = if (note.isDone) Color.argb(170, 217, 230, 210) else Color.argb(240, 217, 230, 210)
                        canvas.drawRoundRect(rect, pillRadius, pillRadius, boxPaint)
                    }
                    HighlightBoxStyle.NEON_GLOW -> {
                        boxPaint.color = if (note.isDone) Color.argb(140, 16, 16, 20) else Color.argb(225, 16, 16, 20)
                        canvas.drawRoundRect(rect, pillRadius, pillRadius, boxPaint)
                        strokePaint.color = if (note.isDone) Color.argb(90, 244, 123, 84) else Color.argb(210, 244, 123, 84)
                        canvas.drawRoundRect(rect, pillRadius, pillRadius, strokePaint)
                    }
                    HighlightBoxStyle.PLAIN_TEXT -> Unit
                }

                val extraLeftPad = if (theme.boxStyle == HighlightBoxStyle.ACCENT_BAR) 16f * scale else 0f
                canvas.save()
                canvas.translate(drawX + pillPadH + extraLeftPad, currentY + pillPadV)
                layout.draw(canvas)
                canvas.restore()
            } else {
                canvas.save()
                canvas.translate(horizontalMargin, currentY)
                layout.draw(canvas)
                canvas.restore()
            }

            currentY += boxH + itemSpacing
        }

        return bitmap
    }

    private fun drawBackground(canvas: Canvas, width: Int, height: Int, theme: WallThemeConfig) {
        when (theme.backgroundType) {
            BackgroundType.GRADIENT -> {
                val preset = WallPresets.gradientById(theme.gradientId)
                val colors = preset.colorsArgb.map { it.toInt() }.toIntArray()
                val grad = LinearGradient(
                    0f, 0f, width * 0.25f, height.toFloat(),
                    colors, null, Shader.TileMode.CLAMP
                )
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = grad }
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)

                if (preset.hasWarmGlow) {
                    val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        shader = RadialGradient(
                            width * 0.66f,
                            height * 0.34f,
                            width * 0.62f,
                            intArrayOf(
                                Color.argb(135, 238, 178, 118),
                                Color.argb(35, 212, 130, 96),
                                Color.TRANSPARENT
                            ),
                            floatArrayOf(0f, 0.5f, 1f),
                            Shader.TileMode.CLAMP
                        )
                    }
                    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), glowPaint)
                }
            }
            BackgroundType.SOLID -> {
                val preset = WallPresets.solidById(theme.solidId)
                canvas.drawColor(preset.colorArgb.toInt())
            }
            BackgroundType.PHOTO -> {
                val photoFile = theme.photoPath?.let { File(it) }
                val photoBitmap = if (photoFile != null && photoFile.exists()) {
                    BitmapFactory.decodeFile(photoFile.absolutePath)
                } else null

                if (photoBitmap != null) {
                    val srcW = photoBitmap.width.toFloat()
                    val srcH = photoBitmap.height.toFloat()
                    val scale = max(width / srcW, height / srcH)
                    val drawnW = srcW * scale
                    val drawnH = srcH * scale
                    val left = (width - drawnW) / 2f
                    val top = (height - drawnH) / 2f
                    val dest = RectF(left, top, left + drawnW, top + drawnH)
                    val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                    canvas.drawBitmap(photoBitmap, null, dest, p)
                    photoBitmap.recycle()

                    val dimAlpha = (theme.photoOverlayDim.coerceIn(0f, 0.85f) * 255).toInt()
                    if (dimAlpha > 0) {
                        canvas.drawColor(Color.argb(dimAlpha, 12, 11, 10))
                    }
                } else {
                    // Fallback to Sunset Dusk if photo missing
                    val fallback = theme.copy(backgroundType = BackgroundType.GRADIENT)
                    drawBackground(canvas, width, height, fallback)
                }
            }
        }
    }

    private fun resolveTypeface(context: Context, style: WallFontStyle): Typeface {
        return when (style) {
            WallFontStyle.CLEAN_SANS -> Typeface.create("sans-serif-medium", Typeface.NORMAL)
            WallFontStyle.ATTRACTIVE -> ResourcesCompat.getFont(context, R.font.attractive_regular)
                ?: Typeface.create("sans-serif", Typeface.NORMAL)
            WallFontStyle.EDITORIAL_SERIF -> Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            WallFontStyle.SERIF_BOLD -> Typeface.create(Typeface.SERIF, Typeface.BOLD)
            WallFontStyle.BOLD_CAPS -> Typeface.create("sans-serif-black", Typeface.BOLD)
            WallFontStyle.CONDENSED -> Typeface.create("sans-serif-condensed", Typeface.BOLD)
            WallFontStyle.LIGHT_THIN -> Typeface.create("sans-serif-light", Typeface.NORMAL)
            WallFontStyle.MONO -> Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            WallFontStyle.MONO_BOLD -> Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            WallFontStyle.ITALIC_SERIF -> Typeface.create(Typeface.SERIF, Typeface.ITALIC)
            WallFontStyle.ROUNDED_SOFT -> Typeface.create("sans-serif", Typeface.NORMAL)
        }
    }

    private fun resolveNoteTextColor(
        boxStyle: HighlightBoxStyle,
        isDone: Boolean,
        prefersLightInk: Boolean,
        inkOverride: TextInkOverride
    ): Int {
        val lightColor = if (inkOverride == TextInkOverride.CREAM) {
            if (isDone) Color.argb(145, 247, 244, 239) else Color.rgb(247, 244, 239)
        } else {
            if (isDone) Color.argb(145, 255, 255, 255) else Color.WHITE
        }
        return when (boxStyle) {
            HighlightBoxStyle.DARK_PILL,
            HighlightBoxStyle.ACCENT_BAR,
            HighlightBoxStyle.NEON_GLOW -> if (isDone) Color.argb(145, 255, 255, 255) else Color.WHITE
            HighlightBoxStyle.LIGHT_PILL,
            HighlightBoxStyle.SOFT_CREAM -> if (isDone) Color.argb(120, 28, 26, 24) else Color.rgb(28, 26, 24)
            HighlightBoxStyle.SAGE_TINT -> if (isDone) Color.argb(120, 26, 45, 34) else Color.rgb(26, 45, 34)
            HighlightBoxStyle.ACCENT_TAG -> if (isDone) Color.argb(175, 255, 255, 255) else Color.WHITE
            HighlightBoxStyle.GLASS_OUTLINE,
            HighlightBoxStyle.PLAIN_TEXT -> {
                if (prefersLightInk) {
                    lightColor
                } else {
                    if (isDone) Color.argb(115, 28, 26, 24) else Color.rgb(28, 26, 24)
                }
            }
        }
    }

    private fun toLayoutAlignment(align: WallTextAlignment): Layout.Alignment = when (align) {
        WallTextAlignment.LEFT -> Layout.Alignment.ALIGN_NORMAL
        WallTextAlignment.CENTER -> Layout.Alignment.ALIGN_CENTER
        WallTextAlignment.RIGHT -> Layout.Alignment.ALIGN_OPPOSITE
    }

    private fun buildStaticLayout(
        text: CharSequence,
        paint: TextPaint,
        width: Int,
        alignment: Layout.Alignment
    ): StaticLayout {
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, width.coerceAtLeast(1))
            .setAlignment(alignment)
            .setLineSpacing(0f, 1.15f)
            .setIncludePad(false)
            .build()
    }

    private fun buildStaticLayout(
        text: CharSequence,
        paint: TextPaint,
        width: Int,
        alignment: WallTextAlignment
    ): StaticLayout = buildStaticLayout(text, paint, width, toLayoutAlignment(alignment))

    suspend fun applyToWallpaper(
        context: Context,
        wall: NoteWall,
        target: WallpaperTarget
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = renderWallpaperBitmap(context, wall)
            try {
                val wm = WallpaperManager.getInstance(context.applicationContext)
                val flags = when (target) {
                    WallpaperTarget.LOCK_SCREEN -> WallpaperManager.FLAG_LOCK
                    WallpaperTarget.HOME_SCREEN -> WallpaperManager.FLAG_SYSTEM
                    WallpaperTarget.BOTH -> WallpaperManager.FLAG_LOCK or WallpaperManager.FLAG_SYSTEM
                }
                wm.setBitmap(bitmap, null, true, flags)
            } finally {
                bitmap.recycle()
            }
            Unit
        }
    }

    suspend fun saveToGallery(
        context: Context,
        wall: NoteWall
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = renderWallpaperBitmap(context, wall)
            try {
                val safeName = wall.name.replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "Wall" }
                val fileName = "GlanceNotes_${safeName}_${System.currentTimeMillis()}.png"

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                        put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/GlanceNotes")
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                    val resolver = context.contentResolver
                    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                        ?: error("Could not create image in MediaStore")
                    resolver.openOutputStream(uri)?.use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    } ?: error("Could not open output stream")

                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    uri
                } else {
                    @Suppress("DEPRECATION")
                    val dir = File(
                        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                        "GlanceNotes"
                    ).apply { if (!exists()) mkdirs() }
                    val file = File(dir, fileName)
                    FileOutputStream(file).use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                    Uri.fromFile(file)
                }
            } finally {
                bitmap.recycle()
            }
        }
    }
}
