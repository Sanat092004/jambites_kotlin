package com.sanat.jambites.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Supported visual modes. DAYLIGHT_HIGH_GLARE is the default for outdoor/sunlight readability.
 */
enum class ThemeMode {
    DAYLIGHT_HIGH_GLARE,
    DARK,
    SYSTEM,
    ;

    fun next(): ThemeMode = when (this) {
        DAYLIGHT_HIGH_GLARE -> DARK
        DARK -> SYSTEM
        SYSTEM -> DAYLIGHT_HIGH_GLARE
    }
}

@Immutable
data class JambitesColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceSubtle: Color,
    val border: Color,
    val borderStrokeWidth: Dp,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val primary: Color,
    val primaryText: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val expressTeal: Color,
    val expressTealContainer: Color,
    val onExpressTealContainer: Color,
    val jamCrimson: Color,
    val jamCrimsonContainer: Color,
    val onJamCrimsonContainer: Color,
    val clearEmerald: Color,
    val clearEmeraldContainer: Color,
    val onClearEmeraldContainer: Color,
    val pharmacyBlue: Color,
    val pharmacyBlueContainer: Color,
    val onPharmacyBlueContainer: Color,
    val shimmerBase: Color,
    val shimmerHighlight: Color,
    val scrim: Color,
)

/**
 * Daylight High-Glare palette matching docs/design.md.
 * Primary amber text uses #B45309 on white/light backgrounds to preserve >= 4.5:1 contrast.
 */
val DaylightJambitesColors = JambitesColors(
    isDark = false,
    background = Color(0xFFFAFAFA),
    surface = Color(0xFFFFFFFF),
    surfaceSubtle = Color(0xFFF3F4F6),
    border = Color(0xFF1F2421),
    borderStrokeWidth = 1.5.dp,
    onSurface = Color(0xFF111312),
    onSurfaceVariant = Color(0xFF424A46),
    primary = Color(0xFFD97706),
    primaryText = Color(0xFFB45309),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFEF3C7),
    onPrimaryContainer = Color(0xFF78350F),
    expressTeal = Color(0xFF0F766E),
    expressTealContainer = Color(0xFFCCFBF1),
    onExpressTealContainer = Color(0xFF115E59),
    jamCrimson = Color(0xFFB91C1C),
    jamCrimsonContainer = Color(0xFFFEE2E2),
    onJamCrimsonContainer = Color(0xFF7F1D1D),
    clearEmerald = Color(0xFF15803D),
    clearEmeraldContainer = Color(0xFFDCFCE7),
    onClearEmeraldContainer = Color(0xFF14532D),
    pharmacyBlue = Color(0xFF1D4ED8),
    pharmacyBlueContainer = Color(0xFFDBEAFE),
    onPharmacyBlueContainer = Color(0xFF1E3A8A),
    shimmerBase = Color(0xFFE5E7EB),
    shimmerHighlight = Color(0xFFF3F4F6),
    scrim = Color(0x66000000),
)

/**
 * Dark Mode (low-glare night driving/passenger view) palette matching docs/design.md.
 */
val DarkJambitesColors = JambitesColors(
    isDark = true,
    background = Color(0xFF0E1113),
    surface = Color(0xFF171C20),
    surfaceSubtle = Color(0xFF1F262B),
    border = Color(0xFF2A3238),
    borderStrokeWidth = 1.dp,
    onSurface = Color(0xFFF3F5F7),
    onSurfaceVariant = Color(0xFFB8C2CA),
    primary = Color(0xFFF59E0B),
    primaryText = Color(0xFFFBBF24),
    onPrimary = Color(0xFF111312),
    primaryContainer = Color(0xFF3A2807),
    onPrimaryContainer = Color(0xFFFDE68A),
    expressTeal = Color(0xFF2DD4BF),
    expressTealContainer = Color(0xFF0D2E2B),
    onExpressTealContainer = Color(0xFF99F6E4),
    jamCrimson = Color(0xFFF87171),
    jamCrimsonContainer = Color(0xFF3B1517),
    onJamCrimsonContainer = Color(0xFFFECACA),
    clearEmerald = Color(0xFF4ADE80),
    clearEmeraldContainer = Color(0xFF10301C),
    onClearEmeraldContainer = Color(0xFFBBF7D0),
    pharmacyBlue = Color(0xFF60A5FA),
    pharmacyBlueContainer = Color(0xFF112645),
    onPharmacyBlueContainer = Color(0xFFBFDBFE),
    shimmerBase = Color(0xFF1F262B),
    shimmerHighlight = Color(0xFF2C353C),
    scrim = Color(0x99000000),
)

val DaylightMaterialColorScheme: ColorScheme = lightColorScheme(
    primary = DaylightJambitesColors.primary,
    onPrimary = DaylightJambitesColors.onPrimary,
    primaryContainer = DaylightJambitesColors.primaryContainer,
    onPrimaryContainer = DaylightJambitesColors.onPrimaryContainer,
    secondary = DaylightJambitesColors.expressTeal,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = DaylightJambitesColors.expressTealContainer,
    onSecondaryContainer = DaylightJambitesColors.onExpressTealContainer,
    tertiary = DaylightJambitesColors.pharmacyBlue,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = DaylightJambitesColors.pharmacyBlueContainer,
    onTertiaryContainer = DaylightJambitesColors.onPharmacyBlueContainer,
    background = DaylightJambitesColors.background,
    onBackground = DaylightJambitesColors.onSurface,
    surface = DaylightJambitesColors.surface,
    onSurface = DaylightJambitesColors.onSurface,
    surfaceVariant = DaylightJambitesColors.surfaceSubtle,
    onSurfaceVariant = DaylightJambitesColors.onSurfaceVariant,
    outline = DaylightJambitesColors.border,
    outlineVariant = Color(0xFFD1D5DB),
    error = DaylightJambitesColors.jamCrimson,
    onError = Color(0xFFFFFFFF),
    errorContainer = DaylightJambitesColors.jamCrimsonContainer,
    onErrorContainer = DaylightJambitesColors.onJamCrimsonContainer,
    scrim = DaylightJambitesColors.scrim,
)

val DarkMaterialColorScheme: ColorScheme = darkColorScheme(
    primary = DarkJambitesColors.primary,
    onPrimary = DarkJambitesColors.onPrimary,
    primaryContainer = DarkJambitesColors.primaryContainer,
    onPrimaryContainer = DarkJambitesColors.onPrimaryContainer,
    secondary = DarkJambitesColors.expressTeal,
    onSecondary = Color(0xFF042F2E),
    secondaryContainer = DarkJambitesColors.expressTealContainer,
    onSecondaryContainer = DarkJambitesColors.onExpressTealContainer,
    tertiary = DarkJambitesColors.pharmacyBlue,
    onTertiary = Color(0xFF0B192C),
    tertiaryContainer = DarkJambitesColors.pharmacyBlueContainer,
    onTertiaryContainer = DarkJambitesColors.onPharmacyBlueContainer,
    background = DarkJambitesColors.background,
    onBackground = DarkJambitesColors.onSurface,
    surface = DarkJambitesColors.surface,
    onSurface = DarkJambitesColors.onSurface,
    surfaceVariant = DarkJambitesColors.surfaceSubtle,
    onSurfaceVariant = DarkJambitesColors.onSurfaceVariant,
    outline = DarkJambitesColors.border,
    outlineVariant = Color(0xFF3A444C),
    error = DarkJambitesColors.jamCrimson,
    onError = Color(0xFF450A0A),
    errorContainer = DarkJambitesColors.jamCrimsonContainer,
    onErrorContainer = DarkJambitesColors.onJamCrimsonContainer,
    scrim = DarkJambitesColors.scrim,
)

val LocalJambitesColors = staticCompositionLocalOf { DaylightJambitesColors }
