package com.sanat.jambites.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sanat.jambites.R
import com.sanat.jambites.core.designsystem.theme.JambitesShapeTokens
import com.sanat.jambites.core.designsystem.theme.JambitesSpacing
import com.sanat.jambites.core.designsystem.theme.JambitesTheme
import com.sanat.jambites.core.designsystem.theme.tabular

/**
 * Side-by-side 2-wheeler vs Car ETA comparison pill showing minutes saved via bypass lanes.
 */
@Composable
fun EtaDeltaPill(
    twoWheelerEtaMinutes: Int,
    carEtaMinutes: Int,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    val minutesSaved = (carEtaMinutes - twoWheelerEtaMinutes).coerceAtLeast(0)
    val a11yDescription = stringResource(
        R.string.eta_delta_cd,
        twoWheelerEtaMinutes,
        carEtaMinutes,
        minutesSaved,
    )

    Surface(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = a11yDescription
        },
        shape = JambitesShapeTokens.pill,
        color = colors.surface,
        border = BorderStroke(colors.borderStrokeWidth, colors.border),
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = JambitesSpacing.sm,
                vertical = JambitesSpacing.xs,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
            ) {
                Icon(
                    imageVector = Icons.Rounded.TwoWheeler,
                    contentDescription = null,
                    tint = colors.expressTeal,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = stringResource(R.string.eta_two_wheeler_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.expressTeal,
                )
                Text(
                    text = stringResource(R.string.eta_minutes_format, twoWheelerEtaMinutes),
                    style = MaterialTheme.typography.labelMedium.tabular().copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    color = colors.onSurface,
                )
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(14.dp)
                    .background(colors.border.copy(alpha = 0.35f)),
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
            ) {
                Icon(
                    imageVector = Icons.Rounded.DirectionsCar,
                    contentDescription = null,
                    tint = colors.jamCrimson,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = stringResource(R.string.eta_car_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
                Text(
                    text = stringResource(R.string.eta_minutes_format, carEtaMinutes),
                    style = MaterialTheme.typography.labelMedium.tabular(),
                    color = colors.onSurfaceVariant,
                )
            }

            if (minutesSaved > 0) {
                Surface(
                    shape = JambitesShapeTokens.pill,
                    color = colors.clearEmeraldContainer,
                ) {
                    Text(
                        text = stringResource(R.string.eta_saved_format, minutesSaved),
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = colors.onClearEmeraldContainer,
                        modifier = Modifier.padding(
                            horizontal = JambitesSpacing.sm,
                            vertical = JambitesSpacing.xxs,
                        ),
                    )
                }
            }
        }
    }
}
