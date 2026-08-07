package com.ch8n.medreminder.domain.usecase

import com.ch8n.medreminder.domain.model.DoseStatus
import com.ch8n.medreminder.domain.model.TodayDose
import com.ch8n.medreminder.domain.repository.MedicineRepository

class MarkDoseSkipped(
    private val repository: MedicineRepository,
) {
    suspend operator fun invoke(dose: TodayDose) {
        repository.updateDoseStatus(
            logId = dose.log.id,
            status = DoseStatus.SKIPPED,
            takenAtEpochMs = null,
        )
    }
}
