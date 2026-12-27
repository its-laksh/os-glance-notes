package com.patil.myapplication.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patil.myapplication.model.*
import com.patil.myapplication.ui.components.AlignLinesIcon
import com.patil.myapplication.ui.components.CheckMarkIcon
import com.patil.myapplication.ui.components.CloseCrossIcon
import com.patil.myapplication.ui.components.LockApplyIcon
import com.patil.myapplication.ui.components.LockScreenPreview
import com.patil.myapplication.ui.components.PhotoGalleryIcon
import com.patil.myapplication.ui.theme.AttractiveFontFamily
import com.patil.myapplication.ui.theme.LocalGlanceColors
import java.io.File

private enum class CustomizerSection(val label: String) {
    BACKGROUND("Background"),
    STYLE("Font & Boxes"),
    LAYOUT("Layout")
}

@Composable
fun WallCustomizerScreen(
    wall: NoteWall,
    targetLabel: String,
    isApplying: Boolean,
    onUpdateTheme: ((WallThemeConfig) -> WallThemeConfig) -> Unit,
    onPickPhoto: (Uri) -> Unit,
    onSaveToGallery: () -> Unit,
    onApplyWallpaper: () -> Unit,
    onClose: () -> Unit
) {
    val colors = LocalGlanceColors.current
    val context = LocalContext.current
    val theme = wall.theme
    var activeSection by remember { mutableStateOf(CustomizerSection.BACKGROUND) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickPhoto(uri)
        }
    }

    val galleryFallbackPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            onPickPhoto(uri)
        }
    }

    fun launchSmartPhotoPicker() {
        val launched = runCatching {
            galleryFallbackPicker.launch("image/*")
        }.isSuccess
        if (!launched && ActivityResultContracts.PickVisualMedia.isPhotoPickerAvailable(context)) {
            runCatching {
                photoPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = colors.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    CloseCrossIcon(tint = colors.inkPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Make it yours",
                        fontFamily = AttractiveFontFamily,
                        fontSize = 22.sp,
                        color = colors.inkPrimary
                    )
                    Text(
                        text = "${wall.name} wall",
                        fontSize = 12.sp,
                        color = colors.inkSecondary
                    )
                }
                OutlinedButton(
                    onClick = onSaveToGallery,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("Save PNG", fontSize = 12.sp, color = colors.inkPrimary)
                }
            }

            // Live Interactive Phone Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                LockScreenPreview(
                    wall = wall,
                    cornerRadius = 22.dp,
                    scaleFactor = 0.62f,
                    bezelColor = Color(0xFF1F1D1B),
                    bezelWidth = 3.dp,
                    modifier = Modifier.height(250.dp)
                )
            }

            // Section Selector Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceMuted)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CustomizerSection.entries.forEach { section ->
                    val selected = activeSection == section
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (selected) colors.surface else Color.Transparent)
                            .clickable { activeSection = section }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = section.label,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (selected) colors.inkPrimary else colors.inkSecondary
                        )
                    }
                }
            }

            // Scrollable Controls Area
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                when (activeSection) {
                    CustomizerSection.BACKGROUND -> {
                        BackgroundControls(
                            theme = theme,
                            onChoosePhoto = { launchSmartPhotoPicker() },
                            onBrowseGalleryFiles = {
                                if (ActivityResultContracts.PickVisualMedia.isPhotoPickerAvailable(context)) {
                                    runCatching {
                                        photoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }.onFailure {
                                        runCatching { galleryFallbackPicker.launch("image/*") }
                                    }
                                } else {
                                    runCatching { galleryFallbackPicker.launch("image/*") }
                                }
                            },
                            onUpdateTheme = onUpdateTheme
                        )
                    }
                    CustomizerSection.STYLE -> {
                        TypographyAndBoxControls(
                            theme = theme,
                            onUpdateTheme = onUpdateTheme
                        )
                    }
                    CustomizerSection.LAYOUT -> {
                        LayoutControls(
                            theme = theme,
                            onUpdateTheme = onUpdateTheme
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Bottom Apply Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surface)
                    .border(0.5.dp, colors.outline)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onClose,
                    shape = CircleShape,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Done", color = colors.inkPrimary)
                }
                Button(
                    onClick = onApplyWallpaper,
                    enabled = !isApplying,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accentVibrant,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    if (isApplying) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Applying…")
                    } else {
                        LockApplyIcon(tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Apply to $targetLabel", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun BackgroundControls(
    theme: WallThemeConfig,
    onChoosePhoto: () -> Unit,
    onBrowseGalleryFiles: () -> Unit,
    onUpdateTheme: ((WallThemeConfig) -> WallThemeConfig) -> Unit
) {
    val colors = LocalGlanceColors.current
    val photoThumb = remember(theme.photoPath) {
        theme.photoPath?.let { path ->
            val file = File(path)
            if (file.exists()) {
                val opts = BitmapFactory.Options().apply { inSampleSize = 6 }
                BitmapFactory.decodeFile(file.absolutePath, opts)?.asImageBitmap()
            } else null
        }
    }

    // Custom Photo Picker Card
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (theme.backgroundType == BackgroundType.PHOTO) 1.5.dp else 1.dp,
                color = if (theme.backgroundType == BackgroundType.PHOTO) colors.accent else colors.outline,
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onChoosePhoto),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (photoThumb != null) {
                    Image(
                        bitmap = photoThumb,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, colors.outline, RoundedCornerShape(10.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.accentSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        PhotoGalleryIcon(tint = colors.accent, size = 22.dp)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (theme.photoPath != null) "Change your photo" else "Use your own photo",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = colors.inkPrimary
                    )
                    Text(
                        text = "Pick from Photos or Gallery — 100% free",
                        fontSize = 12.sp,
                        color = colors.inkSecondary
                    )
                }
                if (theme.backgroundType == BackgroundType.PHOTO && theme.photoPath != null) {
                    CheckMarkIcon(tint = colors.accent, size = 18.dp)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onBrowseGalleryFiles,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = colors.surfaceMuted,
                        contentColor = colors.inkPrimary
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Open Photo Picker", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
                if (theme.photoPath != null && theme.backgroundType != BackgroundType.PHOTO) {
                    OutlinedButton(
                        onClick = { onUpdateTheme { it.copy(backgroundType = BackgroundType.PHOTO) } },
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text("Use saved photo", fontSize = 12.sp, color = colors.accent)
                    }
                }
            }
        }
    }

    if (theme.backgroundType == BackgroundType.PHOTO) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Photo dim overlay", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = colors.inkPrimary)
                Text("${(theme.photoOverlayDim * 100).toInt()}%", fontSize = 12.sp, color = colors.inkSecondary)
            }
            Slider(
                value = theme.photoOverlayDim,
                onValueChange = { dim -> onUpdateTheme { it.copy(photoOverlayDim = dim) } },
                valueRange = 0f..0.75f,
                colors = SliderDefaults.colors(
                    thumbColor = colors.accent,
                    activeTrackColor = colors.accent
                )
            )
        }
    }

    // Gradients Row
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Gradients (${WallPresets.gradients.size})", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.inkPrimary)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            WallPresets.gradients.forEach { preset ->
                val selected = theme.backgroundType == BackgroundType.GRADIENT && theme.gradientId == preset.id
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            onUpdateTheme {
                                it.copy(backgroundType = BackgroundType.GRADIENT, gradientId = preset.id)
                            }
                        }
                        .padding(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.verticalGradient(WallPresets.gradientComposeColors(preset)))
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) colors.accent else colors.outline,
                                shape = RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(colors.accent),
                                contentAlignment = Alignment.Center
                            ) {
                                CheckMarkIcon(tint = Color.White, size = 12.dp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = preset.name,
                        fontSize = 11.sp,
                        color = if (selected) colors.accent else colors.inkSecondary,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }
    }

    // Solids Row
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Solids (${WallPresets.solids.size})", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.inkPrimary)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            WallPresets.solids.forEach { preset ->
                val selected = theme.backgroundType == BackgroundType.SOLID && theme.solidId == preset.id
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            onUpdateTheme {
                                it.copy(backgroundType = BackgroundType.SOLID, solidId = preset.id)
                            }
                        }
                        .padding(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color(preset.colorArgb.toInt()))
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) colors.accent else colors.outline,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            CheckMarkIcon(
                                tint = if (preset.prefersLightInk) Color.White else Color(0xFF1C1A18),
                                size = 16.dp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = preset.name,
                        fontSize = 11.sp,
                        color = if (selected) colors.accent else colors.inkSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun TypographyAndBoxControls(
    theme: WallThemeConfig,
    onUpdateTheme: ((WallThemeConfig) -> WallThemeConfig) -> Unit
) {
    val colors = LocalGlanceColors.current

    // 10 Fonts
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Font (${WallFontStyle.entries.size} styles)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.inkPrimary)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            WallFontStyle.entries.forEach { font ->
                val selected = theme.fontStyle == font
                val family = when (font) {
                    WallFontStyle.ATTRACTIVE -> AttractiveFontFamily
                    WallFontStyle.EDITORIAL_SERIF,
                    WallFontStyle.SERIF_BOLD,
                    WallFontStyle.ITALIC_SERIF -> FontFamily.Serif
                    WallFontStyle.MONO,
                    WallFontStyle.MONO_BOLD -> FontFamily.Monospace
                    else -> FontFamily.SansSerif
                }
                val weight = when (font) {
                    WallFontStyle.BOLD_CAPS -> FontWeight.ExtraBold
                    WallFontStyle.SERIF_BOLD,
                    WallFontStyle.MONO_BOLD,
                    WallFontStyle.CONDENSED -> FontWeight.Bold
                    WallFontStyle.LIGHT_THIN -> FontWeight.Light
                    else -> FontWeight.Medium
                }
                val style = if (font == WallFontStyle.ITALIC_SERIF) FontStyle.Italic else FontStyle.Normal

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) colors.accentSoft else colors.surface,
                    modifier = Modifier
                        .border(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) colors.accent else colors.outline,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onUpdateTheme { it.copy(fontStyle = font) } }
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (font == WallFontStyle.BOLD_CAPS) "AA" else "Aa",
                            fontFamily = family,
                            fontWeight = weight,
                            fontStyle = style,
                            fontSize = 18.sp,
                            color = if (selected) colors.accent else colors.inkPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = font.label,
                            fontSize = 11.sp,
                            color = if (selected) colors.accent else colors.inkSecondary
                        )
                    }
                }
            }
        }
    }

    // Highlight Boxes
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Highlight Boxes (${HighlightBoxStyle.entries.size} styles)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.inkPrimary)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HighlightBoxStyle.entries.forEach { box ->
                val selected = theme.boxStyle == box
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) colors.accentSoft else colors.surface,
                    modifier = Modifier
                        .border(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) colors.accent else colors.outline,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onUpdateTheme { it.copy(boxStyle = box) } }
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val sampleBg = when (box) {
                            HighlightBoxStyle.DARK_PILL,
                            HighlightBoxStyle.ACCENT_BAR -> Color(0xFF1E1B1A)
                            HighlightBoxStyle.LIGHT_PILL -> Color.White
                            HighlightBoxStyle.SOFT_CREAM -> Color(0xFFF7F4EF)
                            HighlightBoxStyle.SAGE_TINT -> Color(0xFFD9E6D2)
                            HighlightBoxStyle.NEON_GLOW -> Color(0xFF101014)
                            HighlightBoxStyle.PLAIN_TEXT -> Color.Transparent
                            HighlightBoxStyle.GLASS_OUTLINE -> Color(0x281E1B1A)
                            HighlightBoxStyle.ACCENT_TAG -> colors.accent
                        }
                        val sampleTextColor = when (box) {
                            HighlightBoxStyle.DARK_PILL,
                            HighlightBoxStyle.ACCENT_TAG,
                            HighlightBoxStyle.ACCENT_BAR,
                            HighlightBoxStyle.NEON_GLOW -> Color.White
                            HighlightBoxStyle.SAGE_TINT -> Color(0xFF1A2D22)
                            HighlightBoxStyle.LIGHT_PILL,
                            HighlightBoxStyle.SOFT_CREAM -> Color(0xFF1C1A18)
                            else -> colors.inkPrimary
                        }
                        val sampleBorderColor = when (box) {
                            HighlightBoxStyle.NEON_GLOW -> Color(0xFFF47B54)
                            HighlightBoxStyle.GLASS_OUTLINE,
                            HighlightBoxStyle.LIGHT_PILL,
                            HighlightBoxStyle.SOFT_CREAM -> colors.outline
                            else -> null
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(sampleBg)
                                .then(
                                    if (sampleBorderColor != null) {
                                        Modifier.border(0.9.dp, sampleBorderColor, RoundedCornerShape(6.dp))
                                    } else Modifier
                                )
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (box == HighlightBoxStyle.ACCENT_BAR) {
                                    Box(
                                        modifier = Modifier
                                            .width(2.5.dp)
                                            .height(11.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFF47B54))
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Text("Note", fontSize = 11.sp, color = sampleTextColor, fontWeight = FontWeight.Medium)
                            }
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = box.label,
                            fontSize = 11.sp,
                            color = if (selected) colors.accent else colors.inkSecondary
                        )
                    }
                }
            }
        }
    }

    // Text Ink Contrast Override
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Text Ink (Plain & Glass)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.inkPrimary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextInkOverride.entries.forEach { ink ->
                val selected = theme.textInkOverride == ink
                FilterChip(
                    selected = selected,
                    onClick = { onUpdateTheme { it.copy(textInkOverride = ink) } },
                    label = { Text(ink.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.accentSoft,
                        selectedLabelColor = colors.accent
                    )
                )
            }
        }
    }
}

@Composable
private fun LayoutControls(
    theme: WallThemeConfig,
    onUpdateTheme: ((WallThemeConfig) -> WallThemeConfig) -> Unit
) {
    val colors = LocalGlanceColors.current

    // Alignment & Text Size
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Alignment", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.inkPrimary)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.outline, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                WallTextAlignment.entries.forEachIndexed { idx, align ->
                    val selected = theme.textAlignment == align
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) colors.accentSoft else Color.Transparent)
                            .clickable { onUpdateTheme { it.copy(textAlignment = align) } }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AlignLinesIcon(
                            alignmentIndex = idx,
                            tint = if (selected) colors.accent else colors.inkSecondary
                        )
                    }
                }
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Text Size", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.inkPrimary)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.outline, RoundedCornerShape(12.dp))
                    .padding(4.dp)
            ) {
                WallTextSize.entries.forEach { size ->
                    val selected = theme.textSize == size
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) colors.accentSoft else Color.Transparent)
                            .clickable { onUpdateTheme { it.copy(textSize = size) } }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when (size) {
                                WallTextSize.COMPACT -> "S"
                                WallTextSize.MEDIUM -> "M"
                                WallTextSize.LARGE -> "L"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) colors.accent else colors.inkSecondary
                        )
                    }
                }
            }
        }
    }

    // Vertical Position on Lock Screen
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Lock-screen Position", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.inkPrimary)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WallVerticalPosition.entries.forEach { pos ->
                val selected = theme.verticalPosition == pos
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) colors.accentSoft else colors.surface,
                    modifier = Modifier
                        .weight(1f)
                        .border(
                            1.dp,
                            if (selected) colors.accent else colors.outline,
                            RoundedCornerShape(12.dp)
                        )
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onUpdateTheme { it.copy(verticalPosition = pos) } }
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = pos.label,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (selected) colors.accent else colors.inkPrimary
                        )
                    }
                }
            }
        }
    }

    // Toggles
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.outline, RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Show completed notes", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = colors.inkPrimary)
                    Text("Display checked-off items with strikethrough", fontSize = 12.sp, color = colors.inkSecondary)
                }
                Switch(
                    checked = theme.showCompletedOnWall,
                    onCheckedChange = { v -> onUpdateTheme { it.copy(showCompletedOnWall = v) } },
                    colors = SwitchDefaults.colors(checkedTrackColor = colors.accent)
                )
            }
            HorizontalDivider(color = colors.outline.copy(alpha = 0.6f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Show wall title", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = colors.inkPrimary)
                    Text("Add an italic header above your notes", fontSize = 12.sp, color = colors.inkSecondary)
                }
                Switch(
                    checked = theme.showWallTitleOnWall,
                    onCheckedChange = { v -> onUpdateTheme { it.copy(showWallTitleOnWall = v) } },
                    colors = SwitchDefaults.colors(checkedTrackColor = colors.accent)
                )
            }
        }
    }
}
