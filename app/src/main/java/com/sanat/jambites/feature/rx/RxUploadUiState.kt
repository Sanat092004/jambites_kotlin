package com.sanat.jambites.feature.rx

import com.sanat.jambites.core.designsystem.component.SampleRxVariant
import com.sanat.jambites.domain.model.RxAttachment
import com.sanat.jambites.domain.model.RxCheckPoint

data class PendingRxSelection(
    val id: String,
    val localUri: String,
    val fileName: String,
    val sizeBytes: Long,
    val mimeType: String,
    val isSample: Boolean,
    val sampleVariant: SampleRxVariant? = null,
)

enum class RxValidationError {
    FILE_TOO_LARGE,
    UNSUPPORTED_MIME,
    READ_FAILED,
    UNREADABLE_SAMPLE,
}

data class RxUploadUiState(
    val existingAttachment: RxAttachment? = null,
    val selection: PendingRxSelection? = null,
    val checkedPoints: Set<RxCheckPoint> = emptySet(),
    val validationError: RxValidationError? = null,
    val isSaving: Boolean = false,
) {
    val allPointsChecked: Boolean
        get() = checkedPoints.containsAll(RxCheckPoint.entries)

    val isUnreadableSample: Boolean
        get() = selection?.sampleVariant?.isBlurryDemo == true

    val canConfirm: Boolean
        get() = selection != null && !isUnreadableSample && allPointsChecked && !isSaving
}

sealed interface RxUploadEvent {
    data object SavedAndReturn : RxUploadEvent
    data object Removed : RxUploadEvent
    data class Error(val message: String) : RxUploadEvent
}
