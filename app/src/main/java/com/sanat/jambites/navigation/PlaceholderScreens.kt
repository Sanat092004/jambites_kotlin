package com.sanat.jambites.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sanat.jambites.R
import com.sanat.jambites.core.designsystem.theme.JambitesShapeTokens
import com.sanat.jambites.core.designsystem.theme.JambitesSpacing
import com.sanat.jambites.core.designsystem.theme.JambitesTheme

/**
 * Lightweight Phase 4–6 route placeholder so every Navigation 3 key resolves cleanly.
 */
@Composable
fun UpcomingPhasePlaceholder(
    title: String,
    phaseNote: String,
    detail: String?,
    contentPadding: PaddingValues,
    canNavigateBack: Boolean,
    onBack: () -> Unit,
    onGoCorridor: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors

    Surface(
        modifier = modifier.fillMaxSize(),
        color = colors.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(contentPadding)
                .padding(JambitesSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.lg),
        ) {
            if (canNavigateBack) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(JambitesSpacing.minTouchTarget),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = colors.onSurface,
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onSurface,
                    )
                }
            } else {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onSurface,
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = JambitesShapeTokens.card,
                color = colors.surface,
                border = BorderStroke(colors.borderStrokeWidth, colors.border),
            ) {
                Column(
                    modifier = Modifier.padding(JambitesSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Construction,
                        contentDescription = null,
                        tint = colors.primaryText,
                        modifier = Modifier.size(28.dp),
                    )
                    Text(
                        text = phaseNote,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                    )
                    if (!detail.isNullOrBlank()) {
                        Text(
                            text = detail,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    Button(
                        onClick = onGoCorridor,
                        modifier = Modifier.heightIn(min = JambitesSpacing.minTouchTarget),
                        shape = JambitesShapeTokens.pill,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primary,
                            contentColor = colors.onPrimary,
                        ),
                    ) {
                        Text(
                            text = stringResource(R.string.action_back_to_corridor),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}
