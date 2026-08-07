package com.ch8n.medreminder.domain.usecase

import com.ch8n.medreminder.domain.model.MedicineEntry
import com.ch8n.medreminder.domain.repository.MedicineRepository
import kotlinx.coroutines.flow.Flow

class ListMedicines(
    private val repository: MedicineRepository,
) {
    operator fun invoke(): Flow<List<MedicineEntry>> = repository.observeMedicines()

    suspend fun getById(id: Long): MedicineEntry? = repository.getMedicine(id)
}
