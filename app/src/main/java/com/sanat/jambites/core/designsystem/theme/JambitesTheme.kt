package com.sanat.jambites.core.designsystem.theme

import android.app.Activity
import android.graphics.drawable.ColorDrawable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

object JambitesTheme {
    val colors: JambitesColors
        @Composable
        @ReadOnlyComposable
        get() = LocalJambitesColors.current
}

@Composable
fun JambitesTheme(
    themeMode: ThemeMode = ThemeMode.DAYLIGHT_HIGH_GLARE,
    content: @Composable () -> Unit,
) {
    val isDark = when (themeMode) {
        ThemeMode.DAYLIGHT_HIGH_GLARE -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val jambitesColors = if (isDark) DarkJambitesColors else DaylightJambitesColors
    val materialScheme = if (isDark) DarkMaterialColorScheme else DaylightMaterialColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            window.setBackgroundDrawable(ColorDrawable(jambitesColors.background.toArgb()))
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !isDark
            insetsController.isAppearanceLightNavigationBars = !isDark
        }
    }

    CompositionLocalProvider(LocalJambitesColors provides jambitesColors) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = JambitesTypography,
            shapes = JambitesShapes,
            content = content,
        )
    }
}
