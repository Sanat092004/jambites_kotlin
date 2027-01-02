package com.sanat.jambites.feature.profile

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirportShuttle
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ElectricRickshaw
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalTaxi
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SettingsBrightness
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sanat.jambites.R
import com.sanat.jambites.core.designsystem.component.showSingleSnackbar
import com.sanat.jambites.core.designsystem.theme.JambitesShapeTokens
import com.sanat.jambites.core.designsystem.theme.JambitesSpacing
import com.sanat.jambites.core.designsystem.theme.JambitesTheme
import com.sanat.jambites.core.designsystem.theme.ThemeMode
import com.sanat.jambites.core.designsystem.theme.tabular
import com.sanat.jambites.core.i18n.AppLanguage
import com.sanat.jambites.core.util.JambitesFormat
import com.sanat.jambites.domain.model.JamSeverity
import com.sanat.jambites.domain.model.Order
import com.sanat.jambites.domain.model.OrderStage
import com.sanat.jambites.domain.model.VehicleSpotterProfile
import com.sanat.jambites.domain.model.VehicleType
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import org.koin.androidx.compose.koinViewModel

@Composable
fun ProfileSpotterRoute(
    language: AppLanguage,
    snackbarHostState: SnackbarHostState,
    bottomBarPadding: PaddingValues,
    onOpenOrderTracking: (String) -> Unit,
    onOpenCart: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var snackbarJob by remember { mutableStateOf<Job?>(null) }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            snackbarJob?.cancel()
            snackbarJob = launch {
                when (event) {
                    ProfileEvent.ProfileSaved -> snackbarHostState.showSingleSnackbar(
                        context.getString(R.string.profile_saved_snackbar),
                    )
                    ProfileEvent.PinRegenerated -> snackbarHostState.showSingleSnackbar(
                        context.getString(R.string.profile_pin_regenerated_snackbar),
                    )
                    ProfileEvent.SafetyReset -> snackbarHostState.showSingleSnackbar(
                        context.getString(R.string.profile_safety_reset_snackbar),
                    )
                    is ProfileEvent.ReorderedItems -> {
                        val msg = if (event.unavailableCount > 0) {
                            context.getString(
                                R.string.profile_reorder_partial_snackbar,
                                event.addedCount,
                                event.unavailableCount,
                            )
                        } else {
                            context.getString(R.string.profile_reorder_snackbar, event.addedCount)
                        }
                        val res = snackbarHostState.showSingleSnackbar(
                            message = msg,
                            actionLabel = context.getString(R.string.action_view_cart),
                        )
                        if (res == androidx.compose.material3.SnackbarResult.ActionPerformed) {
                            onOpenCart()
                        }
                    }
                    ProfileEvent.DemoDataReset -> snackbarHostState.showSingleSnackbar(
                        context.getString(R.string.profile_demo_reset_snackbar),
                    )
                    ProfileEvent.SampleOrdersSeeded -> snackbarHostState.showSingleSnackbar(
                        context.getString(R.string.demo_seed_past_orders_snackbar),
                    )
                    ProfileEvent.SimulatedErrorArmed -> snackbarHostState.showSingleSnackbar(
                        context.getString(R.string.demo_error_armed_snackbar),
                    )
                }
            }
        }
    }

    ProfileSpotterScreen(
        state = uiState,
        language = language,
        bottomBarPadding = bottomBarPadding,
        onSelectVehicleType = viewModel::selectVehicleType,
        onUpdateMakeModel = viewModel::updateMakeModel,
        onSelectColor = viewModel::selectColorSwatch,
        onUpdatePlate = viewModel::updatePlateLastFour,
        onUpdateNote = viewModel::updateSpecialNote,
        onSaveProfile = viewModel::saveSpotterProfile,
        onRegeneratePin = viewModel::regeneratePin,
        onSelectTheme = viewModel::setThemeMode,
        onSelectLanguage = viewModel::setLanguage,
        onResetSafety = viewModel::resetSafetyAcknowledgement,
        onOpenOrder = onOpenOrderTracking,
        onReorder = viewModel::reorderItems,
        onSetSeverityOverride = viewModel::setSeverityOverride,
        onToggleSurge = viewModel::toggleSimulatedSurge,
        onToggleOfflineRadar = viewModel::toggleOfflineRadarForced,
        onArmError = viewModel::armSimulatedError,
        onSeedSamplePastOrders = viewModel::seedSamplePastOrders,
        onResetDemoData = viewModel::resetDemoData,
        onDismissSnackbar = { snackbarHostState.currentSnackbarData?.dismiss() },
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileSpotterScreen(
    state: ProfileUiState,
    language: AppLanguage,
    bottomBarPadding: PaddingValues,
    onSelectVehicleType: (VehicleType) -> Unit,
    onUpdateMakeModel: (String) -> Unit,
    onSelectColor: (SpotterColorSwatch) -> Unit,
    onUpdatePlate: (String) -> Unit,
    onUpdateNote: (String) -> Unit,
    onSaveProfile: () -> Unit,
    onRegeneratePin: () -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onResetSafety: () -> Unit,
    onOpenOrder: (String) -> Unit,
    onReorder: (Order) -> Unit,
    onSetSeverityOverride: (JamSeverity?) -> Unit,
    onToggleSurge: () -> Unit,
    onToggleOfflineRadar: () -> Unit,
    onArmError: () -> Unit,
    onSeedSamplePastOrders: () -> Unit = {},
    onResetDemoData: () -> Unit,
    onDismissSnackbar: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors
    val listState = rememberLazyListState()
    var showCreditsSheet by remember { mutableStateOf(false) }
    var showDemoSheet by remember { mutableStateOf(false) }

    val notePresets = listOf(
        stringResource(R.string.spotter_preset_hazards),
        stringResource(R.string.spotter_preset_metro_pillar),
        stringResource(R.string.spotter_preset_flyover),
        stringResource(R.string.spotter_preset_divider),
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .imePadding(),
    ) {
        // Header
        Surface(
            color = colors.surface,
            tonalElevation = 0.dp,
        ) {
            Column(modifier = Modifier.statusBarsPadding()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = JambitesSpacing.lg, vertical = JambitesSpacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(R.string.profile_title),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = colors.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.profile_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    Surface(
                        onClick = {
                            onDismissSnackbar()
                            showDemoSheet = true
                        },
                        shape = JambitesShapeTokens.pill,
                        color = colors.primaryContainer,
                        border = BorderStroke(1.dp, colors.primary),
                    ) {
                        Row(
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .padding(horizontal = JambitesSpacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = null,
                                tint = colors.onPrimaryContainer,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = stringResource(R.string.demo_badge_label),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = colors.onPrimaryContainer,
                            )
                        }
                    }
                }
                HorizontalDivider(
                    thickness = colors.borderStrokeWidth,
                    color = colors.border.copy(alpha = if (colors.isDark) 0.7f else 0.14f),
                )
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = JambitesSpacing.md,
                bottom = bottomBarPadding.calculateBottomPadding() + 96.dp,
                start = JambitesSpacing.lg,
                end = JambitesSpacing.lg,
            ),
            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
        ) {
            // Live Windshield Spotter Badge Preview
            item(key = "windshield_preview") {
                WindshieldSpotterBadgeCard(
                    profile = state.livePreviewProfile,
                    language = language,
                    onRegeneratePin = onRegeneratePin,
                )
            }

            // Editable Spotter Form
            item(key = "spotter_form") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = JambitesShapeTokens.card,
                    color = colors.surface,
                    border = BorderStroke(colors.borderStrokeWidth, colors.border),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(JambitesSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
                    ) {
                        Text(
                            text = stringResource(R.string.profile_edit_vehicle_title),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.onSurface,
                        )

                        // Vehicle Type selector
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                        ) {
                            listOf(
                                VehicleType.CAR to R.string.vehicle_car,
                                VehicleType.AUTO to R.string.vehicle_auto,
                                VehicleType.TWO_WHEELER to R.string.vehicle_bike,
                                VehicleType.CAB to R.string.vehicle_cab,
                            ).forEach { (type, labelRes) ->
                                val selected = state.draftVehicleType == type
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectVehicleType(type) },
                                    modifier = Modifier.heightIn(min = JambitesSpacing.minTouchTarget),
                                    leadingIcon = {
                                        Icon(
                                            imageVector = vehicleIconFor(type),
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(labelRes),
                                            style = MaterialTheme.typography.labelLarge,
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = colors.primaryContainer,
                                        selectedLabelColor = colors.onPrimaryContainer,
                                        selectedLeadingIconColor = colors.onPrimaryContainer,
                                    ),
                                )
                            }
                        }

                        // Make / Model
                        OutlinedTextField(
                            value = state.draftMakeModel,
                            onValueChange = onUpdateMakeModel,
                            label = { Text(stringResource(R.string.profile_make_model_label)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = JambitesShapeTokens.cardCompact,
                        )

                        // Color Palette Swatches
                        Column(verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs)) {
                            Text(
                                text = stringResource(R.string.profile_color_label),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.onSurfaceVariant,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                                verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                            ) {
                                SpotterColorPalette.forEach { swatch ->
                                    val selected = state.draftColorHex == swatch.hex
                                    val swatchName = if (language == AppLanguage.HINDI) swatch.nameHi else swatch.nameEn
                                    val isLight = isLightSwatch(swatch.hex)
                                    Surface(
                                        onClick = { onSelectColor(swatch) },
                                        shape = JambitesShapeTokens.pill,
                                        color = if (selected) colors.primaryContainer else colors.surfaceSubtle,
                                        border = BorderStroke(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) colors.primary else colors.border.copy(alpha = 0.4f),
                                        ),
                                        modifier = Modifier.heightIn(min = 44.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(swatch.hex))
                                                    .border(1.dp, colors.border.copy(alpha = 0.65f), CircleShape),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                if (selected) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Check,
                                                        contentDescription = null,
                                                        tint = if (isLight) Color(0xFF111312) else Color.White,
                                                        modifier = Modifier.size(13.dp),
                                                    )
                                                }
                                            }
                                            Text(
                                                text = swatchName,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (selected) colors.onPrimaryContainer else colors.onSurface,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Plate Last 4 Alphanumeric Chars
                        OutlinedTextField(
                            value = state.draftPlateLastFour,
                            onValueChange = onUpdatePlate,
                            label = { Text(stringResource(R.string.profile_plate_label)) },
                            placeholder = { Text("4821") },
                            isError = state.plateError,
                            supportingText = {
                                Text(
                                    text = stringResource(
                                        if (state.plateError) {
                                            R.string.profile_plate_error
                                        } else {
                                            R.string.profile_plate_helper
                                        },
                                    ),
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Characters,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            shape = JambitesShapeTokens.cardCompact,
                        )

                        // Landmark note + quick presets
                        OutlinedTextField(
                            value = state.draftSpecialNote,
                            onValueChange = onUpdateNote,
                            label = { Text(stringResource(R.string.profile_landmark_note_label)) },
                            singleLine = false,
                            maxLines = 2,
                            modifier = Modifier.fillMaxWidth(),
                            shape = JambitesShapeTokens.cardCompact,
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                        ) {
                            notePresets.forEach { preset ->
                                Surface(
                                    onClick = { onUpdateNote(preset) },
                                    shape = JambitesShapeTokens.pill,
                                    color = colors.surfaceSubtle,
                                    border = BorderStroke(1.dp, colors.border.copy(alpha = 0.35f)),
                                ) {
                                    Text(
                                        text = preset,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurface,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = onSaveProfile,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = JambitesSpacing.minTouchTarget),
                            shape = JambitesShapeTokens.pill,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primary,
                                contentColor = colors.onPrimary,
                            ),
                        ) {
                            Text(
                                text = stringResource(R.string.profile_save_spotter_cta),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                }
            }

            // Settings Section (Theme, Language, Safety Reset, Demo Controls, Credits)
            item(key = "settings_card") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = JambitesShapeTokens.card,
                    color = colors.surface,
                    border = BorderStroke(colors.borderStrokeWidth, colors.border),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(JambitesSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
                    ) {
                        Text(
                            text = stringResource(R.string.profile_settings_title),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.onSurface,
                        )

                        // Theme selector
                        Column(verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs)) {
                            Text(
                                text = stringResource(R.string.profile_theme_label),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.onSurfaceVariant,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                                verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                            ) {
                                listOf(
                                    Triple(ThemeMode.SYSTEM, R.string.theme_system, Icons.Rounded.SettingsBrightness),
                                    Triple(ThemeMode.DAYLIGHT_HIGH_GLARE, R.string.theme_daylight, Icons.Rounded.LightMode),
                                    Triple(ThemeMode.DARK, R.string.theme_dark, Icons.Rounded.DarkMode),
                                ).forEach { (mode, labelRes, icon) ->
                                    FilterChip(
                                        selected = state.themeMode == mode,
                                        onClick = { onSelectTheme(mode) },
                                        modifier = Modifier.heightIn(min = JambitesSpacing.minTouchTarget),
                                        leadingIcon = {
                                            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                                        },
                                        label = { Text(stringResource(labelRes)) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = colors.primaryContainer,
                                            selectedLabelColor = colors.onPrimaryContainer,
                                            selectedLeadingIconColor = colors.onPrimaryContainer,
                                        ),
                                    )
                                }
                            }
                        }

                        // Language selector
                        Column(verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs)) {
                            Text(
                                text = stringResource(R.string.profile_language_label),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.onSurfaceVariant,
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                            ) {
                                listOf(
                                    AppLanguage.ENGLISH to R.string.language_english,
                                    AppLanguage.HINDI to R.string.language_hindi,
                                ).forEach { (lang, labelRes) ->
                                    FilterChip(
                                        selected = state.language == lang,
                                        onClick = { onSelectLanguage(lang) },
                                        modifier = Modifier.heightIn(min = JambitesSpacing.minTouchTarget),
                                        leadingIcon = {
                                            Icon(
                                                Icons.Rounded.Translate,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        },
                                        label = { Text(stringResource(labelRes)) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = colors.expressTealContainer,
                                            selectedLabelColor = colors.onExpressTealContainer,
                                            selectedLeadingIconColor = colors.onExpressTealContainer,
                                        ),
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = colors.border.copy(alpha = 0.2f))

                        SettingsRowItem(
                            icon = Icons.Rounded.Security,
                            title = stringResource(R.string.profile_reset_safety_title),
                            subtitle = stringResource(
                                if (state.safetyAcknowledged) {
                                    R.string.profile_safety_status_ack
                                } else {
                                    R.string.profile_safety_status_pending
                                },
                            ),
                            onClick = onResetSafety,
                        )
                        SettingsRowItem(
                            icon = Icons.Rounded.Tune,
                            title = stringResource(R.string.profile_open_demo_controls),
                            subtitle = stringResource(R.string.profile_open_demo_controls_sub),
                            onClick = {
                                onDismissSnackbar()
                                showDemoSheet = true
                            },
                        )
                        SettingsRowItem(
                            icon = Icons.Rounded.Info,
                            title = stringResource(R.string.profile_credits_title),
                            subtitle = stringResource(R.string.profile_credits_sub),
                            onClick = {
                                onDismissSnackbar()
                                showCreditsSheet = true
                            },
                        )
                    }
                }
            }

            // Order History section
            item(key = "order_history_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = JambitesSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = colors.primaryText,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = stringResource(R.string.profile_order_history_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.onSurface,
                    )
                }
            }

            if (state.orders.isEmpty()) {
                item(key = "order_history_empty") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = JambitesShapeTokens.card,
                        color = colors.surfaceSubtle,
                        border = BorderStroke(1.dp, colors.border.copy(alpha = 0.25f)),
                    ) {
                        Text(
                            text = stringResource(R.string.profile_order_history_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(JambitesSpacing.lg),
                        )
                    }
                }
            } else {
                items(state.orders, key = { it.id }) { order ->
                    OrderHistoryCard(
                        order = order,
                        language = language,
                        onOpenOrder = { onOpenOrder(order.id) },
                        onReorder = { onReorder(order) },
                    )
                }
            }
        }
    }

    if (showCreditsSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showCreditsSheet = false },
            sheetState = sheetState,
            shape = JambitesShapeTokens.sheet,
            containerColor = colors.surface,
            contentColor = colors.onSurface,
        ) {
            CreditsSheetContent(onClose = { showCreditsSheet = false })
        }
    }

    if (showDemoSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showDemoSheet = false },
            sheetState = sheetState,
            shape = JambitesShapeTokens.sheet,
            containerColor = colors.surface,
            contentColor = colors.onSurface,
        ) {
            ProfileDemoControlsSheet(
                state = state,
                onSetSeverityOverride = onSetSeverityOverride,
                onToggleSurge = onToggleSurge,
                onToggleOfflineRadar = onToggleOfflineRadar,
                onArmError = onArmError,
                onSeedSamplePastOrders = {
                    onSeedSamplePastOrders()
                    showDemoSheet = false
                },
                onResetDemoData = {
                    onResetDemoData()
                    showDemoSheet = false
                },
                onClose = { showDemoSheet = false },
            )
        }
    }
}

@Composable
private fun WindshieldSpotterBadgeCard(
    profile: VehicleSpotterProfile,
    language: AppLanguage,
    onRegeneratePin: () -> Unit,
) {
    val colors = JambitesTheme.colors
    val cardBg = if (colors.isDark) Color(0xFF141B20) else Color(0xFF15191C)
    val onCardPrimary = Color(0xFFF8FAFC)
    val onCardSecondary = Color(0xFFCBD5E1)
    val matchedSwatch = SpotterColorPalette.firstOrNull {
        it.hex == profile.colorHex || it.nameEn.equals(profile.colorName, ignoreCase = true)
    }
    val swatchName = matchedSwatch?.let {
        if (language == AppLanguage.HINDI) it.nameHi else it.nameEn
    } ?: profile.colorName

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = JambitesShapeTokens.card,
        color = cardBg,
        border = BorderStroke(2.dp, colors.primary),
        shadowElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(JambitesSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = JambitesShapeTokens.pill,
                    color = colors.primary.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, colors.primary),
                ) {
                    Text(
                        text = stringResource(R.string.spotter_windshield_badge_tag),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(Color(profile.colorHex))
                            .border(1.dp, Color.White.copy(alpha = 0.65f), CircleShape),
                    )
                    Text(
                        text = swatchName,
                        style = MaterialTheme.typography.labelMedium,
                        color = onCardPrimary,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(profile.colorHex))
                        .border(2.dp, colors.primary, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = vehicleIconFor(profile.vehicleType),
                        contentDescription = null,
                        tint = if (isLightSwatch(profile.colorHex)) Color(0xFF111312) else Color.White,
                        modifier = Modifier.size(28.dp),
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = vehicleTypeLabel(profile.vehicleType),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.primary,
                    )
                    Text(
                        text = profile.makeModel,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = onCardPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.cart_spotter_plate_format, profile.plateLastFour),
                        style = MaterialTheme.typography.titleSmall.tabular().copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.5.sp,
                        ),
                        color = onCardPrimary,
                    )
                }
            }

            if (profile.specialNote.isNotBlank()) {
                Surface(
                    shape = JambitesShapeTokens.cardCompact,
                    color = Color.White.copy(alpha = 0.08f),
                ) {
                    Text(
                        text = profile.specialNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = onCardSecondary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = JambitesSpacing.sm, vertical = JambitesSpacing.xs),
                    )
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.14f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Pin,
                            contentDescription = null,
                            tint = colors.expressTeal,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = stringResource(R.string.spotter_delivery_pin_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = onCardSecondary,
                        )
                    }
                    Text(
                        text = profile.deliveryPin4.toCharArray().joinToString(" "),
                        style = MaterialTheme.typography.headlineMedium.tabular().copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 4.sp,
                        ),
                        color = colors.primary,
                    )
                }

                OutlinedButton(
                    onClick = onRegeneratePin,
                    modifier = Modifier.heightIn(min = JambitesSpacing.minTouchTarget),
                    shape = JambitesShapeTokens.pill,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = onCardPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = stringResource(R.string.profile_regenerate_pin_cta),
                        style = MaterialTheme.typography.labelLarge,
                        color = onCardPrimary,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsRowItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val colors = JambitesTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(JambitesShapeTokens.cardCompact)
            .clickable(onClick = onClick)
            .heightIn(min = 52.dp)
            .padding(vertical = JambitesSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.primaryText,
            modifier = Modifier.size(22.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun OrderHistoryCard(
    order: Order,
    language: AppLanguage,
    onOpenOrder: () -> Unit,
    onReorder: () -> Unit,
) {
    val colors = JambitesTheme.colors
    val corridorName = if (language == AppLanguage.HINDI) order.corridorNameHi else order.corridorNameEn
    val totalQty = order.items.sumOf { it.quantity }
    val statusColors = when (order.stage) {
        OrderStage.HANDED_OVER -> colors.clearEmeraldContainer to colors.onClearEmeraldContainer
        OrderStage.CANCELLED -> colors.jamCrimsonContainer to colors.onJamCrimsonContainer
        else -> colors.primaryContainer to colors.onPrimaryContainer
    }

    Surface(
        onClick = onOpenOrder,
        modifier = Modifier.fillMaxWidth(),
        shape = JambitesShapeTokens.card,
        color = colors.surface,
        border = BorderStroke(colors.borderStrokeWidth, colors.border),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(JambitesSpacing.md),
            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = order.id,
                    style = MaterialTheme.typography.titleSmall.tabular().copy(fontWeight = FontWeight.Bold),
                    color = colors.onSurface,
                )
                Surface(
                    shape = JambitesShapeTokens.pill,
                    color = statusColors.first,
                ) {
                    Text(
                        text = orderStageLabel(order.stage),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = statusColors.second,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Text(
                text = corridorName,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = buildString {
                        append(pluralStringResource(R.plurals.item_count_label, totalQty, totalQty))
                        append(" · ")
                        append(formatShortDateTime(order.createdAtEpochMs))
                    },
                    style = MaterialTheme.typography.bodySmall.tabular(),
                    color = colors.onSurfaceVariant,
                )
                Text(
                    text = JambitesFormat.inrDecimal(order.billTotalInr),
                    style = MaterialTheme.typography.titleSmall.tabular().copy(fontWeight = FontWeight.Bold),
                    color = colors.onSurface,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = onReorder,
                    modifier = Modifier.heightIn(min = 42.dp),
                    shape = JambitesShapeTokens.pill,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Replay,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(
                        text = stringResource(R.string.profile_reorder_items_cta),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                TextButton(
                    onClick = onOpenOrder,
                    modifier = Modifier.heightIn(min = 42.dp),
                ) {
                    Text(
                        text = stringResource(
                            if (order.stage.isTerminal) {
                                R.string.profile_view_summary_cta
                            } else {
                                R.string.profile_track_live_cta
                            },
                        ),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.primaryText,
                    )
                }
            }
        }
    }
}

@Composable
private fun CreditsSheetContent(onClose: () -> Unit) {
    val colors = JambitesTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = JambitesSpacing.lg)
            .padding(bottom = JambitesSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.profile_credits_title),
                style = MaterialTheme.typography.titleLarge,
                color = colors.onSurface,
            )
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.action_close))
            }
        }
        Text(
            text = stringResource(R.string.credits_mit_block),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurface,
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = JambitesShapeTokens.cardCompact,
            color = colors.surfaceSubtle,
        ) {
            Text(
                text = stringResource(R.string.credits_teardown_note),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(JambitesSpacing.md),
            )
        }
        Button(
            onClick = onClose,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = JambitesSpacing.minTouchTarget),
            shape = JambitesShapeTokens.pill,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.primary,
                contentColor = colors.onPrimary,
            ),
        ) {
            Text(stringResource(R.string.action_close))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileDemoControlsSheet(
    state: ProfileUiState,
    onSetSeverityOverride: (JamSeverity?) -> Unit,
    onToggleSurge: () -> Unit,
    onToggleOfflineRadar: () -> Unit,
    onArmError: () -> Unit,
    onSeedSamplePastOrders: () -> Unit,
    onResetDemoData: () -> Unit,
    onClose: () -> Unit,
) {
    val colors = JambitesTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = JambitesSpacing.lg)
            .padding(bottom = JambitesSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.demo_controls_sheet_title),
                style = MaterialTheme.typography.titleLarge,
                color = colors.onSurface,
            )
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.action_close))
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs)) {
            Text(
                text = stringResource(R.string.demo_severity_label),
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
            ) {
                FilterChip(
                    selected = state.severityOverride == null,
                    onClick = { onSetSeverityOverride(null) },
                    label = { Text(stringResource(R.string.demo_severity_auto)) },
                )
                JamSeverity.entries.forEach { sev ->
                    FilterChip(
                        selected = state.severityOverride == sev,
                        onClick = { onSetSeverityOverride(sev) },
                        label = { Text(sev.name.lowercase().replaceFirstChar { it.uppercase() }) },
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.demo_surge_label),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                )
                Text(
                    text = stringResource(R.string.demo_surge_sub),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            Switch(
                checked = state.simulatedSurgeEnabled,
                onCheckedChange = { onToggleSurge() },
                colors = SwitchDefaults.colors(checkedTrackColor = colors.primary),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
            ) {
                Icon(Icons.Rounded.Radar, contentDescription = null, tint = colors.expressTeal)
                Text(
                    text = stringResource(R.string.demo_force_radar_label),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                )
            }
            Switch(
                checked = state.offlineRadarForced,
                onCheckedChange = { onToggleOfflineRadar() },
                colors = SwitchDefaults.colors(checkedTrackColor = colors.expressTeal),
            )
        }

        OutlinedButton(
            onClick = onSeedSamplePastOrders,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = JambitesSpacing.minTouchTarget),
            shape = JambitesShapeTokens.pill,
            border = BorderStroke(1.2.dp, colors.expressTeal),
        ) {
            Icon(Icons.Rounded.History, contentDescription = null, tint = colors.expressTeal, modifier = Modifier.size(17.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = stringResource(R.string.demo_seed_past_orders_cta),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.expressTeal,
                maxLines = 1,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
        ) {
            OutlinedButton(
                onClick = onArmError,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = JambitesSpacing.minTouchTarget),
                shape = JambitesShapeTokens.pill,
            ) {
                Icon(Icons.Rounded.WarningAmber, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text(
                    text = stringResource(
                        if (state.simulateErrorNextCall) R.string.demo_error_armed_short else R.string.demo_arm_error_cta,
                    ),
                    maxLines = 1,
                )
            }
            OutlinedButton(
                onClick = onResetDemoData,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = JambitesSpacing.minTouchTarget),
                shape = JambitesShapeTokens.pill,
            ) {
                Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text(
                    text = stringResource(R.string.demo_reset_seed_cta),
                    maxLines = 1,
                )
            }
        }
    }
}

private fun vehicleIconFor(type: VehicleType) = when (type) {
    VehicleType.CAR -> Icons.Rounded.DirectionsCar
    VehicleType.AUTO -> Icons.Rounded.ElectricRickshaw
    VehicleType.TWO_WHEELER -> Icons.Rounded.TwoWheeler
    VehicleType.CAB -> Icons.Rounded.LocalTaxi
}

@Composable
private fun vehicleTypeLabel(type: VehicleType): String = stringResource(
    when (type) {
        VehicleType.CAR -> R.string.vehicle_car
        VehicleType.AUTO -> R.string.vehicle_auto
        VehicleType.TWO_WHEELER -> R.string.vehicle_bike
        VehicleType.CAB -> R.string.vehicle_cab
    },
)

@Composable
fun orderStageLabel(stage: OrderStage): String = stringResource(
    when (stage) {
        OrderStage.PLACED -> R.string.stage_placed
        OrderStage.CONFIRMED -> R.string.stage_confirmed
        OrderStage.PREPARING -> R.string.stage_preparing
        OrderStage.RIDER_ASSIGNED -> R.string.stage_rider_assigned
        OrderStage.DISPATCHED -> R.string.stage_dispatched
        OrderStage.NEARBY -> R.string.stage_nearby
        OrderStage.VERIFY_PIN -> R.string.stage_verify_pin
        OrderStage.HANDED_OVER -> R.string.stage_handed_over
        OrderStage.CANCELLED -> R.string.stage_cancelled
    },
)

private fun isLightSwatch(hex: Long): Boolean {
    val r = ((hex shr 16) and 0xFF).toInt()
    val g = ((hex shr 8) and 0xFF).toInt()
    val b = (hex and 0xFF).toInt()
    return (0.299 * r + 0.587 * g + 0.114 * b) > 175
}

private fun formatShortDateTime(epochMs: Long): String = runCatching {
    val dt = Instant.fromEpochMilliseconds(epochMs).toLocalDateTime(TimeZone.currentSystemDefault())
    val hour = dt.hour.toString().padStart(2, '0')
    val min = dt.minute.toString().padStart(2, '0')
    "${dt.day}/${dt.month.number} $hour:$min"
}.getOrDefault("")
