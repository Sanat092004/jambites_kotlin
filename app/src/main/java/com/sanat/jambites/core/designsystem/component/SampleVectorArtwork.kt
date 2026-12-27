package com.sanat.jambites.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sanat.jambites.R
import com.sanat.jambites.core.designsystem.theme.JambitesShapeTokens
import com.sanat.jambites.core.designsystem.theme.JambitesSpacing
import com.sanat.jambites.core.designsystem.theme.JambitesTheme
import com.sanat.jambites.core.designsystem.theme.tabular

enum class CategoryArtType {
    SNACKS,
    DRINKS,
    PHARMACY,
    ESSENTIALS,
}

enum class SampleRxVariant(
    val titleRes: Int,
    val medicineLineRes: Int,
    val isBlurryDemo: Boolean = false,
) {
    COLD_FEVER(
        titleRes = R.string.sample_rx_label_1,
        medicineLineRes = R.string.sample_rx_med_1,
    ),
    ANTIBIOTIC_STRIP(
        titleRes = R.string.sample_rx_label_2,
        medicineLineRes = R.string.sample_rx_med_2,
    ),
    ACIDITY_CARE(
        titleRes = R.string.sample_rx_label_3,
        medicineLineRes = R.string.sample_rx_med_3,
    ),
    BLUR_RETAKE(
        titleRes = R.string.sample_rx_label_4,
        medicineLineRes = R.string.sample_rx_med_4,
        isBlurryDemo = true,
    ),
}

/**
 * Procedural amber road-pin + express teal lightning/bite mark matching the launcher icon.
 */
@Composable
fun TrafficPinArt(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    val colors = JambitesTheme.colors
    val pinCd = stringResource(R.string.art_pin_cd)

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = pinCd },
    ) {
        val w = this.size.width
        val h = this.size.height

        val pinPath = Path().apply {
            moveTo(w * 0.50f, h * 0.08f)
            cubicTo(w * 0.24f, h * 0.08f, w * 0.12f, h * 0.27f, w * 0.12f, h * 0.45f)
            cubicTo(w * 0.12f, h * 0.68f, w * 0.50f, h * 0.94f, w * 0.50f, h * 0.94f)
            cubicTo(w * 0.50f, h * 0.94f, w * 0.88f, h * 0.68f, w * 0.88f, h * 0.45f)
            cubicTo(w * 0.88f, h * 0.27f, w * 0.76f, h * 0.08f, w * 0.50f, h * 0.08f)
            close()
        }
        drawPath(path = pinPath, color = colors.primary)

        drawCircle(
            color = Color(0xFF14181B),
            radius = w * 0.24f,
            center = Offset(w * 0.50f, h * 0.44f),
        )

        val boltPath = Path().apply {
            moveTo(w * 0.54f, h * 0.27f)
            lineTo(w * 0.38f, h * 0.47f)
            lineTo(w * 0.49f, h * 0.47f)
            lineTo(w * 0.45f, h * 0.61f)
            lineTo(w * 0.62f, h * 0.41f)
            lineTo(w * 0.51f, h * 0.41f)
            close()
        }
        drawPath(path = boltPath, color = Color(0xFF2DD4BF))
    }
}

/**
 * Procedural category tile art avoiding third-party imagery or copyrighted logos.
 */
@Composable
fun CategoryTileArt(
    type: CategoryArtType,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
) {
    val colors = JambitesTheme.colors
    val spec = when (type) {
        CategoryArtType.SNACKS -> CategoryArtSpec(
            icon = Icons.Rounded.Fastfood,
            labelRes = R.string.art_category_snacks,
            container = colors.primaryContainer,
            tint = colors.onPrimaryContainer,
            accent = colors.primary,
        )
        CategoryArtType.DRINKS -> CategoryArtSpec(
            icon = Icons.Rounded.LocalCafe,
            labelRes = R.string.art_category_drinks,
            container = colors.expressTealContainer,
            tint = colors.onExpressTealContainer,
            accent = colors.expressTeal,
        )
        CategoryArtType.PHARMACY -> CategoryArtSpec(
            icon = Icons.Rounded.LocalPharmacy,
            labelRes = R.string.art_category_pharmacy,
            container = colors.pharmacyBlueContainer,
            tint = colors.onPharmacyBlueContainer,
            accent = colors.pharmacyBlue,
        )
        CategoryArtType.ESSENTIALS -> CategoryArtSpec(
            icon = Icons.Rounded.BatteryChargingFull,
            labelRes = R.string.art_category_essentials,
            container = colors.clearEmeraldContainer,
            tint = colors.onClearEmeraldContainer,
            accent = colors.clearEmerald,
        )
    }

    val cdLabel = stringResource(spec.labelRes)
    Surface(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = cdLabel },
        shape = JambitesShapeTokens.cardCompact,
        color = spec.container,
        border = BorderStroke(1.dp, spec.accent.copy(alpha = 0.45f)),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawLine(
                    color = spec.accent.copy(alpha = 0.16f),
                    start = Offset(0f, this.size.height * 0.85f),
                    end = Offset(this.size.width * 0.85f, 0f),
                    strokeWidth = 10f,
                    cap = StrokeCap.Round,
                )
                drawCircle(
                    color = spec.accent.copy(alpha = 0.14f),
                    radius = this.size.width * 0.34f,
                    center = Offset(this.size.width * 0.86f, this.size.height * 0.86f),
                )
            }
            Icon(
                imageVector = spec.icon,
                contentDescription = null,
                tint = spec.tint,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(size * 0.44f),
            )
        }
    }
}

/**
 * Local vector mock prescription card explicitly stamped SAMPLE ONLY (never real patient data).
 */
@Composable
fun SamplePrescriptionArt(
    variant: SampleRxVariant,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
) {
    val colors = JambitesTheme.colors
    val stampColor = if (variant.isBlurryDemo) colors.jamCrimson else colors.pharmacyBlue
    val blurLineAlpha = if (variant.isBlurryDemo) 0.42f else 1f
    val borderColor = if (selected) colors.primary else colors.border

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = JambitesShapeTokens.cardCompact,
        color = colors.surface,
        border = BorderStroke(
            width = if (selected) 2.dp else colors.borderStrokeWidth,
            color = borderColor,
        ),
    ) {
        Box(modifier = Modifier.padding(JambitesSpacing.md)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(blurLineAlpha),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(variant.titleRes),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "Rx",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.pharmacyBlue,
                    )
                }

                Text(
                    text = stringResource(R.string.sample_rx_dr_line),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.alpha(blurLineAlpha),
                )

                Text(
                    text = stringResource(R.string.sample_rx_patient_line),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.alpha(blurLineAlpha),
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = JambitesSpacing.xxs)
                        .background(
                            color = if (variant.isBlurryDemo) {
                                colors.jamCrimsonContainer
                            } else {
                                colors.surfaceSubtle
                            },
                            shape = JambitesShapeTokens.cardCompact,
                        )
                        .padding(horizontal = JambitesSpacing.sm, vertical = JambitesSpacing.xs),
                ) {
                    Text(
                        text = stringResource(variant.medicineLineRes),
                        style = MaterialTheme.typography.labelMedium.tabular(),
                        color = if (variant.isBlurryDemo) colors.jamCrimson else colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Text(
                    text = stringResource(R.string.sample_rx_date_line),
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.alpha(blurLineAlpha),
                )
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .rotate(-10f),
                shape = JambitesShapeTokens.pill,
                color = colors.surface.copy(alpha = 0.92f),
                border = BorderStroke(1.5.dp, stampColor),
            ) {
                Text(
                    text = stringResource(R.string.sample_only_stamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = stampColor,
                    modifier = Modifier.padding(
                        horizontal = JambitesSpacing.sm,
                        vertical = JambitesSpacing.xxs,
                    ),
                )
            }
        }
    }
}

private data class CategoryArtSpec(
    val icon: ImageVector,
    val labelRes: Int,
    val container: Color,
    val tint: Color,
    val accent: Color,
)
