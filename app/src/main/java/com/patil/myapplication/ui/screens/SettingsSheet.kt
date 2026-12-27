package com.patil.myapplication.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patil.myapplication.model.AppThemeMode
import com.patil.myapplication.model.WallpaperTarget
import com.patil.myapplication.ui.components.CheckMarkIcon
import com.patil.myapplication.ui.components.CloseCrossIcon
import com.patil.myapplication.ui.theme.AttractiveFontFamily
import com.patil.myapplication.ui.theme.LocalGlanceColors

@Composable
fun SettingsScreen(
    themeMode: AppThemeMode,
    defaultTarget: WallpaperTarget,
    activeWallName: String,
    completedCountInActiveWall: Int,
    onSetThemeMode: (AppThemeMode) -> Unit,
    onSetDefaultTarget: (WallpaperTarget) -> Unit,
    onClearCompleted: () -> Unit,
    onSaveActiveWallPng: () -> Unit,
    onExportJson: () -> String,
    onImportJson: (String) -> Result<Unit>,
    onResetStarterWalls: () -> Unit,
    onClose: () -> Unit
) {
    val colors = LocalGlanceColors.current
    val context = LocalContext.current

    var showImportDialog by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }
    var importError by remember { mutableStateOf<String?>(null) }
    var showResetConfirm by remember { mutableStateOf(false) }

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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    CloseCrossIcon(tint = colors.inkPrimary)
                }
                Text(
                    text = "Settings",
                    fontFamily = AttractiveFontFamily,
                    fontSize = 24.sp,
                    color = colors.inkPrimary
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Zero Ads / Zero Plus Banner
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.accentSoft,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.accent.copy(alpha = 0.28f), RoundedCornerShape(18.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(colors.accent),
                            contentAlignment = Alignment.Center
                        ) {
                            CheckMarkIcon(tint = Color.White, size = 18.dp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "100% Free & Unlocked",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = colors.inkPrimary
                            )
                            Text(
                                text = "Zero ads, zero trackers, and no Plus subscription. Every wall, font, and custom photo works offline.",
                                fontSize = 12.sp,
                                color = colors.inkSecondary,
                                lineHeight = 17.sp
                            )
                        }
                    }
                }

                // App Appearance
                SettingsGroup(title = "Appearance") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppThemeMode.entries.forEach { mode ->
                            val selected = themeMode == mode
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) colors.accentSoft else colors.background,
                                modifier = Modifier
                                    .weight(1f)
                                    .border(
                                        1.dp,
                                        if (selected) colors.accent else colors.outline,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSetThemeMode(mode) }
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = mode.label,
                                        fontSize = 13.sp,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (selected) colors.accent else colors.inkPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                // Wallpaper Target
                SettingsGroup(title = "Apply Wallpaper To") {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        WallpaperTarget.entries.forEachIndexed { idx, target ->
                            val selected = defaultTarget == target
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSetDefaultTarget(target) }
                                    .padding(horizontal = 16.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = target.label,
                                    fontSize = 15.sp,
                                    color = colors.inkPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                RadioButton(
                                    selected = selected,
                                    onClick = { onSetDefaultTarget(target) },
                                    colors = RadioButtonDefaults.colors(selectedColor = colors.accent)
                                )
                            }
                            if (idx < WallpaperTarget.entries.lastIndex) {
                                HorizontalDivider(color = colors.outline.copy(alpha = 0.5f))
                            }
                        }
                    }
                }

                // Wall Utilities & Backup
                SettingsGroup(title = "Notes & Backup") {
                    Column {
                        SettingsActionRow(
                            title = "Clear completed in $activeWallName",
                            subtitle = if (completedCountInActiveWall > 0) {
                                "Remove $completedCountInActiveWall checked note(s)"
                            } else {
                                "No completed notes right now"
                            },
                            enabled = completedCountInActiveWall > 0,
                            onClick = onClearCompleted
                        )
                        HorizontalDivider(color = colors.outline.copy(alpha = 0.5f))
                        SettingsActionRow(
                            title = "Save $activeWallName wallpaper as PNG",
                            subtitle = "Export high-res image to Pictures/GlanceNotes",
                            onClick = onSaveActiveWallPng
                        )
                        HorizontalDivider(color = colors.outline.copy(alpha = 0.5f))
                        SettingsActionRow(
                            title = "Export all walls (JSON backup)",
                            subtitle = "Share or save your notes locally",
                            onClick = {
                                val json = onExportJson()
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "O's glance notes Backup")
                                    putExtra(Intent.EXTRA_TEXT, json)
                                }
                                context.startActivity(Intent.createChooser(intent, "Export O's glance notes Backup"))
                            }
                        )
                        HorizontalDivider(color = colors.outline.copy(alpha = 0.5f))
                        SettingsActionRow(
                            title = "Restore from JSON backup",
                            subtitle = "Paste a previously exported backup",
                            onClick = {
                                importText = ""
                                importError = null
                                showImportDialog = true
                            }
                        )
                        HorizontalDivider(color = colors.outline.copy(alpha = 0.5f))
                        SettingsActionRow(
                            title = "Reset to starter walls",
                            subtitle = "Restore default Home, Work & Shopping walls",
                            titleColor = colors.accent,
                            onClick = { showResetConfirm = true }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            containerColor = colors.surface,
            title = { Text("Restore Backup", fontFamily = AttractiveFontFamily, fontSize = 22.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = importText,
                        onValueChange = {
                            importText = it
                            importError = null
                        },
                        placeholder = { Text("Paste O's glance notes JSON here…") },
                        minLines = 4,
                        maxLines = 8,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (importError != null) {
                        Text(importError!!, color = colors.accent, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onImportJson(importText)
                            .onSuccess { showImportDialog = false }
                            .onFailure { importError = it.localizedMessage ?: "Invalid backup JSON" }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                ) {
                    Text("Restore", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text("Cancel", color = colors.inkSecondary)
                }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = colors.surface,
            title = { Text("Reset all walls?", fontFamily = AttractiveFontFamily, fontSize = 22.sp) },
            text = { Text("This replaces your current walls with the starter Home, Work, and Shopping walls.") },
            confirmButton = {
                Button(
                    onClick = {
                        onResetStarterWalls()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                ) {
                    Text("Reset", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel", color = colors.inkSecondary)
                }
            }
        )
    }
}

@Composable
private fun SettingsGroup(
    title: String,
    content: @Composable () -> Unit
) {
    val colors = LocalGlanceColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.inkSecondary,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = colors.surface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, colors.outline, RoundedCornerShape(18.dp))
        ) {
            content()
        }
    }
}

@Composable
private fun SettingsActionRow(
    title: String,
    subtitle: String,
    enabled: Boolean = true,
    titleColor: Color? = null,
    onClick: () -> Unit
) {
    val colors = LocalGlanceColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = when {
                !enabled -> colors.inkMuted
                titleColor != null -> titleColor
                else -> colors.inkPrimary
            }
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            fontSize = 12.sp,
            color = if (enabled) colors.inkSecondary else colors.inkMuted
        )
    }
}
