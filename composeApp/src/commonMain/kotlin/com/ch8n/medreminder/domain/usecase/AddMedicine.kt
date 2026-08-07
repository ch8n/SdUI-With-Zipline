package com.ch8n.medreminder.domain.usecase

import com.ch8n.medreminder.domain.model.Medicine
import com.ch8n.medreminder.domain.model.MedicineEntry
import com.ch8n.medreminder.domain.repository.DoseScheduleInput
import com.ch8n.medreminder.domain.repository.MedicineRepository

class AddMedicine(
    private val repository: MedicineRepository,
) {
    suspend operator fun invoke(
        name: String,
        dosageText: String,
        notes: String?,
        colorTag: String?,
        hour: Int,
        minute: Int,
        daysOfWeekMask: Int = 127,
    ): MedicineEntry {
        require(name.isNotBlank()) { "Medicine name is required" }
        require(dosageText.isNotBlank()) { "Dosage is required" }
        require(hour in 0..23 && minute in 0..59) { "Choose a valid daily time" }
        require(daysOfWeekMask > 0) { "Select at least one day of the week" }
        return repository.addMedicine(
            medicine = Medicine(
                name = name.trim(),
                dosageText = dosageText.trim(),
                notes = notes?.trim()?.takeIf { it.isNotEmpty() },
                colorTag = colorTag,
                createdAtEpochMs = kotlinx.datetime.Clock.System.now().toEpochMilliseconds(),
            ),
            schedule = DoseScheduleInput(
                hour = hour,
                minute = minute,
                daysOfWeekMask = daysOfWeekMask,
            ),
        )
    }
}
