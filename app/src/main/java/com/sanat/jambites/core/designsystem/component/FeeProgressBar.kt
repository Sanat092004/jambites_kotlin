package com.sanat.jambites.core.designsystem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sanat.jambites.R
import com.sanat.jambites.core.designsystem.theme.JambitesShapeTokens
import com.sanat.jambites.core.designsystem.theme.JambitesSpacing
import com.sanat.jambites.core.designsystem.theme.JambitesTheme
import com.sanat.jambites.core.designsystem.theme.tabular
import com.sanat.jambites.core.util.JambitesFormat

/**
 * Progress bar toward the free-delivery threshold (default ₹99) with remaining amount copy.
 */
@Composable
fun FeeProgressBar(
    currentSubtotalInr: Int,
    freeDeliveryThresholdInr: Int = 99,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    val safeThreshold = freeDeliveryThresholdInr.coerceAtLeast(1)
    val remaining = (safeThreshold - currentSubtotalInr).coerceAtLeast(0)
    val isUnlocked = remaining == 0
    val targetFraction = (currentSubtotalInr.toFloat() / safeThreshold.toFloat()).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 320),
        label = "feeProgress",
    )

    val statusText = if (isUnlocked) {
        stringResource(R.string.fee_free_unlocked_format, JambitesFormat.inr(safeThreshold))
    } else {
        stringResource(R.string.fee_add_more_format, JambitesFormat.inr(remaining))
    }
    val cdText = stringResource(
        R.string.fee_progress_cd,
        JambitesFormat.inr(currentSubtotalInr),
        JambitesFormat.inr(safeThreshold),
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = "$statusText. $cdText"
            },
        shape = JambitesShapeTokens.cardCompact,
        color = if (isUnlocked) colors.clearEmeraldContainer else colors.surface,
        border = BorderStroke(
            width = colors.borderStrokeWidth,
            color = if (isUnlocked) colors.clearEmerald else colors.border,
        ),
    ) {
        Column(
            modifier = Modifier.padding(JambitesSpacing.md),
            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
            ) {
                Icon(
                    imageVector = if (isUnlocked) {
                        Icons.Rounded.CheckCircle
                    } else {
                        Icons.Rounded.LocalShipping
                    },
                    contentDescription = null,
                    tint = if (isUnlocked) colors.clearEmerald else colors.primaryText,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelLarge.tabular(),
                    color = if (isUnlocked) colors.onClearEmeraldContainer else colors.onSurface,
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(JambitesShapeTokens.pill)
                    .background(
                        if (isUnlocked) {
                            colors.clearEmerald.copy(alpha = 0.2f)
                        } else {
                            colors.surfaceSubtle
                        },
                    ),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedFraction)
                        .height(8.dp)
                        .clip(JambitesShapeTokens.pill)
                        .background(
                            if (isUnlocked) colors.clearEmerald else colors.primary,
                        ),
                )
            }
        }
    }
}
