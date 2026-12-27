package com.patil.myapplication.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import com.patil.myapplication.model.AppThemeMode

data class GlanceColors(
    val background: Color,
    val surface: Color,
    val surfaceMuted: Color,
    val outline: Color,
    val accent: Color,
    val accentVibrant: Color,
    val accentSoft: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val noticeAmber: Color,
    val isDark: Boolean
)

val LocalGlanceColors = staticCompositionLocalOf {
    GlanceColors(
        background = AlabasterBg,
        surface = WarmSurface,
        surfaceMuted = WarmSurfaceMuted,
        outline = WarmOutline,
        accent = Terracotta,
        accentVibrant = TerracottaVibrant,
        accentSoft = TerracottaSoft,
        inkPrimary = InkPrimary,
        inkSecondary = InkSecondary,
        inkMuted = InkMuted,
        noticeAmber = AmberNotice,
        isDark = false
    )
}

private val LightColorScheme = lightColorScheme(
    primary = Terracotta,
    onPrimary = Color.White,
    secondary = CoralAccent,
    onSecondary = Color.White,
    background = AlabasterBg,
    onBackground = InkPrimary,
    surface = WarmSurface,
    onSurface = InkPrimary,
    surfaceVariant = WarmSurfaceMuted,
    onSurfaceVariant = InkSecondary,
    outline = WarmOutline
)

private val DarkColorScheme = darkColorScheme(
    primary = CoralAccent,
    onPrimary = Color(0xFF1A0A04),
    secondary = Terracotta,
    onSecondary = Color.White,
    background = CharcoalBg,
    onBackground = DarkInkPrimary,
    surface = CharcoalSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = CharcoalSurfaceMuted,
    onSurfaceVariant = DarkInkSecondary,
    outline = CharcoalOutline
)

@Composable
fun GlanceNotesTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val glanceColors = if (darkTheme) {
        GlanceColors(
            background = CharcoalBg,
            surface = CharcoalSurface,
            surfaceMuted = CharcoalSurfaceMuted,
            outline = CharcoalOutline,
            accent = CoralAccent,
            accentVibrant = TerracottaVibrant,
            accentSoft = DarkTerracottaSoft,
            inkPrimary = DarkInkPrimary,
            inkSecondary = DarkInkSecondary,
            inkMuted = DarkInkMuted,
            noticeAmber = Color(0xFFE0A95B),
            isDark = true
        )
    } else {
        GlanceColors(
            background = AlabasterBg,
            surface = WarmSurface,
            surfaceMuted = WarmSurfaceMuted,
            outline = WarmOutline,
            accent = Terracotta,
            accentVibrant = TerracottaVibrant,
            accentSoft = TerracottaSoft,
            inkPrimary = InkPrimary,
            inkSecondary = InkSecondary,
            inkMuted = InkMuted,
            noticeAmber = AmberNotice,
            isDark = false
        )
    }

    CompositionLocalProvider(LocalGlanceColors provides glanceColors) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = Typography
        ) {
            ProvideTextStyle(value = TextStyle(fontFamily = AttractiveFontFamily)) {
                content()
            }
        }
    }
}
