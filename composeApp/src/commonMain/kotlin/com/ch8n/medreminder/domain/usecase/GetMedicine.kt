package com.ch8n.medreminder.domain.usecase

import com.ch8n.medreminder.domain.model.MedicineEntry
import com.ch8n.medreminder.domain.repository.MedicineRepository

class GetMedicine(
    private val repository: MedicineRepository,
) {
    suspend operator fun invoke(id: Long): MedicineEntry? = repository.getMedicine(id)
}
