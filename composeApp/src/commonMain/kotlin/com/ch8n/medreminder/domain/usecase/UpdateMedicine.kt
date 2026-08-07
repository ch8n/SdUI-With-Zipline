package com.ch8n.medreminder.domain.usecase

import com.ch8n.medreminder.domain.model.Medicine
import com.ch8n.medreminder.domain.model.MedicineEntry
import com.ch8n.medreminder.domain.repository.DoseScheduleInput
import com.ch8n.medreminder.domain.repository.MedicineRepository

class UpdateMedicine(
    private val repository: MedicineRepository,
) {
    suspend operator fun invoke(
        medicine: Medicine,
        scheduleId: Long,
        hour: Int,
        minute: Int,
        notes: String?,
        colorTag: String?,
    ): MedicineEntry {
        require(medicine.name.isNotBlank()) { "Medicine name is required" }
        require(medicine.dosageText.isNotBlank()) { "Dosage is required" }
        require(hour in 0..23 && minute in 0..59) { "Choose a valid daily time" }
        return repository.updateMedicine(
            medicine = medicine.copy(
                name = medicine.name.trim(),
                dosageText = medicine.dosageText.trim(),
                notes = notes?.trim()?.takeIf { it.isNotEmpty() },
                colorTag = colorTag,
            ),
            schedule = DoseScheduleInput(
                id = scheduleId,
                medicineId = medicine.id,
                hour = hour,
                minute = minute,
            ),
        )
    }
}
