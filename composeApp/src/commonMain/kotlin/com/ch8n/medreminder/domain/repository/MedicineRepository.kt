package com.ch8n.medreminder.domain.repository

import com.ch8n.medreminder.domain.model.DoseStatus
import com.ch8n.medreminder.domain.model.Medicine
import com.ch8n.medreminder.domain.model.MedicineEntry
import com.ch8n.medreminder.domain.model.TodayDose
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

interface MedicineRepository {
    fun observeMedicines(): Flow<List<MedicineEntry>>

    suspend fun getMedicine(id: Long): MedicineEntry?

    suspend fun addMedicine(medicine: Medicine, schedule: DoseScheduleInput): MedicineEntry

    suspend fun updateMedicine(medicine: Medicine, schedule: DoseScheduleInput): MedicineEntry

    suspend fun deleteMedicine(id: Long)

    suspend fun getTodayDoses(
        date: LocalDate,
        dayStartEpochMs: Long,
        dayEndEpochMs: Long,
    ): List<TodayDose>

    suspend fun updateDoseStatus(
        logId: Long,
        status: DoseStatus,
        takenAtEpochMs: Long?,
    )
}

data class DoseScheduleInput(
    val id: Long = 0L,
    val medicineId: Long = 0L,
    val hour: Int,
    val minute: Int,
    val daysOfWeekMask: Int = 127,
    val enabled: Boolean = true,
)
