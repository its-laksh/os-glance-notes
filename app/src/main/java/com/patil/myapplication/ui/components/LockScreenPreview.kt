package com.patil.myapplication.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patil.myapplication.model.*
import com.patil.myapplication.ui.theme.AttractiveFontFamily
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LockScreenPreview(
    wall: NoteWall,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    scaleFactor: Float = 1f,
    showBottomLockButtons: Boolean = true,
    bezelColor: Color = Color(0xFF1A1816),
    bezelWidth: Dp = 2.dp
) {
    val theme = wall.theme
    val prefersLight = WallPresets.prefersLightInk(theme)
    val clockColor = if (prefersLight) Color.White else Color(0xFF181614)

    val photoBitmap = remember(theme.backgroundType, theme.photoPath) {
        if (theme.backgroundType == BackgroundType.PHOTO && !theme.photoPath.isNullOrBlank()) {
            val file = File(theme.photoPath)
            if (file.exists()) {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(file.absolutePath, bounds)
                var sample = 1
                while (bounds.outWidth / sample > 720 || bounds.outHeight / sample > 720) {
                    sample *= 2
                }
                BitmapFactory.decodeFile(
                    file.absolutePath,
                    BitmapFactory.Options().apply { inSampleSize = sample }
                )?.asImageBitmap()
            } else null
        } else null
    }

    val dateLabel = remember {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date())
    }
    val timeLabel = remember {
        SimpleDateFormat("h:mm", Locale.getDefault()).format(Date())
    }

    Box(
        modifier = modifier
            .aspectRatio(9f / 19.5f)
            .clip(RoundedCornerShape(cornerRadius))
            .border(bezelWidth, bezelColor, RoundedCornerShape(cornerRadius))
    ) {
        // 1. Background Layer
        when {
            theme.backgroundType == BackgroundType.PHOTO && photoBitmap != null -> {
                Image(
                    bitmap = photoBitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (theme.photoOverlayDim > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF0C0B0A).copy(alpha = theme.photoOverlayDim.coerceIn(0f, 0.85f)))
                    )
                }
            }
            theme.backgroundType == BackgroundType.SOLID -> {
                val solid = WallPresets.solidById(theme.solidId)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(solid.colorArgb.toInt()))
                )
            }
            else -> {
                val preset = WallPresets.gradientById(theme.gradientId)
                val colors = WallPresets.gradientComposeColors(preset)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(colors))
                )
                if (preset.hasWarmGlow) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0x88EEB276),
                                    Color(0x22D48260),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.66f, size.height * 0.34f),
                                radius = size.width * 0.62f
                            ),
                            center = Offset(size.width * 0.66f, size.height * 0.34f),
                            radius = size.width * 0.62f
                        )
                    }
                }
            }
        }

        // 2. Simulated Lock Screen Clock
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = (28f * scaleFactor).dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = dateLabel,
                color = clockColor.copy(alpha = 0.88f),
                fontSize = (9.5f * scaleFactor).sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
            Text(
                text = timeLabel,
                color = clockColor,
                fontSize = (36f * scaleFactor).sp,
                fontWeight = FontWeight.Light,
                lineHeight = (38f * scaleFactor).sp,
                maxLines = 1
            )
        }

        // 3. Notes Stack positioned below clock
        val visibleNotes = wall.notes.filter {
            it.text.isNotBlank() && (theme.showCompletedOnWall || !it.isDone)
        }

        val horizontalAlign = when (theme.textAlignment) {
            WallTextAlignment.LEFT -> Alignment.Start
            WallTextAlignment.CENTER -> Alignment.CenterHorizontally
            WallTextAlignment.RIGHT -> Alignment.End
        }

        val textAlign = when (theme.textAlignment) {
            WallTextAlignment.LEFT -> TextAlign.Start
            WallTextAlignment.CENTER -> TextAlign.Center
            WallTextAlignment.RIGHT -> TextAlign.End
        }

        val topFractionPad = when (theme.verticalPosition) {
            WallVerticalPosition.TOP -> 0.33f
            WallVerticalPosition.MIDDLE -> 0.44f
            WallVerticalPosition.BOTTOM -> 0.56f
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val topPadding = maxHeight * topFractionPad
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = topPadding,
                        start = (14f * scaleFactor).dp,
                        end = (14f * scaleFactor).dp,
                        bottom = (28f * scaleFactor).dp
                    ),
                horizontalAlignment = horizontalAlign,
                verticalArrangement = Arrangement.spacedBy((5f * scaleFactor).dp)
            ) {
                if (theme.showWallTitleOnWall) {
                    Text(
                        text = wall.name,
                        color = clockColor.copy(alpha = 0.85f),
                        fontSize = (12f * scaleFactor).sp,
                        fontFamily = AttractiveFontFamily,
                        fontStyle = FontStyle.Italic,
                        textAlign = textAlign,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = (3f * scaleFactor).dp)
                    )
                }

                visibleNotes.take(9).forEach { note ->
                    PreviewNoteBubble(
                        note = note,
                        theme = theme,
                        prefersLightInk = prefersLight,
                        scaleFactor = scaleFactor,
                        textAlign = textAlign
                    )
                }
            }
        }

        // 4. Optional mini lock-screen bottom affordances
        if (showBottomLockButtons && scaleFactor >= 0.55f) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = (16f * scaleFactor).dp, vertical = (12f * scaleFactor).dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size((18f * scaleFactor).dp)
                        .clip(CircleShape)
                        .background(clockColor.copy(alpha = 0.16f))
                )
                Box(
                    modifier = Modifier
                        .width((46f * scaleFactor).dp)
                        .height((2.5f * scaleFactor).dp)
                        .clip(CircleShape)
                        .background(clockColor.copy(alpha = 0.45f))
                )
                Box(
                    modifier = Modifier
                        .size((18f * scaleFactor).dp)
                        .clip(CircleShape)
                        .background(clockColor.copy(alpha = 0.16f))
                )
            }
        }
    }
}

@Composable
private fun PreviewNoteBubble(
    note: NoteItem,
    theme: WallThemeConfig,
    prefersLightInk: Boolean,
    scaleFactor: Float,
    textAlign: TextAlign
) {
    val baseFontSize = (theme.textSize.spValue * 0.62f * scaleFactor).coerceAtLeast(5.2f).sp
    val fontFamily = when (theme.fontStyle) {
        WallFontStyle.ATTRACTIVE -> AttractiveFontFamily
        WallFontStyle.CLEAN_SANS,
        WallFontStyle.BOLD_CAPS,
        WallFontStyle.CONDENSED,
        WallFontStyle.LIGHT_THIN,
        WallFontStyle.ROUNDED_SOFT -> FontFamily.SansSerif
        WallFontStyle.EDITORIAL_SERIF,
        WallFontStyle.SERIF_BOLD,
        WallFontStyle.ITALIC_SERIF -> FontFamily.Serif
        WallFontStyle.MONO,
        WallFontStyle.MONO_BOLD -> FontFamily.Monospace
    }
    val fontWeight = when (theme.fontStyle) {
        WallFontStyle.BOLD_CAPS -> FontWeight.ExtraBold
        WallFontStyle.SERIF_BOLD,
        WallFontStyle.MONO_BOLD,
        WallFontStyle.CONDENSED -> FontWeight.Bold
        WallFontStyle.LIGHT_THIN -> FontWeight.Light
        WallFontStyle.CLEAN_SANS -> FontWeight.Medium
        else -> FontWeight.Normal
    }
    val fontStyle = if (theme.fontStyle == WallFontStyle.ITALIC_SERIF) FontStyle.Italic else FontStyle.Normal
    val displayText = if (theme.fontStyle == WallFontStyle.BOLD_CAPS) note.text.uppercase() else note.text

    val lightInkColor = if (theme.textInkOverride == TextInkOverride.CREAM) {
        Color(0xFFF7F4EF)
    } else {
        Color.White
    }

    val textColor = when (theme.boxStyle) {
        HighlightBoxStyle.DARK_PILL,
        HighlightBoxStyle.ACCENT_BAR,
        HighlightBoxStyle.NEON_GLOW -> if (note.isDone) Color.White.copy(alpha = 0.57f) else Color.White
        HighlightBoxStyle.LIGHT_PILL,
        HighlightBoxStyle.SOFT_CREAM -> if (note.isDone) Color(0xFF1C1A18).copy(alpha = 0.47f) else Color(0xFF1C1A18)
        HighlightBoxStyle.SAGE_TINT -> if (note.isDone) Color(0xFF1A2D22).copy(alpha = 0.47f) else Color(0xFF1A2D22)
        HighlightBoxStyle.ACCENT_TAG -> if (note.isDone) Color.White.copy(alpha = 0.68f) else Color.White
        HighlightBoxStyle.GLASS_OUTLINE,
        HighlightBoxStyle.PLAIN_TEXT -> {
            if (prefersLightInk) {
                if (note.isDone) lightInkColor.copy(alpha = 0.53f) else lightInkColor
            } else {
                if (note.isDone) Color(0xFF1C1A18).copy(alpha = 0.45f) else Color(0xFF1C1A18)
            }
        }
    }

    val boxMod = when (theme.boxStyle) {
        HighlightBoxStyle.DARK_PILL -> Modifier
            .clip(RoundedCornerShape((6.5f * scaleFactor).dp))
            .background(Color(0xFF1C1918).copy(alpha = if (note.isDone) 0.47f else 0.85f))
            .padding(horizontal = (8f * scaleFactor).dp, vertical = (4f * scaleFactor).dp)

        HighlightBoxStyle.LIGHT_PILL -> Modifier
            .clip(RoundedCornerShape((6.5f * scaleFactor).dp))
            .background(Color.White.copy(alpha = if (note.isDone) 0.58f else 0.92f))
            .padding(horizontal = (8f * scaleFactor).dp, vertical = (4f * scaleFactor).dp)

        HighlightBoxStyle.SOFT_CREAM -> Modifier
            .clip(RoundedCornerShape((6.5f * scaleFactor).dp))
            .background(Color(0xFFF7F4EF).copy(alpha = if (note.isDone) 0.68f else 0.95f))
            .padding(horizontal = (8f * scaleFactor).dp, vertical = (4f * scaleFactor).dp)

        HighlightBoxStyle.SAGE_TINT -> Modifier
            .clip(RoundedCornerShape((6.5f * scaleFactor).dp))
            .background(Color(0xFFD9E6D2).copy(alpha = if (note.isDone) 0.66f else 0.94f))
            .padding(horizontal = (8f * scaleFactor).dp, vertical = (4f * scaleFactor).dp)

        HighlightBoxStyle.GLASS_OUTLINE -> {
            val fill = if (prefersLightInk) {
                Color.White.copy(alpha = if (note.isDone) 0.14f else 0.25f)
            } else {
                Color.Black.copy(alpha = if (note.isDone) 0.08f else 0.16f)
            }
            val border = if (prefersLightInk) Color.White.copy(alpha = 0.55f) else Color(0xFF1C1A18).copy(alpha = 0.45f)
            Modifier
                .clip(RoundedCornerShape((6.5f * scaleFactor).dp))
                .background(fill)
                .border(0.8.dp, border, RoundedCornerShape((6.5f * scaleFactor).dp))
                .padding(horizontal = (8f * scaleFactor).dp, vertical = (4f * scaleFactor).dp)
        }

        HighlightBoxStyle.ACCENT_TAG -> Modifier
            .clip(RoundedCornerShape((6.5f * scaleFactor).dp))
            .background(Color(0xFFC94A1E).copy(alpha = if (note.isDone) 0.53f else 0.92f))
            .padding(horizontal = (8f * scaleFactor).dp, vertical = (4f * scaleFactor).dp)

        HighlightBoxStyle.ACCENT_BAR -> Modifier
            .clip(RoundedCornerShape((6.5f * scaleFactor).dp))
            .background(Color(0xFF1C1918).copy(alpha = if (note.isDone) 0.50f else 0.86f))
            .padding(
                start = (4f * scaleFactor).dp,
                end = (8f * scaleFactor).dp,
                top = (3.5f * scaleFactor).dp,
                bottom = (3.5f * scaleFactor).dp
            )

        HighlightBoxStyle.NEON_GLOW -> Modifier
            .clip(RoundedCornerShape((6.5f * scaleFactor).dp))
            .background(Color(0xFF101014).copy(alpha = if (note.isDone) 0.55f else 0.88f))
            .border(
                width = (1.dp * scaleFactor).coerceAtLeast(0.6.dp),
                color = Color(0xFFF47B54).copy(alpha = if (note.isDone) 0.35f else 0.82f),
                shape = RoundedCornerShape((6.5f * scaleFactor).dp)
            )
            .padding(horizontal = (8f * scaleFactor).dp, vertical = (4f * scaleFactor).dp)

        HighlightBoxStyle.PLAIN_TEXT -> Modifier
    }

    val style = TextStyle(
        color = textColor,
        fontSize = baseFontSize,
        lineHeight = baseFontSize * 1.18f,
        fontFamily = fontFamily,
        fontWeight = fontWeight,
        fontStyle = fontStyle,
        letterSpacing = when (theme.fontStyle) {
            WallFontStyle.ROUNDED_SOFT -> 0.4.sp
            WallFontStyle.CONDENSED -> (-0.4).sp
            WallFontStyle.LIGHT_THIN -> 0.3.sp
            else -> 0.sp
        },
        textDecoration = if (note.isDone) TextDecoration.LineThrough else TextDecoration.None,
        shadow = if (theme.boxStyle == HighlightBoxStyle.PLAIN_TEXT && prefersLightInk) {
            Shadow(color = Color.Black.copy(alpha = 0.42f), offset = Offset(0f, 1.5f), blurRadius = 4f)
        } else null
    )

    Box(modifier = boxMod) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (theme.boxStyle == HighlightBoxStyle.ACCENT_BAR) {
                Box(
                    modifier = Modifier
                        .width((3f * scaleFactor).coerceAtLeast(1.5f).dp)
                        .height((13f * scaleFactor).coerceAtLeast(5f).dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF47B54).copy(alpha = if (note.isDone) 0.55f else 1f))
                )
                Spacer(modifier = Modifier.width((5f * scaleFactor).dp))
            }
            Text(
                text = displayText,
                style = style,
                textAlign = if (theme.boxStyle == HighlightBoxStyle.PLAIN_TEXT) textAlign else TextAlign.Start,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = if (theme.boxStyle == HighlightBoxStyle.PLAIN_TEXT) Modifier.fillMaxWidth() else Modifier
            )
        }
    }
}
