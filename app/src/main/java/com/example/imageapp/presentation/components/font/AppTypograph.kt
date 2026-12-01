package com.example.imageapp.presentation.components.font

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily

import com.example.imageapp.R

val BaltimeFontFamily = FontFamily(
    Font(R.font.baltime, FontWeight.Normal)
)

private val DefaultTypography = Typography()

val Typography = Typography(
    displayLarge = DefaultTypography.displayLarge.copy(fontFamily = BaltimeFontFamily),
    displayMedium = DefaultTypography.displayMedium.copy(fontFamily = BaltimeFontFamily),
    displaySmall = DefaultTypography.displaySmall.copy(fontFamily = BaltimeFontFamily),
    headlineLarge = DefaultTypography.headlineLarge.copy(fontFamily = BaltimeFontFamily),
    headlineMedium = DefaultTypography.headlineMedium.copy(fontFamily = BaltimeFontFamily),
    headlineSmall = DefaultTypography.headlineSmall.copy(fontFamily = BaltimeFontFamily),
    titleLarge = DefaultTypography.titleLarge.copy(fontFamily = BaltimeFontFamily),
    titleMedium = DefaultTypography.titleMedium.copy(fontFamily = BaltimeFontFamily),
    titleSmall = DefaultTypography.titleSmall.copy(fontFamily = BaltimeFontFamily),
    bodyLarge = DefaultTypography.bodyLarge.copy(fontFamily = BaltimeFontFamily),
    bodyMedium = DefaultTypography.bodyMedium.copy(fontFamily = BaltimeFontFamily),
    bodySmall = DefaultTypography.bodySmall.copy(fontFamily = BaltimeFontFamily),
    labelLarge = DefaultTypography.labelLarge.copy(fontFamily = BaltimeFontFamily),
    labelMedium = DefaultTypography.labelMedium.copy(fontFamily = BaltimeFontFamily),
    labelSmall = DefaultTypography.labelSmall.copy(fontFamily = BaltimeFontFamily)
)