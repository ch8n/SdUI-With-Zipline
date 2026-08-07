package com.ch8n.medreminder.domain.model

data class AdherenceSummary(
    val takenCount: Int = 0,
    val pendingCount: Int = 0,
    val skippedCount: Int = 0,
) {
    val totalCount: Int get() = takenCount + pendingCount + skippedCount
    val progress: Float
        get() = if (totalCount == 0) 0f else takenCount.toFloat() / totalCount.toFloat()
}

data class MedicineEntry(
    val medicine: Medicine,
    val schedule: DoseSchedule,
)

data class TodayDose(
    val medicine: Medicine,
    val schedule: DoseSchedule,
    val log: DoseLog,
) {
    val status: DoseStatus get() = log.status
}

data class TodayDoses(
    val dateLabel: String,
    val doses: List<TodayDose>,
    val summary: AdherenceSummary,
)
