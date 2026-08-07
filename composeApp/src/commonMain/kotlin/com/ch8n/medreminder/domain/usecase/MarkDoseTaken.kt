package com.ch8n.medreminder.domain.usecase

import com.ch8n.medreminder.domain.model.TodayDose
import com.ch8n.medreminder.domain.repository.MedicineRepository
import kotlinx.datetime.Clock

class MarkDoseTaken(
    private val repository: MedicineRepository,
) {
    suspend operator fun invoke(dose: TodayDose) {
        repository.updateDoseStatus(
            logId = dose.log.id,
            status = com.ch8n.medreminder.domain.model.DoseStatus.TAKEN,
            takenAtEpochMs = Clock.System.now().toEpochMilliseconds(),
        )
    }
}
