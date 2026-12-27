package com.sanat.jambites.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class RxCheckPoint {
    DOCTOR_DETAILS,
    DATE,
    PATIENT_DETAILS,
    MEDICINE_DETAILS,
}

data class RxAttachment(
    val id: String,
    val localUri: String,
    val fileName: String,
    val sizeBytes: Long,
    val mimeType: String,
    val checklistConfirmed: Set<RxCheckPoint>,
    val attachedAtEpochMs: Long,
    val isSample: Boolean = false,
) {
    val isChecklistComplete: Boolean
        get() = checklistConfirmed.containsAll(RxCheckPoint.entries)
}
