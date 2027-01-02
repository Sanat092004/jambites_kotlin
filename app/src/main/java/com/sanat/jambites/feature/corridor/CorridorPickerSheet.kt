package com.sanat.jambites.feature.corridor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sanat.jambites.R
import com.sanat.jambites.core.designsystem.component.EtaDeltaPill
import com.sanat.jambites.core.designsystem.theme.JambitesShapeTokens
import com.sanat.jambites.core.designsystem.theme.JambitesSpacing
import com.sanat.jambites.core.designsystem.theme.JambitesTheme
import com.sanat.jambites.core.designsystem.theme.tabular
import com.sanat.jambites.core.i18n.AppLanguage
import com.sanat.jambites.domain.model.Corridor
import com.sanat.jambites.domain.model.JamSeverity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CorridorPickerSheet(
    corridors: List<Corridor>,
    activeCorridorId: String?,
    language: AppLanguage,
    onSelectCorridor: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = JambitesTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = JambitesShapeTokens.sheet,
        containerColor = colors.surface,
        contentColor = colors.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = JambitesSpacing.lg)
                .padding(bottom = JambitesSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
        ) {
            Text(
                text = stringResource(R.string.corridor_picker_title),
                style = MaterialTheme.typography.titleLarge,
                color = colors.onSurface,
            )
            Text(
                text = stringResource(R.string.corridor_picker_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )

            corridors.forEach { corridor ->
                val isSelected = corridor.id == activeCorridorId
                val name = if (language == AppLanguage.HINDI) corridor.nameHi else corridor.nameEn
                val summary = if (language == AppLanguage.HINDI) {
                    corridor.routeSummaryHi
                } else {
                    corridor.routeSummaryEn
                }
                Surface(
                    onClick = { onSelectCorridor(corridor.id) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = JambitesShapeTokens.card,
                    color = if (isSelected) colors.primaryContainer.copy(alpha = 0.45f) else colors.background,
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else colors.borderStrokeWidth,
                        color = if (isSelected) colors.primary else colors.border,
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(JambitesSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Route,
                                    contentDescription = null,
                                    tint = colors.primaryText,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.onSurface,
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                            ) {
                                SeverityPill(severity = corridor.primarySeverity)
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = stringResource(R.string.corridor_selected_cd),
                                        tint = colors.primaryText,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                        Text(
                            text = summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = JambitesSpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                        ) {
                            Text(
                                text = stringResource(R.string.corridor_distance_km_format, corridor.distanceKm),
                                style = MaterialTheme.typography.labelMedium.tabular(),
                                color = colors.onSurfaceVariant,
                            )
                            EtaDeltaPill(
                                twoWheelerEtaMinutes = corridor.defaultTwoWheelerEtaMinutes,
                                carEtaMinutes = corridor.defaultCarEtaMinutes,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Compact Phase 3 hook sheet for the DEMO pill. Full DemoControlsSheet arrives in Phase 7.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DemoHookSheet(
    offlineRadarForced: Boolean,
    onToggleOfflineRadar: () -> Unit,
    onSimulateNextError: () -> Unit,
    onSeedSamplePastOrders: () -> Unit = {},
    onDismiss: () -> Unit,
) {
    val colors = JambitesTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = JambitesShapeTokens.sheet,
        containerColor = colors.surface,
        contentColor = colors.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = JambitesSpacing.lg)
                .padding(bottom = JambitesSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
        ) {
            Text(
                text = stringResource(R.string.demo_hook_title),
                style = MaterialTheme.typography.titleLarge,
                color = colors.onSurface,
            )
            Text(
                text = stringResource(R.string.demo_hook_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )

            Surface(
                onClick = onToggleOfflineRadar,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = JambitesSpacing.minTouchTarget),
                shape = JambitesShapeTokens.cardCompact,
                color = colors.surfaceSubtle,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = JambitesSpacing.md, vertical = JambitesSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Radar,
                            contentDescription = null,
                            tint = colors.expressTeal,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = stringResource(R.string.demo_hook_force_radar),
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onSurface,
                        )
                    }
                    Switch(
                        checked = offlineRadarForced,
                        onCheckedChange = { onToggleOfflineRadar() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = colors.onPrimary,
                            checkedTrackColor = colors.expressTeal,
                        ),
                    )
                }
            }

            OutlinedButton(
                onClick = onSimulateNextError,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = JambitesSpacing.minTouchTarget),
                shape = JambitesShapeTokens.pill,
                border = BorderStroke(colors.borderStrokeWidth, colors.jamCrimson),
            ) {
                Icon(
                    imageVector = Icons.Rounded.WifiOff,
                    contentDescription = null,
                    tint = colors.jamCrimson,
                    modifier = Modifier
                        .padding(end = JambitesSpacing.sm)
                        .size(18.dp),
                )
                Text(
                    text = stringResource(R.string.demo_hook_simulate_error),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.jamCrimson,
                )
            }

            OutlinedButton(
                onClick = onSeedSamplePastOrders,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = JambitesSpacing.minTouchTarget),
                shape = JambitesShapeTokens.pill,
                border = BorderStroke(colors.borderStrokeWidth, colors.expressTeal),
            ) {
                Text(
                    text = stringResource(R.string.demo_seed_past_orders_cta),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.expressTeal,
                )
            }
        }
    }
}

@Composable
fun SeverityPill(
    severity: JamSeverity,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    val spec = when (severity) {
        JamSeverity.CLEAR -> SeverityPillSpec(
            labelRes = R.string.severity_clear,
            bg = colors.clearEmeraldContainer,
            fg = colors.onClearEmeraldContainer,
            stroke = colors.clearEmerald,
        )
        JamSeverity.MODERATE -> SeverityPillSpec(
            labelRes = R.string.severity_moderate,
            bg = colors.primaryContainer,
            fg = colors.onPrimaryContainer,
            stroke = colors.primary,
        )
        JamSeverity.HEAVY -> SeverityPillSpec(
            labelRes = R.string.severity_heavy,
            bg = colors.jamCrimsonContainer,
            fg = colors.onJamCrimsonContainer,
            stroke = colors.jamCrimson,
        )
        JamSeverity.STANDSTILL -> SeverityPillSpec(
            labelRes = R.string.severity_standstill,
            bg = colors.jamCrimson,
            fg = colors.surface,
            stroke = colors.jamCrimson,
        )
    }

    Surface(
        modifier = modifier,
        shape = JambitesShapeTokens.pill,
        color = spec.bg,
        border = BorderStroke(1.dp, spec.stroke),
    ) {
        Text(
            text = stringResource(spec.labelRes),
            style = MaterialTheme.typography.labelSmall,
            color = spec.fg,
            modifier = Modifier.padding(horizontal = JambitesSpacing.sm, vertical = JambitesSpacing.xxs),
        )
    }
}

private data class SeverityPillSpec(
    val labelRes: Int,
    val bg: androidx.compose.ui.graphics.Color,
    val fg: androidx.compose.ui.graphics.Color,
    val stroke: androidx.compose.ui.graphics.Color,
)
