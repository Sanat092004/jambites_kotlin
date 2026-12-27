package com.sanat.jambites.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.dp

/**
 * 4.dp base layout grid matching docs/design.md.
 */
@Immutable
object JambitesSpacing {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
    val minTouchTarget = 48.dp
}

val JambitesShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(18.dp),
)

@Immutable
object JambitesShapeTokens {
    val pill = RoundedCornerShape(999.dp)
    val card = RoundedCornerShape(16.dp)
    val cardCompact = RoundedCornerShape(14.dp)
    val sheet = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
}

@Immutable
object JambitesElevation {
    val none = 0.dp
    val low = 1.dp
    val card = 2.dp
    val floating = 4.dp
    val bar = 6.dp
}
