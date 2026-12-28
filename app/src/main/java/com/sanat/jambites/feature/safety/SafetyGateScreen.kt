package com.sanat.jambites.feature.safety

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirlineSeatReclineNormal
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sanat.jambites.R
import com.sanat.jambites.core.designsystem.component.TrafficPinArt
import com.sanat.jambites.core.designsystem.theme.JambitesShapeTokens
import com.sanat.jambites.core.designsystem.theme.JambitesSpacing
import com.sanat.jambites.core.designsystem.theme.JambitesTheme
import com.sanat.jambites.core.i18n.AppLanguage
import org.koin.androidx.compose.koinViewModel

@Composable
fun SafetyGateRoute(
    language: AppLanguage,
    onContinueToCorridor: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SafetyGateViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                SafetyGateEvent.ProceedToCorridor -> onContinueToCorridor()
            }
        }
    }

    SafetyGateScreen(
        language = language,
        rememberOnDevice = uiState.rememberOnDevice,
        isSubmitting = uiState.isSubmitting,
        onToggleLanguage = viewModel::toggleLanguage,
        onRememberChanged = viewModel::setRememberOnDevice,
        onConfirmPassenger = viewModel::confirmSafeEntry,
        onConfirmParked = viewModel::confirmSafeEntry,
        modifier = modifier,
    )
}

@Composable
fun SafetyGateScreen(
    language: AppLanguage,
    rememberOnDevice: Boolean,
    isSubmitting: Boolean,
    onToggleLanguage: () -> Unit,
    onRememberChanged: (Boolean) -> Unit,
    onConfirmPassenger: () -> Unit,
    onConfirmParked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    val langCd = stringResource(R.string.action_switch_language)
    val scrollState = rememberScrollState()

    Surface(
        modifier = modifier.fillMaxSize(),
        color = colors.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(scrollState)
                .padding(horizontal = JambitesSpacing.lg, vertical = JambitesSpacing.md),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(JambitesSpacing.lg)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                    ) {
                        TrafficPinArt(size = 40.dp)
                        Column {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.onSurface,
                            )
                            Text(
                                text = stringResource(R.string.safety_gate_eyebrow),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primaryText,
                            )
                        }
                    }

                    Surface(
                        onClick = onToggleLanguage,
                        modifier = Modifier
                            .size(width = JambitesSpacing.minTouchTarget, height = JambitesSpacing.minTouchTarget)
                            .semantics { contentDescription = langCd },
                        shape = JambitesShapeTokens.pill,
                        color = colors.surface,
                        border = BorderStroke(colors.borderStrokeWidth, colors.border),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (language == AppLanguage.ENGLISH) {
                                    stringResource(R.string.lang_toggle_to_hi)
                                } else {
                                    stringResource(R.string.lang_toggle_to_en)
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.onSurface,
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = JambitesShapeTokens.card,
                    color = colors.surface,
                    border = BorderStroke(colors.borderStrokeWidth, colors.border),
                ) {
                    Column(
                        modifier = Modifier.padding(JambitesSpacing.lg),
                        verticalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
                    ) {
                        Surface(
                            shape = JambitesShapeTokens.pill,
                            color = colors.primaryContainer,
                            border = BorderStroke(1.dp, colors.primary),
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
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = null,
                                    tint = colors.onPrimaryContainer,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = stringResource(R.string.safety_gate_badge),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onPrimaryContainer,
                                )
                            }
                        }

                        Text(
                            text = stringResource(R.string.safety_gate_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.onSurface,
                        )

                        Text(
                            text = stringResource(R.string.safety_gate_subtitle),
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = JambitesShapeTokens.cardCompact,
                    color = colors.expressTealContainer,
                    border = BorderStroke(1.dp, colors.expressTeal.copy(alpha = 0.5f)),
                ) {
                    Column(
                        modifier = Modifier.padding(JambitesSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                    ) {
                        Text(
                            text = stringResource(R.string.safety_gate_tip_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.onExpressTealContainer,
                        )
                        Text(
                            text = stringResource(R.string.safety_gate_tip_body),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onExpressTealContainer,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = JambitesSpacing.xl),
                verticalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
            ) {
                Button(
                    onClick = onConfirmPassenger,
                    enabled = !isSubmitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                    shape = JambitesShapeTokens.pill,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AirlineSeatReclineNormal,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(end = JambitesSpacing.sm)
                            .size(20.dp),
                    )
                    Text(
                        text = stringResource(R.string.safety_action_passenger),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    )
                }

                OutlinedButton(
                    onClick = onConfirmParked,
                    enabled = !isSubmitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                    shape = JambitesShapeTokens.pill,
                    border = BorderStroke(colors.borderStrokeWidth, colors.border),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.surface,
                        contentColor = colors.onSurface,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalParking,
                        contentDescription = null,
                        tint = colors.expressTeal,
                        modifier = Modifier
                            .padding(end = JambitesSpacing.sm)
                            .size(20.dp),
                    )
                    Text(
                        text = stringResource(R.string.safety_action_parked),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    )
                }

                Surface(
                    onClick = { onRememberChanged(!rememberOnDevice) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = JambitesSpacing.minTouchTarget),
                    shape = JambitesShapeTokens.cardCompact,
                    color = colors.surfaceSubtle,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = JambitesSpacing.md, vertical = JambitesSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = JambitesSpacing.sm),
                        ) {
                            Text(
                                text = stringResource(R.string.safety_remember_toggle),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.onSurface,
                            )
                            Text(
                                text = stringResource(R.string.safety_remember_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = rememberOnDevice,
                            onCheckedChange = onRememberChanged,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.onPrimary,
                                checkedTrackColor = colors.primary,
                            ),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(JambitesSpacing.xs))
            }
        }
    }
}
