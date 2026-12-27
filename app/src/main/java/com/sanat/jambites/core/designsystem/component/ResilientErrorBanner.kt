package com.sanat.jambites.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
 * Inline resilient error banner whose Retry CTA is bound strictly to the failed request callback.
 */
@Composable
fun ResilientErrorBanner(
    reason: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = stringResource(R.string.error_default_title),
    retryable: Boolean = true,
) {
    val colors = JambitesTheme.colors

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = JambitesShapeTokens.cardCompact,
        color = colors.jamCrimsonContainer,
        border = BorderStroke(colors.borderStrokeWidth, colors.jamCrimson),
    ) {
        Row(
            modifier = Modifier.padding(JambitesSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
        ) {
            Icon(
                imageVector = Icons.Rounded.WifiOff,
                contentDescription = null,
                tint = colors.onJamCrimsonContainer,
                modifier = Modifier.size(22.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xxs),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onJamCrimsonContainer,
                )
                Text(
                    text = reason,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onJamCrimsonContainer.copy(alpha = 0.9f),
                )
            }
            if (retryable) {
                Button(
                    onClick = onRetry,
                    modifier = Modifier.heightIn(min = JambitesSpacing.minTouchTarget),
                    shape = JambitesShapeTokens.pill,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.jamCrimson,
                        contentColor = colors.surface,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(end = JambitesSpacing.xs)
                            .size(16.dp),
                    )
                    Text(
                        text = stringResource(R.string.action_retry),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}
