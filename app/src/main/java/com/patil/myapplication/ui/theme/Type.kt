package com.patil.myapplication.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.patil.myapplication.R

// Used exclusively for the app name ("O's glance notes") on the main page
val LovelaceFontFamily = FontFamily(
    Font(R.font.lovelace_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.lovelace_regular, FontWeight.Medium, FontStyle.Normal),
    Font(R.font.lovelace_regular, FontWeight.SemiBold, FontStyle.Normal),
    Font(R.font.lovelace_bold_italic, FontWeight.Bold, FontStyle.Italic),
    Font(R.font.lovelace_bold_italic, FontWeight.SemiBold, FontStyle.Italic)
)

// Used for all other UI text across the application
val AttractiveFontFamily = FontFamily(
    Font(R.font.attractive_regular, FontWeight.Light, FontStyle.Normal),
    Font(R.font.attractive_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.attractive_regular, FontWeight.Medium, FontStyle.Normal),
    Font(R.font.attractive_regular, FontWeight.SemiBold, FontStyle.Normal),
    Font(R.font.attractive_regular, FontWeight.Bold, FontStyle.Normal),
    Font(R.font.attractive_italic, FontWeight.Light, FontStyle.Italic),
    Font(R.font.attractive_italic, FontWeight.Normal, FontStyle.Italic),
    Font(R.font.attractive_italic, FontWeight.Medium, FontStyle.Italic),
    Font(R.font.attractive_italic, FontWeight.SemiBold, FontStyle.Italic),
    Font(R.font.attractive_italic, FontWeight.Bold, FontStyle.Italic)
)

val Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = AttractiveFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 57.sp,
        lineHeight = 64.sp
    ),
    displayMedium = TextStyle(
        fontFamily = AttractiveFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 45.sp,
        lineHeight = 52.sp
    ),
    displaySmall = TextStyle(
        fontFamily = AttractiveFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = AttractiveFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 32.sp,
        lineHeight = 40.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = AttractiveFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = AttractiveFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 24.sp,
        lineHeight = 32.sp
    ),
    titleLarge = TextStyle(
        fontFamily = AttractiveFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = AttractiveFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = AttractiveFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = AttractiveFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 23.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = AttractiveFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = AttractiveFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = AttractiveFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = AttractiveFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = AttractiveFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)
