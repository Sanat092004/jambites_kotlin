package com.sanat.jambites.core.designsystem.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sanat.jambites.R
import com.sanat.jambites.core.designsystem.theme.JambitesShapeTokens
import com.sanat.jambites.core.designsystem.theme.JambitesSpacing
import com.sanat.jambites.core.designsystem.theme.JambitesTheme

/**
 * Subtle animated placeholder block used instead of indefinite circular spinners.
 */
@Composable
fun JambitesShimmerSkeleton(
    modifier: Modifier = Modifier,
    height: Dp = 16.dp,
    shape: Shape = JambitesShapeTokens.cardCompact,
) {
    val colors = JambitesTheme.colors
    val transition = rememberInfiniteTransition(label = "jambitesShimmer")
    val shimmerOffset by transition.animateFloat(
        initialValue = -400f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmerOffset",
    )
    val brush = Brush.linearGradient(
        colors = listOf(
            colors.shimmerBase,
            colors.shimmerHighlight,
            colors.shimmerBase,
        ),
        start = Offset(shimmerOffset, 0f),
        end = Offset(shimmerOffset + 320f, 180f),
    )
    val loadingCd = stringResource(R.string.loading_placeholder_cd)

    Box(
        modifier = modifier
            .height(height)
            .clip(shape)
            .background(brush)
            .semantics { contentDescription = loadingCd },
    )
}

/**
 * Ready-made card skeleton for vendor/item feeds during simulated loading states.
 */
@Composable
fun JambitesCardSkeleton(
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = JambitesShapeTokens.card,
        color = colors.surface,
        border = BorderStroke(colors.borderStrokeWidth, colors.border.copy(alpha = 0.25f)),
    ) {
        Row(
            modifier = Modifier.padding(JambitesSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
        ) {
            JambitesShimmerSkeleton(
                modifier = Modifier.size(64.dp),
                height = 64.dp,
                shape = JambitesShapeTokens.cardCompact,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
            ) {
                JambitesShimmerSkeleton(
                    modifier = Modifier.fillMaxWidth(0.7f),
                    height = 16.dp,
                    shape = JambitesShapeTokens.pill,
                )
                JambitesShimmerSkeleton(
                    modifier = Modifier.fillMaxWidth(0.45f),
                    height = 12.dp,
                    shape = JambitesShapeTokens.pill,
                )
                JambitesShimmerSkeleton(
                    modifier = Modifier.fillMaxWidth(0.32f),
                    height = 18.dp,
                    shape = JambitesShapeTokens.pill,
                )
            }
        }
    }
}
