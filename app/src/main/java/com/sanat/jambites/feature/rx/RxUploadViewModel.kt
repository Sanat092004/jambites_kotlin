package com.sanat.jambites.feature.rx

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sanat.jambites.core.designsystem.component.SampleRxVariant
import com.sanat.jambites.data.repository.RxRepositoryImpl
import com.sanat.jambites.domain.model.DataResult
import com.sanat.jambites.domain.model.RxAttachment
import com.sanat.jambites.domain.model.RxCheckPoint
import com.sanat.jambites.domain.repository.RxRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class RxUploadViewModel(
    private val rxRepository: RxRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RxUploadUiState())
    val uiState: StateFlow<RxUploadUiState> = _uiState.asStateFlow()

    private val _events = Channel<RxUploadEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            val latest = rxRepository.observeAttachments().firstOrNull()?.firstOrNull()
            if (latest != null) {
                val sampleVariant = if (latest.isSample) {
                    val key = latest.localUri.removePrefix(SAMPLE_URI_PREFIX)
                    SampleRxVariant.entries.firstOrNull { it.name == key }
                } else {
                    null
                }
                _uiState.update {
                    it.copy(
                        existingAttachment = latest,
                        selection = PendingRxSelection(
                            id = latest.id,
                            localUri = latest.localUri,
                            fileName = latest.fileName,
                            sizeBytes = latest.sizeBytes,
                            mimeType = latest.mimeType,
                            isSample = latest.isSample,
                            sampleVariant = sampleVariant,
                        ),
                        checkedPoints = latest.checklistConfirmed,
                        validationError = if (sampleVariant?.isBlurryDemo == true) {
                            RxValidationError.UNREADABLE_SAMPLE
                        } else {
                            null
                        },
                    )
                }
            }
        }
    }

    fun onDocumentPicked(
        uriString: String,
        fileName: String,
        sizeBytes: Long,
        mimeType: String?,
    ) {
        val normalizedMime = mimeType?.lowercase().orEmpty()
        if (normalizedMime !in RxRepositoryImpl.ALLOWED_MIME_TYPES) {
            _uiState.update { it.copy(validationError = RxValidationError.UNSUPPORTED_MIME) }
            return
        }
        if (sizeBytes < 0L) {
            _uiState.update { it.copy(validationError = RxValidationError.READ_FAILED) }
            return
        }
        if (sizeBytes > RxRepositoryImpl.MAX_RX_SIZE_BYTES) {
            _uiState.update { it.copy(validationError = RxValidationError.FILE_TOO_LARGE) }
            return
        }

        _uiState.update {
            it.copy(
                selection = PendingRxSelection(
                    id = UUID.randomUUID().toString(),
                    localUri = uriString,
                    fileName = fileName.ifBlank { "prescription_local" },
                    sizeBytes = sizeBytes,
                    mimeType = normalizedMime,
                    isSample = false,
                    sampleVariant = null,
                ),
                // Reset checklist when replacing with a new document so reviewer consciously verifies it.
                checkedPoints = emptySet(),
                validationError = null,
            )
        }
    }

    fun onDocumentReadFailed() {
        _uiState.update { it.copy(validationError = RxValidationError.READ_FAILED) }
    }

    fun onSampleSelected(variant: SampleRxVariant, displayTitle: String) {
        _uiState.update {
            it.copy(
                selection = PendingRxSelection(
                    id = "sample-${variant.name.lowercase()}",
                    localUri = "$SAMPLE_URI_PREFIX${variant.name}",
                    fileName = displayTitle,
                    sizeBytes = SAMPLE_VECTOR_SIZE_BYTES,
                    mimeType = "image/png",
                    isSample = true,
                    sampleVariant = variant,
                ),
                checkedPoints = emptySet(),
                validationError = if (variant.isBlurryDemo) {
                    RxValidationError.UNREADABLE_SAMPLE
                } else {
                    null
                },
            )
        }
    }

    fun toggleCheckPoint(point: RxCheckPoint) {
        _uiState.update { current ->
            val updated = current.checkedPoints.toMutableSet()
            if (updated.contains(point)) {
                updated.remove(point)
            } else {
                updated.add(point)
            }
            current.copy(checkedPoints = updated)
        }
    }

    fun removeSelection() {
        val existingId = _uiState.value.existingAttachment?.id
        _uiState.update {
            it.copy(
                selection = null,
                existingAttachment = null,
                checkedPoints = emptySet(),
                validationError = null,
            )
        }
        if (existingId != null) {
            viewModelScope.launch {
                rxRepository.deleteAttachment(existingId)
                _events.send(RxUploadEvent.Removed)
            }
        }
    }

    fun confirmAndSave() {
        val current = _uiState.value
        val selection = current.selection ?: return
        if (current.isUnreadableSample) {
            _uiState.update { it.copy(validationError = RxValidationError.UNREADABLE_SAMPLE) }
            return
        }
        if (!current.allPointsChecked || current.isSaving) return

        _uiState.update { it.copy(isSaving = true, validationError = null) }
        viewModelScope.launch {
            val attachment = RxAttachment(
                id = selection.id,
                localUri = selection.localUri,
                fileName = selection.fileName,
                sizeBytes = selection.sizeBytes,
                mimeType = selection.mimeType,
                checklistConfirmed = current.checkedPoints,
                attachedAtEpochMs = System.currentTimeMillis(),
                isSample = selection.isSample,
            )
            val result = rxRepository.saveAttachment(attachment)
            _uiState.update { it.copy(isSaving = false) }
            when (result) {
                is DataResult.Success -> _events.send(RxUploadEvent.SavedAndReturn)
                is DataResult.Failure -> _events.send(RxUploadEvent.Error(result.reason))
            }
        }
    }

    companion object {
        const val SAMPLE_URI_PREFIX = "sample://"
        private const val SAMPLE_VECTOR_SIZE_BYTES = 48_128L

        fun formatFileSize(bytes: Long): String {
            return when {
                bytes >= 1024L * 1024L -> String.format(java.util.Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0))
                bytes >= 1024L -> String.format(java.util.Locale.US, "%.1f KB", bytes / 1024.0)
                else -> "$bytes B"
            }
        }
    }
}
