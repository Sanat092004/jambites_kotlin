package com.sanat.jambites.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.text.style.TextDecoration
import com.sanat.jambites.R
import com.sanat.jambites.core.designsystem.theme.JambitesShapeTokens
import com.sanat.jambites.core.designsystem.theme.JambitesSpacing
import com.sanat.jambites.core.designsystem.theme.JambitesTheme
import com.sanat.jambites.core.designsystem.theme.tabular
import com.sanat.jambites.core.util.JambitesFormat

/**
 * Transparent price anchor showing selling price, strikethrough MRP, optional discount,
 * optional OFFLINE PRICE cue, and optional unit math (e.g., "₹10.67/tab").
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PriceAnchorTag(
    sellingPriceInr: Int,
    mrpInr: Int,
    modifier: Modifier = Modifier,
    showOfflinePriceBadge: Boolean = false,
    unitMathLabel: String? = null,
) {
    val colors = JambitesTheme.colors
    val sellingFormatted = JambitesFormat.inr(sellingPriceInr)
    val mrpFormatted = JambitesFormat.inr(mrpInr)
    val percentOff = JambitesFormat.percentOff(mrpInr = mrpInr, sellingInr = sellingPriceInr)
    val priceCd = stringResource(R.string.price_cd_format, sellingFormatted, mrpFormatted)

    Column(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = priceCd
        },
        verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = sellingFormatted,
                style = MaterialTheme.typography.titleMedium.tabular().copy(
                    fontWeight = FontWeight.Bold,
                ),
                color = colors.onSurface,
            )

            if (mrpInr > sellingPriceInr) {
                Text(
                    text = stringResource(R.string.price_mrp_format, mrpFormatted),
                    style = MaterialTheme.typography.bodySmall.tabular().copy(
                        textDecoration = TextDecoration.LineThrough,
                    ),
                    color = colors.onSurfaceVariant,
                )
            }

            if (percentOff > 0) {
                Text(
                    text = stringResource(R.string.price_percent_off_format, percentOff),
                    style = MaterialTheme.typography.labelMedium.tabular(),
                    color = colors.clearEmerald,
                )
            }

            if (showOfflinePriceBadge) {
                Surface(
                    shape = JambitesShapeTokens.pill,
                    color = colors.primaryContainer,
                ) {
                    Text(
                        text = stringResource(R.string.price_offline_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onPrimaryContainer,
                        modifier = Modifier.padding(
                            horizontal = JambitesSpacing.sm,
                            vertical = JambitesSpacing.xxs,
                        ),
                    )
                }
            }
        }

        if (!unitMathLabel.isNullOrBlank()) {
            Text(
                text = unitMathLabel,
                style = MaterialTheme.typography.labelMedium.tabular(),
                color = colors.pharmacyBlue,
            )
        }
    }
}
