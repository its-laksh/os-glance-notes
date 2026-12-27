package com.patil.myapplication.ui.screens

import android.app.WallpaperManager
import android.content.Intent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patil.myapplication.model.NoteWall
import com.patil.myapplication.model.WallpaperTarget
import com.patil.myapplication.ui.components.CheckMarkIcon
import com.patil.myapplication.ui.components.LockScreenPreview
import com.patil.myapplication.ui.theme.AttractiveFontFamily
import com.patil.myapplication.ui.theme.LocalGlanceColors
import kotlin.random.Random

private data class ConfettiPiece(
    val xFraction: Float,
    val startY: Float,
    val speed: Float,
    val width: Float,
    val height: Float,
    val rotation: Float,
    val color: Color
)

@Composable
fun ApplySuccessOverlay(
    wall: NoteWall,
    target: WallpaperTarget,
    onSaveToGallery: () -> Unit,
    onDone: () -> Unit
) {
    val colors = LocalGlanceColors.current
    val context = LocalContext.current
    var showTroubleshootDialog by remember { mutableStateOf(false) }

    val confetti = remember {
        val palette = listOf(
            Color(0xFFC94A1E),
            Color(0xFFF47B54),
            Color(0xFF1C1A18),
            Color(0xFF6B8FD4),
            Color(0xFFE7B646)
        )
        List(22) { idx ->
            val rng = Random(idx * 37 + 11)
            ConfettiPiece(
                xFraction = rng.nextFloat(),
                startY = -0.15f - rng.nextFloat() * 0.45f,
                speed = 0.55f + rng.nextFloat() * 0.75f,
                width = 10f + rng.nextFloat() * 10f,
                height = 6f + rng.nextFloat() * 7f,
                rotation = rng.nextFloat() * 360f,
                color = palette[idx % palette.size]
            )
        }
    }

    val progress = remember { Animatable(0f) }
    LaunchedEffect(wall.id) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2200, easing = LinearEasing)
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = colors.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Subtle celebratory confetti
            Canvas(modifier = Modifier.fillMaxSize()) {
                val p = progress.value
                confetti.forEach { piece ->
                    val y = (piece.startY + p * piece.speed * 1.35f) * size.height
                    if (y in -40f..size.height * 0.8f) {
                        val alpha = (1f - (p * 0.9f)).coerceIn(0f, 1f)
                        val cx = piece.xFraction * size.width
                        rotate(piece.rotation + p * 140f, pivot = Offset(cx, y)) {
                            drawRect(
                                color = piece.color.copy(alpha = alpha),
                                topLeft = Offset(cx, y),
                                size = Size(piece.width, piece.height)
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Spacer(modifier = Modifier.weight(1f))

                // Framed preview with terracotta checkmark badge
                Box(contentAlignment = Alignment.BottomEnd) {
                    Box(
                        modifier = Modifier
                            .padding(end = 10.dp, bottom = 10.dp)
                            .shadow(16.dp, RoundedCornerShape(26.dp))
                    ) {
                        LockScreenPreview(
                            wall = wall,
                            cornerRadius = 26.dp,
                            scaleFactor = 0.72f,
                            bezelColor = Color(0xFF1A1816),
                            bezelWidth = 3.dp,
                            modifier = Modifier.height(320.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .shadow(8.dp, CircleShape)
                            .clip(CircleShape)
                            .background(colors.surface)
                            .padding(4.dp)
                            .clip(CircleShape)
                            .background(colors.accentVibrant),
                        contentAlignment = Alignment.Center
                    ) {
                        CheckMarkIcon(tint = Color.White, size = 26.dp)
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

                val targetHeading = when (target) {
                    WallpaperTarget.LOCK_SCREEN -> "It's on your lock screen."
                    WallpaperTarget.HOME_SCREEN -> "It's on your home screen."
                    WallpaperTarget.BOTH -> "It's on your screens."
                }

                Text(
                    text = targetHeading,
                    fontFamily = AttractiveFontFamily,
                    fontSize = 29.sp,
                    color = colors.inkPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (target == WallpaperTarget.HOME_SCREEN) {
                        "Go to your home screen and take a glance."
                    } else {
                        "Lock your phone and take a glance."
                    },
                    fontSize = 15.sp,
                    color = colors.inkSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = onDone,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.inkPrimary,
                        contentColor = colors.background
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text("Done", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                TextButton(onClick = { showTroubleshootDialog = true }) {
                    Text(
                        text = "Not showing up?",
                        color = colors.inkSecondary,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }

    if (showTroubleshootDialog) {
        AlertDialog(
            onDismissRequest = { showTroubleshootDialog = false },
            containerColor = colors.surface,
            title = {
                Text(
                    text = "Wallpaper not updating?",
                    fontFamily = AttractiveFontFamily,
                    fontSize = 22.sp,
                    color = colors.inkPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Some phone brands (Xiaomi/HyperOS, Vivo, Oppo, or Samsung Magazine Lock Screen) block third-party apps from directly replacing the lock-screen wallpaper.",
                        fontSize = 13.sp,
                        color = colors.inkSecondary
                    )
                    Text(
                        text = "Quick fixes:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.inkPrimary
                    )
                    Text(
                        text = "1. Turn off 'Glance' / 'Wallpaper Carousel' in your phone's Lock Screen settings.\n2. Or tap 'Save to Gallery' below and set the saved PNG as your lock screen from your Gallery app.",
                        fontSize = 13.sp,
                        color = colors.inkSecondary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveToGallery()
                        showTroubleshootDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent)
                ) {
                    Text("Save to Gallery", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER))
                        }.onFailure {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_SET_WALLPAPER))
                            }
                        }
                        showTroubleshootDialog = false
                    }
                ) {
                    Text("System Picker", color = colors.inkPrimary)
                }
            }
        )
    }
}
