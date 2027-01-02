package com.sanat.jambites.feature.rx

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.sanat.jambites.R
import com.sanat.jambites.core.designsystem.component.SamplePrescriptionArt
import com.sanat.jambites.core.designsystem.component.SampleRxVariant
import com.sanat.jambites.core.designsystem.component.showSingleSnackbar
import com.sanat.jambites.core.designsystem.theme.JambitesShapeTokens
import com.sanat.jambites.core.designsystem.theme.JambitesSpacing
import com.sanat.jambites.core.designsystem.theme.JambitesTheme
import com.sanat.jambites.core.designsystem.theme.tabular
import com.sanat.jambites.data.repository.RxRepositoryImpl
import com.sanat.jambites.domain.model.RxCheckPoint
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Composable
fun RxUploadRoute(
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onConfirmedReturn: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RxUploadViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        // Safe persistable URI permission attempt (some document providers don't support persistable grants).
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
        }
        val metadata = readDocumentMetadata(context, uri)
        if (metadata == null) {
            viewModel.onDocumentReadFailed()
        } else {
            viewModel.onDocumentPicked(
                uriString = uri.toString(),
                fileName = metadata.displayName,
                sizeBytes = metadata.sizeBytes,
                mimeType = metadata.mimeType,
            )
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                RxUploadEvent.SavedAndReturn -> {
                    launch {
                        snackbarHostState.showSingleSnackbar(
                            message = context.getString(R.string.rx_snackbar_saved),
                        )
                    }
                    onConfirmedReturn()
                }
                RxUploadEvent.Removed -> {
                    launch {
                        snackbarHostState.showSingleSnackbar(
                            message = context.getString(R.string.rx_snackbar_removed),
                        )
                    }
                }
                is RxUploadEvent.Error -> {
                    launch {
                        snackbarHostState.showSingleSnackbar(message = event.message)
                    }
                }
            }
        }
    }

    RxUploadScreen(
        state = uiState,
        onBack = onBack,
        onPickDocument = {
            openDocumentLauncher.launch(arrayOf("image/jpeg", "image/png", "application/pdf"))
        },
        onSelectSample = { variant ->
            val label = context.getString(variant.titleRes)
            viewModel.onSampleSelected(variant, label)
        },
        onToggleCheckPoint = viewModel::toggleCheckPoint,
        onRemoveSelection = viewModel::removeSelection,
        onConfirm = viewModel::confirmAndSave,
        modifier = modifier,
    )
}

@Composable
fun RxUploadScreen(
    state: RxUploadUiState,
    onBack: () -> Unit,
    onPickDocument: () -> Unit,
    onSelectSample: (SampleRxVariant) -> Unit,
    onToggleCheckPoint: (RxCheckPoint) -> Unit,
    onRemoveSelection: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JambitesTheme.colors

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .imePadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Surface(color = colors.surface) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = JambitesSpacing.xs, vertical = JambitesSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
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
                        Text(
                            text = stringResource(R.string.rx_screen_title),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = colors.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    HorizontalDivider(
                        thickness = colors.borderStrokeWidth,
                        color = colors.border.copy(alpha = if (colors.isDark) 0.7f else 0.14f),
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = JambitesSpacing.lg,
                    end = JambitesSpacing.lg,
                    top = JambitesSpacing.md,
                    bottom = 112.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(JambitesSpacing.md),
            ) {
                // Prominent Privacy Banner (100% on-device)
                item(key = "privacy_banner") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = JambitesShapeTokens.card,
                        color = colors.pharmacyBlueContainer,
                        border = BorderStroke(1.5.dp, colors.pharmacyBlue),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(JambitesSpacing.md),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = colors.pharmacyBlue,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(22.dp),
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = stringResource(R.string.rx_privacy_title),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.onPharmacyBlueContainer,
                                )
                                Text(
                                    text = stringResource(R.string.rx_privacy_body),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onPharmacyBlueContainer,
                                )
                            }
                        }
                    }
                }

                // Inline Validation Error
                state.validationError?.let { error ->
                    item(key = "validation_error") {
                        val errorText = when (error) {
                            RxValidationError.FILE_TOO_LARGE -> stringResource(R.string.rx_error_too_large)
                            RxValidationError.UNSUPPORTED_MIME -> stringResource(R.string.rx_error_unsupported_mime)
                            RxValidationError.READ_FAILED -> stringResource(R.string.rx_error_read_failed)
                            RxValidationError.UNREADABLE_SAMPLE -> stringResource(R.string.rx_error_unreadable_sample)
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = JambitesShapeTokens.cardCompact,
                            color = colors.jamCrimsonContainer,
                            border = BorderStroke(1.5.dp, colors.jamCrimson),
                        ) {
                            Row(
                                modifier = Modifier.padding(JambitesSpacing.md),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = colors.jamCrimson,
                                )
                                Text(
                                    text = errorText,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.onJamCrimsonContainer,
                                )
                            }
                        }
                    }
                }

                // Active Preview Card (Image via Coil 3, PDF badge, or Sample Vector Card)
                state.selection?.let { selected ->
                    item(key = "selected_preview") {
                        SelectedRxPreviewCard(
                            selection = selected,
                            onReplace = onPickDocument,
                            onRemove = onRemoveSelection,
                        )
                    }
                }

                // Source 1: Device File Picker (OpenDocument)
                item(key = "source_device") {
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
                            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                        ) {
                            Text(
                                text = stringResource(R.string.rx_source_device_title),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = colors.onSurface,
                            )
                            Text(
                                text = stringResource(R.string.rx_source_device_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                            OutlinedButton(
                                onClick = onPickDocument,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = JambitesSpacing.minTouchTarget),
                                shape = JambitesShapeTokens.pill,
                                border = BorderStroke(1.5.dp, colors.pharmacyBlue),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = colors.pharmacyBlue,
                                ),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FolderOpen,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(end = 8.dp)
                                        .size(18.dp),
                                )
                                Text(
                                    text = stringResource(R.string.rx_pick_file_cta),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                )
                            }
                        }
                    }
                }

                // Source 2: 4 Local Vector SAMPLE ONLY Rx cards
                item(key = "source_samples_header") {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(R.string.rx_source_samples_title),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.rx_source_samples_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }

                SampleRxVariant.entries.forEach { variant ->
                    item(key = "sample_${variant.name}") {
                        val isSelected = state.selection?.sampleVariant == variant
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(JambitesShapeTokens.cardCompact)
                                .clickable { onSelectSample(variant) },
                        ) {
                            SamplePrescriptionArt(
                                variant = variant,
                                selected = isSelected,
                            )
                        }
                    }
                }

                // Interactive 4-point Validity Checklist
                item(key = "checklist_card") {
                    RxChecklistCard(
                        checkedPoints = state.checkedPoints,
                        onToggle = onToggleCheckPoint,
                    )
                }

                // Full-strip dispensing notice
                item(key = "full_strip_notice") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = JambitesShapeTokens.cardCompact,
                        color = colors.surfaceSubtle,
                        border = BorderStroke(1.dp, colors.border.copy(alpha = 0.3f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(JambitesSpacing.md),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(18.dp),
                            )
                            Text(
                                text = stringResource(R.string.rx_full_strip_notice),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        // Sticky Confirm & Return to Cart bar
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = colors.surface,
            shadowElevation = 6.dp,
            border = BorderStroke(colors.borderStrokeWidth, colors.border.copy(alpha = if (colors.isDark) 0.85f else 0.2f)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = JambitesSpacing.lg, vertical = JambitesSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (!state.canConfirm) {
                    val hint = when {
                        state.selection == null -> stringResource(R.string.rx_confirm_hint_select_file)
                        state.isUnreadableSample -> stringResource(R.string.rx_confirm_hint_unreadable)
                        !state.allPointsChecked -> stringResource(
                            R.string.rx_confirm_hint_checklist,
                            state.checkedPoints.size,
                        )
                        else -> ""
                    }
                    if (hint.isNotBlank()) {
                        Text(
                            text = hint,
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
                Button(
                    onClick = onConfirm,
                    enabled = state.canConfirm,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = JambitesSpacing.minTouchTarget),
                    shape = JambitesShapeTokens.pill,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary,
                        disabledContainerColor = colors.surfaceSubtle,
                        disabledContentColor = colors.onSurfaceVariant,
                    ),
                ) {
                    if (state.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = colors.onPrimary,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .size(18.dp),
                        )
                        Text(
                            text = stringResource(R.string.rx_confirm_cta),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectedRxPreviewCard(
    selection: PendingRxSelection,
    onReplace: () -> Unit,
    onRemove: () -> Unit,
) {
    val colors = JambitesTheme.colors
    val isPdf = selection.mimeType == "application/pdf"

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = JambitesShapeTokens.card,
        color = colors.clearEmeraldContainer.copy(alpha = if (colors.isDark) 0.45f else 0.55f),
        border = BorderStroke(1.5.dp, colors.clearEmerald),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(JambitesSpacing.md),
            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Description,
                        contentDescription = null,
                        tint = colors.clearEmerald,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.rx_preview_selected_label),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.onClearEmeraldContainer,
                    )
                }
                Text(
                    text = RxUploadViewModel.formatFileSize(selection.sizeBytes),
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = colors.onClearEmeraldContainer,
                )
            }

            when {
                selection.isSample && selection.sampleVariant != null -> {
                    SamplePrescriptionArt(
                        variant = selection.sampleVariant,
                        selected = true,
                    )
                    if (selection.sampleVariant.isBlurryDemo) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = colors.jamCrimson,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = stringResource(R.string.rx_blur_warning_note),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.jamCrimson,
                            )
                        }
                    }
                }
                isPdf -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = JambitesShapeTokens.cardCompact,
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.border.copy(alpha = 0.3f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(JambitesSpacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PictureAsPdf,
                                contentDescription = null,
                                tint = colors.jamCrimson,
                                modifier = Modifier.size(36.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = selection.fileName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = stringResource(
                                        R.string.rx_preview_pdf_meta_format,
                                        RxUploadViewModel.formatFileSize(selection.sizeBytes),
                                    ),
                                    style = MaterialTheme.typography.bodySmall.tabular(),
                                    color = colors.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
                else -> {
                    AsyncImage(
                        model = selection.localUri,
                        contentDescription = selection.fileName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(JambitesShapeTokens.cardCompact)
                            .background(colors.surface),
                    )
                    Text(
                        text = selection.fileName,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onClearEmeraldContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(JambitesSpacing.sm),
            ) {
                OutlinedButton(
                    onClick = onReplace,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = JambitesSpacing.minTouchTarget),
                    shape = JambitesShapeTokens.pill,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .size(16.dp),
                    )
                    Text(
                        text = stringResource(R.string.rx_replace_action),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                OutlinedButton(
                    onClick = onRemove,
                    modifier = Modifier.heightIn(min = JambitesSpacing.minTouchTarget),
                    shape = JambitesShapeTokens.pill,
                    border = BorderStroke(1.dp, colors.jamCrimson),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.jamCrimson),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .size(16.dp),
                    )
                    Text(
                        text = stringResource(R.string.rx_remove_action),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun RxChecklistCard(
    checkedPoints: Set<RxCheckPoint>,
    onToggle: (RxCheckPoint) -> Unit,
) {
    val colors = JambitesTheme.colors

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
            verticalArrangement = Arrangement.spacedBy(JambitesSpacing.xs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Medication,
                        contentDescription = null,
                        tint = colors.pharmacyBlue,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = stringResource(R.string.rx_checklist_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.onSurface,
                    )
                }
                Surface(
                    shape = JambitesShapeTokens.pill,
                    color = if (checkedPoints.size == 4) colors.clearEmeraldContainer else colors.surfaceSubtle,
                ) {
                    Text(
                        text = "${checkedPoints.size}/4",
                        style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.Bold),
                        color = if (checkedPoints.size == 4) colors.onClearEmeraldContainer else colors.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }

            Text(
                text = stringResource(R.string.rx_checklist_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.size(2.dp))

            val items = listOf(
                Triple(RxCheckPoint.DOCTOR_DETAILS, R.string.rx_check_doctor_title, R.string.rx_check_doctor_desc),
                Triple(RxCheckPoint.DATE, R.string.rx_check_date_title, R.string.rx_check_date_desc),
                Triple(RxCheckPoint.PATIENT_DETAILS, R.string.rx_check_patient_title, R.string.rx_check_patient_desc),
                Triple(RxCheckPoint.MEDICINE_DETAILS, R.string.rx_check_medicine_title, R.string.rx_check_medicine_desc),
            )

            items.forEach { (point, titleRes, descRes) ->
                val isChecked = checkedPoints.contains(point)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clickable { onToggle(point) },
                    shape = JambitesShapeTokens.cardCompact,
                    color = if (isChecked) colors.clearEmeraldContainer.copy(alpha = 0.55f) else colors.surfaceSubtle.copy(alpha = 0.45f),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isChecked) colors.clearEmerald else colors.border.copy(alpha = 0.25f),
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = JambitesSpacing.xs, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = { onToggle(point) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = colors.clearEmerald,
                            ),
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = JambitesSpacing.sm),
                            verticalArrangement = Arrangement.spacedBy(1.dp),
                        ) {
                            Text(
                                text = stringResource(titleRes),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.onSurface,
                            )
                            Text(
                                text = stringResource(descRes),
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

private data class DocumentMetadata(
    val displayName: String,
    val sizeBytes: Long,
    val mimeType: String?,
)

private fun readDocumentMetadata(context: Context, uri: Uri): DocumentMetadata? {
    val resolver = context.contentResolver
    val mimeType = resolver.getType(uri)
    var name = "prescription_local"
    var size = -1L

    runCatching {
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIdx >= 0 && !cursor.isNull(nameIdx)) {
                    name = cursor.getString(nameIdx) ?: name
                }
                val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                    size = cursor.getLong(sizeIdx)
                }
            }
        }
    }

    // Fallback stream byte count capped at MAX + 1 if provider didn't return SIZE.
    if (size < 0L) {
        size = runCatching {
            val maxRead = RxRepositoryImpl.MAX_RX_SIZE_BYTES + 1L
            var total = 0L
            resolver.openInputStream(uri)?.use { stream ->
                val buffer = ByteArray(16 * 1024)
                while (total < maxRead) {
                    val read = stream.read(buffer)
                    if (read <= 0) break
                    total += read
                }
            } ?: return null
            total
        }.getOrElse { -1L }
    }

    return DocumentMetadata(
        displayName = name,
        sizeBytes = size,
        mimeType = mimeType,
    )
}
