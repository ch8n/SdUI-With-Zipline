package com.ch8n.medreminder.domain.model

enum class DoseStatus {
    TAKEN,
    SKIPPED,
    PENDING,
}

data class DoseLog(
    val id: Long,
    val medicineId: Long,
    val scheduleId: Long?,
    val scheduledForEpochMs: Long,
    val takenAtEpochMs: Long? = null,
    val status: DoseStatus = DoseStatus.PENDING,
)
