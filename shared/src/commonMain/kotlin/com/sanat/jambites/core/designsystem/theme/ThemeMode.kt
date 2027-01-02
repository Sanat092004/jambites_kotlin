package com.sanat.jambites.core.designsystem.theme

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

