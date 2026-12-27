package com.sanat.jambites.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp

/**
 * Applies tabular numerals ("tnum") for prices, MRPs, ETAs, countdown timers, unit math, and PINs.
 */
fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")

/**
 * Generous Devanagari-safe line-height style so Hindi matras/conjuncts never clip top or bottom.
 */
private val IndicSafeLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

private val IndicSafePlatformStyle = PlatformTextStyle(
    includeFontPadding = true,
)

private val JambitesFontFamily: FontFamily = FontFamily.SansSerif

val JambitesTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = JambitesFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.25).sp,
        platformStyle = IndicSafePlatformStyle,
        lineHeightStyle = IndicSafeLineHeightStyle,
    ),
    headlineLarge = TextStyle(
        fontFamily = JambitesFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.2).sp,
        platformStyle = IndicSafePlatformStyle,
        lineHeightStyle = IndicSafeLineHeightStyle,
    ),
    headlineMedium = TextStyle(
        fontFamily = JambitesFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 30.sp,
        platformStyle = IndicSafePlatformStyle,
        lineHeightStyle = IndicSafeLineHeightStyle,
    ),
    headlineSmall = TextStyle(
        fontFamily = JambitesFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 26.sp,
        platformStyle = IndicSafePlatformStyle,
        lineHeightStyle = IndicSafeLineHeightStyle,
    ),
    titleLarge = TextStyle(
        fontFamily = JambitesFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 28.sp,
        platformStyle = IndicSafePlatformStyle,
        lineHeightStyle = IndicSafeLineHeightStyle,
    ),
    titleMedium = TextStyle(
        fontFamily = JambitesFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.1.sp,
        platformStyle = IndicSafePlatformStyle,
        lineHeightStyle = IndicSafeLineHeightStyle,
    ),
    titleSmall = TextStyle(
        fontFamily = JambitesFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.1.sp,
        platformStyle = IndicSafePlatformStyle,
        lineHeightStyle = IndicSafeLineHeightStyle,
    ),
    bodyLarge = TextStyle(
        fontFamily = JambitesFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp,
        platformStyle = IndicSafePlatformStyle,
        lineHeightStyle = IndicSafeLineHeightStyle,
    ),
    bodyMedium = TextStyle(
        fontFamily = JambitesFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.15.sp,
        platformStyle = IndicSafePlatformStyle,
        lineHeightStyle = IndicSafeLineHeightStyle,
    ),
    bodySmall = TextStyle(
        fontFamily = JambitesFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.2.sp,
        platformStyle = IndicSafePlatformStyle,
        lineHeightStyle = IndicSafeLineHeightStyle,
    ),
    labelLarge = TextStyle(
        fontFamily = JambitesFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
        platformStyle = IndicSafePlatformStyle,
        lineHeightStyle = IndicSafeLineHeightStyle,
    ),
    labelMedium = TextStyle(
        fontFamily = JambitesFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.25.sp,
        platformStyle = IndicSafePlatformStyle,
        lineHeightStyle = IndicSafeLineHeightStyle,
    ),
    labelSmall = TextStyle(
        fontFamily = JambitesFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.35.sp,
        platformStyle = IndicSafePlatformStyle,
        lineHeightStyle = IndicSafeLineHeightStyle,
    ),
)
