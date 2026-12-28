package com.sanat.jambites.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sanat.jambites.R
import com.sanat.jambites.core.designsystem.theme.JambitesShapeTokens
import com.sanat.jambites.core.designsystem.theme.JambitesSpacing
import com.sanat.jambites.core.designsystem.theme.JambitesTheme

enum class DispatchBadgeType {
    FOOD_AND_BEV,
    ESSENTIALS,
    PHARMACY,
    EXPRESS,
    OTC,
    RX_REQUIRED,
}

/**
 * Compact semantic dispatch/compliance pills for Food & Bev, Pharmacy, Express, OTC, and Rx Required.
 */
@Composable
fun DispatchBadge(
    type: DispatchBadgeType,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    val spec = when (type) {
        DispatchBadgeType.FOOD_AND_BEV -> BadgeSpec(
            labelRes = R.string.dispatch_food_bev,
            icon = Icons.Rounded.Fastfood,
            container = colors.primaryContainer,
            content = colors.onPrimaryContainer,
            accent = colors.primary,
        )
        DispatchBadgeType.ESSENTIALS -> BadgeSpec(
            labelRes = R.string.dispatch_essentials,
            icon = Icons.Rounded.ShoppingBag,
            container = colors.clearEmeraldContainer,
            content = colors.onClearEmeraldContainer,
            accent = colors.clearEmerald,
        )
        DispatchBadgeType.PHARMACY -> BadgeSpec(
            labelRes = R.string.dispatch_pharmacy,
            icon = Icons.Rounded.LocalPharmacy,
            container = colors.pharmacyBlueContainer,
            content = colors.onPharmacyBlueContainer,
            accent = colors.pharmacyBlue,
        )
        DispatchBadgeType.EXPRESS -> BadgeSpec(
            labelRes = R.string.dispatch_express,
            icon = Icons.Rounded.ElectricBolt,
            container = colors.expressTealContainer,
            content = colors.onExpressTealContainer,
            accent = colors.expressTeal,
        )
        DispatchBadgeType.OTC -> BadgeSpec(
            labelRes = R.string.dispatch_otc,
            icon = Icons.Rounded.VerifiedUser,
            container = colors.clearEmeraldContainer,
            content = colors.onClearEmeraldContainer,
            accent = colors.clearEmerald,
        )
        DispatchBadgeType.RX_REQUIRED -> BadgeSpec(
            labelRes = R.string.dispatch_rx_required,
            icon = Icons.Rounded.Medication,
            container = colors.jamCrimsonContainer,
            content = colors.onJamCrimsonContainer,
            accent = colors.jamCrimson,
        )
    }

    Surface(
        modifier = modifier,
        shape = JambitesShapeTokens.pill,
        color = spec.container,
        border = BorderStroke(1.dp, spec.accent.copy(alpha = 0.55f)),
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = JambitesSpacing.sm,
                vertical = JambitesSpacing.xs,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
        ) {
            Icon(
                imageVector = spec.icon,
                contentDescription = null,
                tint = spec.content,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = stringResource(spec.labelRes),
                style = MaterialTheme.typography.labelSmall,
                color = spec.content,
                maxLines = 1,
            )
        }
    }
}

private data class BadgeSpec(
    val labelRes: Int,
    val icon: ImageVector,
    val container: Color,
    val content: Color,
    val accent: Color,
)
