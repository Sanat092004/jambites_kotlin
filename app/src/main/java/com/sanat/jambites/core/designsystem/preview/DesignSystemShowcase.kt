package com.sanat.jambites.core.designsystem.preview

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sanat.jambites.R
import com.sanat.jambites.core.designsystem.component.CategoryArtType
import com.sanat.jambites.core.designsystem.component.CategoryTileArt
import com.sanat.jambites.core.designsystem.component.DispatchBadge
import com.sanat.jambites.core.designsystem.component.DispatchBadgeType
import com.sanat.jambites.core.designsystem.component.EmptyStateCard
import com.sanat.jambites.core.designsystem.component.EtaDeltaPill
import com.sanat.jambites.core.designsystem.component.FeeProgressBar
import com.sanat.jambites.core.designsystem.component.JambitesCardSkeleton
import com.sanat.jambites.core.designsystem.component.JambitesTopBar
import com.sanat.jambites.core.designsystem.component.PriceAnchorTag
import com.sanat.jambites.core.designsystem.component.ResilientErrorBanner
import com.sanat.jambites.core.designsystem.component.SamplePrescriptionArt
import com.sanat.jambites.core.designsystem.component.SampleRxVariant
import com.sanat.jambites.core.designsystem.component.TrafficPinArt
import com.sanat.jambites.core.designsystem.component.showSingleSnackbar
import com.sanat.jambites.core.designsystem.theme.JambitesShapeTokens
import com.sanat.jambites.core.designsystem.theme.JambitesSpacing
import com.sanat.jambites.core.designsystem.theme.JambitesTheme
import com.sanat.jambites.core.designsystem.theme.ThemeMode
import com.sanat.jambites.core.i18n.AppLanguage
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DesignSystemShowcase(
    versionName: String,
    language: AppLanguage,
    themeMode: ThemeMode,
    onToggleLanguage: () -> Unit,
    onCycleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var subtotalInr by remember { mutableIntStateOf(64) }
    val retriedMessage = stringResource(R.string.showcase_error_retried)
    val themeDaylightLabel = stringResource(R.string.theme_daylight)
    val themeDarkLabel = stringResource(R.string.theme_dark)
    val themeSystemLabel = stringResource(R.string.theme_system)
    val themeSwitchedFormat = stringResource(R.string.theme_switched_format)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            JambitesTopBar(
                corridorTitle = stringResource(R.string.showcase_corridor_sample),
                language = language,
                themeMode = themeMode,
                onCorridorClick = {
                    subtotalInr = if (subtotalInr < 99) 128 else 64
                },
                onDemoClick = {
                    subtotalInr = if (subtotalInr < 99) 128 else 64
                },
                onToggleLanguage = onToggleLanguage,
                onCycleTheme = {
                    val nextMode = themeMode.next()
                    val nextLabel = when (nextMode) {
                        ThemeMode.DAYLIGHT_HIGH_GLARE -> themeDaylightLabel
                        ThemeMode.DARK -> themeDarkLabel
                        ThemeMode.SYSTEM -> themeSystemLabel
                    }
                    onCycleTheme()
                    scope.launch {
                        snackbarHostState.showSingleSnackbar(
                            message = String.format(themeSwitchedFormat, nextLabel),
                            duration = SnackbarDuration.Short,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
                .consumeWindowInsets(innerPadding),
            contentPadding = PaddingValues(
                start = JambitesSpacing.lg,
                top = JambitesSpacing.lg,
                end = JambitesSpacing.lg,
                bottom = navBarBottom + JambitesSpacing.xxl + JambitesSpacing.lg,
            ),
            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.lg),
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
                ) {
                    TrafficPinArt(size = 52.dp)
                    Column(verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xxs)) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.shell_tagline),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                        )
                        Text(
                            text = stringResource(R.string.shell_version_format, versionName),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primaryText,
                        )
                    }
                }
            }

            item {
                Text(
                    text = stringResource(R.string.showcase_hint_theme_mode),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }

            item {
                SectionHeader(title = stringResource(R.string.showcase_section_tokens))
                FlowRow(
                    modifier = Modifier.padding(top = JambitesSpacing.sm),
                    horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                ) {
                    ColorSwatchChip(label = stringResource(R.string.swatch_amber), swatch = colors.primary)
                    ColorSwatchChip(label = stringResource(R.string.swatch_teal), swatch = colors.expressTeal)
                    ColorSwatchChip(label = stringResource(R.string.swatch_crimson), swatch = colors.jamCrimson)
                    ColorSwatchChip(label = stringResource(R.string.swatch_emerald), swatch = colors.clearEmerald)
                    ColorSwatchChip(label = stringResource(R.string.swatch_blue), swatch = colors.pharmacyBlue)
                }
            }

            item {
                SectionHeader(title = stringResource(R.string.showcase_section_components))
                Column(
                    modifier = Modifier.padding(top = JambitesSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
                ) {
                    EtaDeltaPill(twoWheelerEtaMinutes = 12, carEtaMinutes = 19)

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                        verticalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                    ) {
                        DispatchBadgeType.entries.forEach { badge ->
                            DispatchBadge(type = badge)
                        }
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = JambitesShapeTokens.card,
                        color = colors.surface,
                        border = BorderStroke(colors.borderStrokeWidth, colors.border),
                    ) {
                        PriceAnchorTag(
                            sellingPriceInr = 121,
                            mrpInr = 145,
                            showOfflinePriceBadge = true,
                            unitMathLabel = stringResource(R.string.showcase_unit_sample),
                            modifier = Modifier.padding(JambitesSpacing.md),
                        )
                    }

                    FeeProgressBar(
                        currentSubtotalInr = subtotalInr,
                        freeDeliveryThresholdInr = 99,
                    )

                    JambitesCardSkeleton()

                    ResilientErrorBanner(
                        reason = stringResource(R.string.showcase_error_demo_reason),
                        onRetry = {
                            scope.launch {
                                snackbarHostState.showSingleSnackbar(retriedMessage)
                            }
                        },
                    )

                    EmptyStateCard(
                        onAction = {
                            subtotalInr = 64
                        },
                    )
                }
            }

            item {
                SectionHeader(title = stringResource(R.string.showcase_section_artwork))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = JambitesSpacing.sm),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    CategoryArtType.entries.forEach { category ->
                        CategoryTileArt(type = category, size = 68.dp)
                    }
                }
                Text(
                    text = stringResource(R.string.showcase_rx_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(top = JambitesSpacing.md, bottom = JambitesSpacing.sm),
                )
                Column(verticalArrangement = Arrangement.spacedBy(JambitesSpacing.sm)) {
                    SampleRxVariant.entries.forEachIndexed { index, variant ->
                        SamplePrescriptionArt(
                            variant = variant,
                            selected = index == 0,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(JambitesSpacing.md))
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = JambitesTheme.colors.onSurface,
    )
}

@Composable
private fun ColorSwatchChip(
    label: String,
    swatch: Color,
) {
    val colors = JambitesTheme.colors
    Surface(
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
            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(JambitesShapeTokens.pill)
                    .background(swatch),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurface,
            )
        }
    }
}

@Preview(
    name = "Daylight High-Glare (EN)",
    showBackground = true,
    widthDp = 412,
    heightDp = 915,
)
@Composable
private fun ShowcaseDaylightPreview() {
    JambitesTheme(themeMode = ThemeMode.DAYLIGHT_HIGH_GLARE) {
        DesignSystemShowcase(
            versionName = "0.2.0",
            language = AppLanguage.ENGLISH,
            themeMode = ThemeMode.DAYLIGHT_HIGH_GLARE,
            onToggleLanguage = {},
            onCycleTheme = {},
        )
    }
}

@Preview(
    name = "Dark Mode (EN)",
    showBackground = true,
    widthDp = 412,
    heightDp = 915,
)
@Composable
private fun ShowcaseDarkPreview() {
    JambitesTheme(themeMode = ThemeMode.DARK) {
        DesignSystemShowcase(
            versionName = "0.2.0",
            language = AppLanguage.ENGLISH,
            themeMode = ThemeMode.DARK,
            onToggleLanguage = {},
            onCycleTheme = {},
        )
    }
}

@Preview(
    name = "Daylight High-Glare (Hindi)",
    locale = "hi",
    showBackground = true,
    widthDp = 412,
    heightDp = 915,
)
@Composable
private fun ShowcaseHindiPreview() {
    JambitesTheme(themeMode = ThemeMode.DAYLIGHT_HIGH_GLARE) {
        DesignSystemShowcase(
            versionName = "0.2.0",
            language = AppLanguage.HINDI,
            themeMode = ThemeMode.DAYLIGHT_HIGH_GLARE,
            onToggleLanguage = {},
            onCycleTheme = {},
        )
    }
}
