package com.sanat.jambites.core.designsystem.component

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Dismisses any active snackbar before showing a new one and auto-dismisses short
 * confirmation pills after ~1.9 s so they don't linger over bill totals or order history.
 */
suspend fun SnackbarHostState.showSingleSnackbar(
    message: String,
    actionLabel: String? = null,
    duration: SnackbarDuration = SnackbarDuration.Short,
): SnackbarResult {
    currentSnackbarData?.dismiss()
    val timeoutMs = when (duration) {
        SnackbarDuration.Short -> if (actionLabel != null) 2_800L else 1_900L
        SnackbarDuration.Long -> 3_800L
        SnackbarDuration.Indefinite -> null
    }
    if (timeoutMs == null) {
        return showSnackbar(
            message = message,
            actionLabel = actionLabel,
            duration = SnackbarDuration.Indefinite,
        )
    }
    return coroutineScope {
        val dismissJob = launch {
            delay(timeoutMs)
            currentSnackbarData?.dismiss()
        }
        try {
            showSnackbar(
                message = message,
                actionLabel = actionLabel,
                duration = SnackbarDuration.Indefinite,
            )
        } finally {
            dismissJob.cancel()
        }
    }
}
