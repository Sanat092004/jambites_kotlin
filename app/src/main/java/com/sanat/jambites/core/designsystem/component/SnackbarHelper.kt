package com.sanat.jambites.core.designsystem.component

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState

/**
 * Dismisses any active snackbar before showing a new one so rapid taps never queue stale banners.
 */
suspend fun SnackbarHostState.showSingleSnackbar(
    message: String,
    duration: SnackbarDuration = SnackbarDuration.Short,
) {
    currentSnackbarData?.dismiss()
    showSnackbar(message = message, duration = duration)
}
