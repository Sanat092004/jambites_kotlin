package com.sanat.jambites.feature.tracking

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sanat.jambites.R
import com.sanat.jambites.core.designsystem.component.DispatchBadge
import com.sanat.jambites.core.designsystem.component.DispatchBadgeType
import com.sanat.jambites.core.designsystem.component.JambitesCardSkeleton
import com.sanat.jambites.core.designsystem.component.showSingleSnackbar
import com.sanat.jambites.core.designsystem.theme.JambitesShapeTokens
import com.sanat.jambites.core.designsystem.theme.JambitesSpacing
import com.sanat.jambites.core.designsystem.theme.JambitesTheme
import com.sanat.jambites.core.designsystem.theme.tabular
import com.sanat.jambites.core.i18n.AppLanguage
import com.sanat.jambites.core.util.JambitesFormat
import com.sanat.jambites.core.util.observeIsOnline
import com.sanat.jambites.domain.model.DispatchType
import com.sanat.jambites.domain.model.JamHandoffSuggestion
import com.sanat.jambites.domain.model.Order
import com.sanat.jambites.domain.model.OrderEvent
import com.sanat.jambites.domain.model.OrderStage
import com.sanat.jambites.domain.model.RiderInfo
import com.sanat.jambites.domain.model.VehicleSpotterProfile
import com.sanat.jambites.feature.corridor.MapViewMode
import com.sanat.jambites.feature.corridor.RadarFallbackReason
import com.sanat.jambites.feature.profile.orderStageLabel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.koin.androidx.compose.koinViewModel
import java.util.Locale

private val OrderedStepperStages = listOf(
    OrderStage.PLACED,
    OrderStage.CONFIRMED,
    OrderStage.PREPARING,
    OrderStage.RIDER_ASSIGNED,
    OrderStage.DISPATCHED,
    OrderStage.NEARBY,
    OrderStage.VERIFY_PIN,
    OrderStage.HANDED_OVER,
)

@Composable
fun OrderTrackingRoute(
    orderId: String,
    language: AppLanguage,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onBackToCorridor: () -> Unit,
    onViewHistory: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OrderTrackingViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val isOnline by context.observeIsOnline().collectAsState(initial = true)
    var snackbarJob by remember { mutableStateOf<Job?>(null) }

    LaunchedEffect(orderId) {
        viewModel.bindOrder(orderId)
    }

    LaunchedEffect(isOnline) {
        viewModel.setOnlineStatus(isOnline)
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            snackbarJob?.cancel()
            snackbarJob = launch {
                val msgRes = when (event) {
                    OrderTrackingEvent.HandoverCompleted -> R.string.tracking_snackbar_completed
                    OrderTrackingEvent.HandoffUpdated -> R.string.tracking_snackbar_handoff_updated
                    OrderTrackingEvent.RatingSaved -> R.string.tracking_snackbar_rating_saved
                    OrderTrackingEvent.OrderCancelled -> R.string.tracking_snackbar_cancelled
                }
                snackbarHostState.showSingleSnackbar(context.getString(msgRes))
            }
        }
    }

    OrderTrackingScreen(
        state = uiState,
        language = language,
        onBack = onBack,
        onSelectMapMode = viewModel::setMapMode,
        onFallback = viewModel::onMapTileFallback,
        onAcceptHandoff = viewModel::acceptHandoff,
        onDismissHandoff = viewModel::dismissHandoff,
        onPinInputChange = viewModel::updatePinInput,
        onToggleShowPin = viewModel::toggleShowPinHint,
        onSubmitPin = viewModel::submitPin,
        onSelectRating = viewModel::selectRating,
        onSelectTip = viewModel::selectTip,
        onSubmitRating = viewModel::submitRatingAndTip,
        onToggleDemoStrip = viewModel::toggleDemoStrip,
        onTogglePause = viewModel::togglePause,
        onAdvanceStage = viewModel::advanceStage,
        onSimulateJamJump = viewModel::simulateJamJump,
        onJumpToPin = viewModel::jumpToVerifyPin,
        onToggleForceRadar = viewModel::toggleForceRadar,
        onCancelOrder = viewModel::cancelOrder,
        onBackToCorridor = onBackToCorridor,
        onViewHistory = onViewHistory,
        modifier = modifier,
    )
}

@Composable
fun OrderTrackingScreen(
    state: OrderTrackingUiState,
    language: AppLanguage,
    onBack: () -> Unit,
    onSelectMapMode: (MapViewMode) -> Unit,
    onFallback: (RadarFallbackReason) -> Unit,
    onAcceptHandoff: () -> Unit,
    onDismissHandoff: () -> Unit,
    onPinInputChange: (String) -> Unit,
    onToggleShowPin: () -> Unit,
    onSubmitPin: () -> Unit,
    onSelectRating: (Int) -> Unit,
    onSelectTip: (Int) -> Unit,
    onSubmitRating: () -> Unit,
    onToggleDemoStrip: () -> Unit,
    onTogglePause: () -> Unit,
    onAdvanceStage: () -> Unit,
    onSimulateJamJump: () -> Unit,
    onJumpToPin: () -> Unit,
    onToggleForceRadar: () -> Unit,
    onCancelOrder: () -> Unit,
    onBackToCorridor: () -> Unit,
    onViewHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    var showCallDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .imePadding()
            .navigationBarsPadding(),
    ) {
        // Header bar
        Surface(color = colors.surface, tonalElevation = 0.dp) {
            Column(modifier = Modifier.statusBarsPadding()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = JambitesSpacing.sm, vertical = JambitesSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(JambitesSpacing.minTouchTarget),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = colors.onSurface,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.tracking_title),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.onSurface,
                        )
                        state.order?.let { o ->
                            Text(
                                text = "${o.id} · ${if (language == AppLanguage.HINDI) o.corridorNameHi else o.corridorNameEn}",
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Surface(
                        shape = JambitesShapeTokens.pill,
                        color = when {
                            state.isHandedOver -> colors.clearEmeraldContainer
                            state.isCancelled -> colors.jamCrimsonContainer
                            else -> colors.primaryContainer
                        },
                    ) {
                        Text(
                            text = orderStageLabel(state.effectiveStage),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = when {
                                state.isHandedOver -> colors.onClearEmeraldContainer
                                state.isCancelled -> colors.onJamCrimsonContainer
                                else -> colors.onPrimaryContainer
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
                HorizontalDivider(
                    thickness = colors.borderStrokeWidth,
                    color = colors.border.copy(alpha = if (colors.isDark) 0.7f else 0.14f),
                )
            }
        }

        if (state.isLoading || state.order == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(JambitesSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
            ) {
                JambitesCardSkeleton()
                JambitesCardSkeleton()
            }
        } else {
            val order = state.order
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = JambitesSpacing.lg,
                    end = JambitesSpacing.lg,
                    top = JambitesSpacing.md,
                    bottom = JambitesSpacing.xl,
                ),
                verticalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
            ) {
                // Live Map / Radar card
                state.corridor?.let { corridor ->
                    item(key = "tracking_map") {
                        TrackingMapRadarCard(
                            corridor = corridor,
                            stage = state.effectiveStage,
                            etaSeconds = state.etaSeconds,
                            rider = state.rider,
                            userWaypointIndex = state.userWaypointIndex,
                            activeLayBy = state.activeLayBy,
                            severityOverride = state.severityOverride,
                            shouldRenderRadar = state.shouldRenderRadar,
                            fallbackReason = state.activeFallbackReason ?: RadarFallbackReason.MANUAL_TOGGLE,
                            language = language,
                            onSelectMapMode = onSelectMapMode,
                            onFallback = onFallback,
                        )
                    }
                }

                // Dynamic Jam-Clear Handoff Banner (>300 m)
                state.handoffSuggestion?.let { suggestion ->
                    item(key = "handoff_banner") {
                        JamHandoffBannerCard(
                            suggestion = suggestion,
                            language = language,
                            onAccept = onAcceptHandoff,
                            onDismiss = onDismissHandoff,
                        )
                    }
                }

                // Handover Complete Summary + Simulated Rate & Tip Card
                if (state.isHandedOver) {
                    item(key = "completed_rate_tip") {
                        CompletedRateAndTipCard(
                            order = order,
                            selectedRating = state.selectedRating,
                            selectedTipInr = state.selectedTipInr,
                            ratingSubmitted = state.ratingSubmitted,
                            onSelectRating = onSelectRating,
                            onSelectTip = onSelectTip,
                            onSubmitRating = onSubmitRating,
                            onBackToCorridor = onBackToCorridor,
                            onViewHistory = onViewHistory,
                        )
                    }
                }

                // 4-Digit PIN Handover Card (NEARBY / VERIFY_PIN)
                if (state.showPinCard) {
                    item(key = "pin_handover") {
                        PinHandoverCard(
                            orderPin4 = order.deliveryPin4,
                            pinInput = state.pinInput,
                            pinError = state.pinError,
                            showPinHint = state.showPinHint,
                            onPinInputChange = onPinInputChange,
                            onToggleShowPin = onToggleShowPin,
                            onSubmitPin = onSubmitPin,
                        )
                    }
                }

                // Active Safe Lay-By pill
                state.activeLayBy?.let { layBy ->
                    item(key = "active_layby") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = JambitesShapeTokens.cardCompact,
                            color = colors.clearEmeraldContainer.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, colors.clearEmerald),
                        ) {
                            Row(
                                modifier = Modifier.padding(JambitesSpacing.md),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalParking,
                                    contentDescription = null,
                                    tint = colors.onClearEmeraldContainer,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.tracking_active_layby_label),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onClearEmeraldContainer,
                                    )
                                    Text(
                                        text = if (language == AppLanguage.HINDI) layBy.landmarkNameHi else layBy.landmarkNameEn,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = colors.onClearEmeraldContainer,
                                    )
                                }
                            }
                        }
                    }
                }

                // Rider & Vehicle Verification Card + Spotter Badge
                item(key = "rider_spotter") {
                    RiderAndSpotterCard(
                        order = order,
                        rider = state.rider,
                        isCancelled = state.isCancelled,
                        language = language,
                        onCallRider = { showCallDialog = true },
                    )
                }

                // 8-Stage Stepper Timeline
                item(key = "stepper_timeline") {
                    OrderStageStepperCard(
                        currentStage = state.effectiveStage,
                        events = order.events,
                        language = language,
                    )
                }

                // Compact collapsible inline Demo Quick Actions strip
                item(key = "demo_quick_actions") {
                    DemoQuickActionsCard(
                        expanded = state.isDemoStripExpanded,
                        isPaused = state.isPaused,
                        isTerminal = state.effectiveStage.isTerminal,
                        isAtPin = state.effectiveStage == OrderStage.VERIFY_PIN,
                        forceRadar = state.offlineRadarForced,
                        onToggleExpand = onToggleDemoStrip,
                        onTogglePause = onTogglePause,
                        onAdvanceStage = onAdvanceStage,
                        onSimulateJamJump = onSimulateJamJump,
                        onJumpToPin = onJumpToPin,
                        onToggleForceRadar = onToggleForceRadar,
                        onCancelOrder = onCancelOrder,
                    )
                }
            }
        }
    }

    if (showCallDialog) {
        val rider = state.rider
        AlertDialog(
            onDismissRequest = { showCallDialog = false },
            containerColor = colors.surface,
            title = {
                Text(
                    text = stringResource(R.string.tracking_call_rider_title),
                    color = colors.onSurface,
                )
            },
            text = {
                Text(
                    text = stringResource(
                        R.string.tracking_call_rider_body,
                        rider?.name ?: "Arjun Verma",
                        rider?.phonePlaceholder ?: "+91 98XXX X1924",
                    ),
                    color = colors.onSurfaceVariant,
                )
            },
            confirmButton = {
                TextButton(onClick = { showCallDialog = false }) {
                    Text(stringResource(R.string.action_close), color = colors.primaryText)
                }
            },
        )
    }
}

@Composable
private fun JamHandoffBannerCard(
    suggestion: JamHandoffSuggestion,
    language: AppLanguage,
    onAccept: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = JambitesTheme.colors
    val landmarkName = if (language == AppLanguage.HINDI) {
        suggestion.suggestedLayBy.landmarkNameHi
    } else {
        suggestion.suggestedLayBy.landmarkNameEn
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = JambitesShapeTokens.card,
        color = colors.primaryContainer,
        border = BorderStroke(1.8.dp, colors.primary),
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
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = colors.primaryText,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.tracking_handoff_title, suggestion.movedDistanceMeters),
                        style = MaterialTheme.typography.titleSmall.tabular().copy(fontWeight = FontWeight.Bold),
                        color = colors.onPrimaryContainer,
                    )
                    Text(
                        text = landmarkName,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.onPrimaryContainer,
                    )
                }
            }
            Text(
                text = if (language == AppLanguage.HINDI) suggestion.reasonHi else suggestion.reasonEn,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onPrimaryContainer,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
            ) {
                Button(
                    onClick = onAccept,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = JambitesSpacing.minTouchTarget),
                    shape = JambitesShapeTokens.pill,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary,
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.tracking_handoff_accept),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                    )
                }
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.heightIn(min = JambitesSpacing.minTouchTarget),
                    shape = JambitesShapeTokens.pill,
                    border = BorderStroke(1.dp, colors.onPrimaryContainer.copy(alpha = 0.5f)),
                ) {
                    Text(
                        text = stringResource(R.string.tracking_handoff_keep),
                        color = colors.onPrimaryContainer,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun PinHandoverCard(
    orderPin4: String,
    pinInput: String,
    pinError: Boolean,
    showPinHint: Boolean,
    onPinInputChange: (String) -> Unit,
    onToggleShowPin: () -> Unit,
    onSubmitPin: () -> Unit,
) {
    val colors = JambitesTheme.colors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = JambitesShapeTokens.card,
        color = colors.surface,
        border = BorderStroke(2.dp, colors.expressTeal),
    ) {
        Column(
            modifier = Modifier.padding(JambitesSpacing.md),
            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                ) {
                    Icon(Icons.Rounded.Pin, contentDescription = null, tint = colors.expressTeal)
                    Text(
                        text = stringResource(R.string.tracking_pin_card_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.onSurface,
                    )
                }
                TextButton(
                    onClick = onToggleShowPin,
                    modifier = Modifier.heightIn(min = 40.dp),
                ) {
                    Icon(
                        imageVector = if (showPinHint) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = null,
                        tint = colors.expressTeal,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(
                            if (showPinHint) R.string.tracking_hide_pin else R.string.tracking_show_pin,
                        ),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.expressTeal,
                    )
                }
            }

            if (showPinHint) {
                Surface(
                    shape = JambitesShapeTokens.cardCompact,
                    color = colors.expressTealContainer,
                ) {
                    Text(
                        text = stringResource(
                            R.string.tracking_pin_hint_value,
                            orderPin4.toCharArray().joinToString(" "),
                        ),
                        style = MaterialTheme.typography.titleMedium.tabular().copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.sp,
                        ),
                        color = colors.onExpressTealContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = JambitesSpacing.md, vertical = JambitesSpacing.sm),
                    )
                }
            }

            OutlinedTextField(
                value = pinInput,
                onValueChange = onPinInputChange,
                label = { Text(stringResource(R.string.tracking_pin_input_label)) },
                isError = pinError,
                supportingText = if (pinError) {
                    { Text(stringResource(R.string.tracking_pin_error_wrong)) }
                } else {
                    null
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = JambitesShapeTokens.cardCompact,
            )

            Button(
                onClick = onSubmitPin,
                enabled = pinInput.length == 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = JambitesSpacing.minTouchTarget),
                shape = JambitesShapeTokens.pill,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.expressTeal,
                    contentColor = Color.White,
                ),
            ) {
                Text(
                    text = stringResource(R.string.tracking_verify_pin_cta),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RiderAndSpotterCard(
    order: Order,
    rider: RiderInfo?,
    isCancelled: Boolean,
    language: AppLanguage,
    onCallRider: () -> Unit,
) {
    val colors = JambitesTheme.colors
    val hasFood = order.items.any { it.dispatchType == DispatchType.FOOD_BEV }
    val hasPharmacy = order.items.any { it.dispatchType == DispatchType.PHARMACY }
    val spotter: VehicleSpotterProfile = order.spotterProfile

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = JambitesShapeTokens.card,
        color = colors.surface,
        border = BorderStroke(colors.borderStrokeWidth, colors.border),
    ) {
        Column(
            modifier = Modifier.padding(JambitesSpacing.md),
            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = colors.expressTealContainer,
                        border = BorderStroke(1.dp, colors.expressTeal),
                    ) {
                        Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.TwoWheeler,
                                contentDescription = null,
                                tint = colors.onExpressTealContainer,
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = rider?.name ?: stringResource(R.string.tracking_rider_assigning),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.onSurface,
                        )
                        if (rider != null) {
                            Text(
                                text = "${rider.vehicleModel} · ${rider.plateNumber}",
                                style = MaterialTheme.typography.bodySmall.tabular(),
                                color = colors.onSurfaceVariant,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = colors.primary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = String.format(Locale.US, "%.1f", rider.rating),
                                    style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.Bold),
                                    color = colors.onSurface,
                                )
                            }
                        }
                    }
                }
                if (rider != null && !isCancelled) {
                    OutlinedButton(
                        onClick = onCallRider,
                        modifier = Modifier.heightIn(min = 42.dp),
                        shape = JambitesShapeTokens.pill,
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.tracking_call_cta))
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
            ) {
                if (hasFood) DispatchBadge(type = DispatchBadgeType.FOOD_AND_BEV)
                if (hasPharmacy) DispatchBadge(type = DispatchBadgeType.PHARMACY)
                val totalQty = order.items.sumOf { it.quantity }
                Text(
                    text = "${pluralStringResource(R.plurals.item_count_label, totalQty, totalQty)} · ${JambitesFormat.inrDecimal(order.billTotalInr)}",
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterVertically),
                )
            }

            HorizontalDivider(color = colors.border.copy(alpha = 0.2f))

            // Spotter badge summary rider looks for
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(spotter.colorHex))
                        .border(1.5.dp, colors.border, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DirectionsCar,
                        contentDescription = null,
                        tint = if (isLightColorHex(spotter.colorHex)) Color(0xFF111312) else Color.White,
                        modifier = Modifier.size(17.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.tracking_spotter_look_for),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                    Text(
                        text = "${spotter.makeModel} · ${spotter.colorName} · ${spotter.plateLastFour}",
                        style = MaterialTheme.typography.labelLarge.tabular(),
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (spotter.specialNote.isNotBlank()) {
                        Text(
                            text = spotter.specialNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderStageStepperCard(
    currentStage: OrderStage,
    events: List<OrderEvent>,
    language: AppLanguage,
) {
    val colors = JambitesTheme.colors
    val eventsByStage = events.associateBy { it.stage }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = JambitesShapeTokens.card,
        color = colors.surface,
        border = BorderStroke(colors.borderStrokeWidth, colors.border),
    ) {
        Column(
            modifier = Modifier.padding(JambitesSpacing.md),
            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
        ) {
            Text(
                text = stringResource(R.string.tracking_stepper_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.onSurface,
            )

            OrderedStepperStages.forEachIndexed { idx, stage ->
                val isOrderCancelled = currentStage == OrderStage.CANCELLED
                val event = eventsByStage[stage]
                val isCompleted = !isOrderCancelled && stage.ordinal < currentStage.ordinal
                val isReachedBeforeCancel = isOrderCancelled && event != null
                val isCurrent = !isOrderCancelled && currentStage == stage
                val dotColor = when {
                    isCompleted || (isCurrent && stage == OrderStage.HANDED_OVER) -> colors.clearEmerald
                    isReachedBeforeCancel -> colors.onSurfaceVariant.copy(alpha = 0.55f)
                    isCurrent -> colors.primary
                    else -> colors.border.copy(alpha = 0.35f)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(dotColor),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isCompleted || (isCurrent && stage == OrderStage.HANDED_OVER)) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                        if (idx < OrderedStepperStages.lastIndex || isOrderCancelled) {
                            Box(
                                modifier = Modifier
                                    .width(2.dp)
                                    .height(26.dp)
                                    .background(
                                        when {
                                            isCompleted -> colors.clearEmerald
                                            isReachedBeforeCancel -> colors.onSurfaceVariant.copy(alpha = 0.35f)
                                            else -> colors.border.copy(alpha = 0.2f)
                                        },
                                    ),
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(bottom = JambitesSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = orderStageLabel(stage),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (isCurrent || isCompleted) colors.onSurface else colors.onSurfaceVariant,
                            )
                            event?.let {
                                Text(
                                    text = formatTimeOnly(it.timestampEpochMs),
                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                    color = colors.onSurfaceVariant,
                                )
                            }
                        }
                        event?.let {
                            Text(
                                text = if (language == AppLanguage.HINDI) it.noteHi else it.noteEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            if (currentStage == OrderStage.CANCELLED) {
                val cancelledEvent = eventsByStage[OrderStage.CANCELLED]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(colors.jamCrimson),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.tracking_order_cancelled_row),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = colors.jamCrimson,
                            )
                            cancelledEvent?.let {
                                Text(
                                    text = formatTimeOnly(it.timestampEpochMs),
                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                    color = colors.onSurfaceVariant,
                                )
                            }
                        }
                        cancelledEvent?.let {
                            Text(
                                text = if (language == AppLanguage.HINDI) it.noteHi else it.noteEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CompletedRateAndTipCard(
    order: Order,
    selectedRating: Int,
    selectedTipInr: Int,
    ratingSubmitted: Boolean,
    onSelectRating: (Int) -> Unit,
    onSelectTip: (Int) -> Unit,
    onSubmitRating: () -> Unit,
    onBackToCorridor: () -> Unit,
    onViewHistory: () -> Unit,
) {
    val colors = JambitesTheme.colors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = JambitesShapeTokens.card,
        color = colors.clearEmeraldContainer,
        border = BorderStroke(1.8.dp, colors.clearEmerald),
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
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = colors.clearEmerald,
                    modifier = Modifier.size(28.dp),
                )
                Column {
                    Text(
                        text = stringResource(R.string.tracking_complete_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.onClearEmeraldContainer,
                    )
                    Text(
                        text = stringResource(
                            R.string.tracking_complete_summary_format,
                            order.id,
                            JambitesFormat.inrDecimal(order.billTotalInr),
                        ),
                        style = MaterialTheme.typography.bodySmall.tabular(),
                        color = colors.onClearEmeraldContainer,
                    )
                }
            }

            HorizontalDivider(color = colors.clearEmerald.copy(alpha = 0.25f))

            Text(
                text = stringResource(R.string.tracking_rate_tip_title),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.onClearEmeraldContainer,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                (1..5).forEach { stars ->
                    IconButton(
                        onClick = { onSelectRating(stars) },
                        enabled = !ratingSubmitted,
                        modifier = Modifier.size(JambitesSpacing.minTouchTarget),
                    ) {
                        Icon(
                            imageVector = if (stars <= selectedRating) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = "$stars stars",
                            tint = if (stars <= selectedRating) colors.primary else colors.onClearEmeraldContainer.copy(alpha = 0.5f),
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
            ) {
                listOf(0, 10, 20, 30).forEach { tip ->
                    val selected = selectedTipInr == tip
                    Surface(
                        onClick = { if (!ratingSubmitted) onSelectTip(tip) },
                        shape = JambitesShapeTokens.pill,
                        color = if (selected) colors.primary else colors.surface,
                        border = BorderStroke(1.dp, if (selected) colors.primary else colors.clearEmerald),
                    ) {
                        Text(
                            text = if (tip == 0) {
                                stringResource(R.string.tracking_tip_none)
                            } else {
                                "₹$tip"
                            },
                            style = MaterialTheme.typography.labelLarge.tabular().copy(fontWeight = FontWeight.Bold),
                            color = if (selected) colors.onPrimary else colors.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }
            }

            if (!ratingSubmitted) {
                Button(
                    onClick = onSubmitRating,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = JambitesSpacing.minTouchTarget),
                    shape = JambitesShapeTokens.pill,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.clearEmerald,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.tracking_submit_rating_cta),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    )
                }
            } else {
                Text(
                    text = stringResource(R.string.tracking_thanks_rating_note),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.onClearEmeraldContainer,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
            ) {
                Button(
                    onClick = onBackToCorridor,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = JambitesSpacing.minTouchTarget),
                    shape = JambitesShapeTokens.pill,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary,
                    ),
                ) {
                    Text(stringResource(R.string.action_back_to_corridor), maxLines = 1)
                }
                OutlinedButton(
                    onClick = onViewHistory,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = JambitesSpacing.minTouchTarget),
                    shape = JambitesShapeTokens.pill,
                ) {
                    Text(
                        text = stringResource(R.string.tracking_view_history_cta),
                        color = colors.onClearEmeraldContainer,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DemoQuickActionsCard(
    expanded: Boolean,
    isPaused: Boolean,
    isTerminal: Boolean,
    isAtPin: Boolean,
    forceRadar: Boolean,
    onToggleExpand: () -> Unit,
    onTogglePause: () -> Unit,
    onAdvanceStage: () -> Unit,
    onSimulateJamJump: () -> Unit,
    onJumpToPin: () -> Unit,
    onToggleForceRadar: () -> Unit,
    onCancelOrder: () -> Unit,
) {
    val colors = JambitesTheme.colors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = JambitesShapeTokens.card,
        color = colors.surfaceSubtle,
        border = BorderStroke(1.dp, colors.border.copy(alpha = 0.4f)),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .heightIn(min = JambitesSpacing.minTouchTarget)
                    .padding(horizontal = JambitesSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = null, tint = colors.primaryText, modifier = Modifier.size(18.dp))
                    Text(
                        text = stringResource(R.string.tracking_demo_strip_title),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.onSurface,
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = JambitesSpacing.md)
                        .padding(bottom = JambitesSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                        verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                    ) {
                        OutlinedButton(
                            onClick = onAdvanceStage,
                            enabled = !isTerminal && !isAtPin,
                            modifier = Modifier.heightIn(min = 42.dp),
                            shape = JambitesShapeTokens.pill,
                        ) {
                            Icon(Icons.Rounded.FastForward, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.tracking_demo_advance_stage), maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onSimulateJamJump,
                            enabled = !isTerminal,
                            modifier = Modifier.heightIn(min = 42.dp),
                            shape = JambitesShapeTokens.pill,
                        ) {
                            Text(stringResource(R.string.tracking_demo_jump_jam), maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onJumpToPin,
                            enabled = !isTerminal && !isAtPin,
                            modifier = Modifier.heightIn(min = 42.dp),
                            shape = JambitesShapeTokens.pill,
                        ) {
                            Icon(Icons.Rounded.Pin, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.tracking_demo_jump_pin), maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onToggleForceRadar,
                            modifier = Modifier.heightIn(min = 42.dp),
                            shape = JambitesShapeTokens.pill,
                        ) {
                            Icon(Icons.Rounded.Radar, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(
                                    if (forceRadar) R.string.tracking_demo_radar_on else R.string.tracking_demo_force_radar,
                                ),
                                maxLines = 1,
                            )
                        }
                        OutlinedButton(
                            onClick = onTogglePause,
                            enabled = !isTerminal && !isAtPin,
                            modifier = Modifier.heightIn(min = 42.dp),
                            shape = JambitesShapeTokens.pill,
                        ) {
                            Icon(
                                imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(
                                    if (isPaused) R.string.tracking_demo_resume else R.string.tracking_demo_pause,
                                ),
                                maxLines = 1,
                            )
                        }
                    }

                    if (!isTerminal) {
                        TextButton(
                            onClick = onCancelOrder,
                            modifier = Modifier.heightIn(min = 40.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.tracking_cancel_order_cta),
                                color = colors.jamCrimson,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun isLightColorHex(hex: Long): Boolean {
    val r = ((hex shr 16) and 0xFF).toInt()
    val g = ((hex shr 8) and 0xFF).toInt()
    val b = (hex and 0xFF).toInt()
    return (0.299 * r + 0.587 * g + 0.114 * b) > 175
}

private fun formatTimeOnly(epochMs: Long): String = runCatching {
    val dt = Instant.fromEpochMilliseconds(epochMs).toLocalDateTime(TimeZone.currentSystemDefault())
    val h = dt.hour.toString().padStart(2, '0')
    val m = dt.minute.toString().padStart(2, '0')
    "$h:$m"
}.getOrDefault("")
