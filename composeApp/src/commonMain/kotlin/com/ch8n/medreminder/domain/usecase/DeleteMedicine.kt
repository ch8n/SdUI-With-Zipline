package com.ch8n.medreminder.domain.usecase

import com.ch8n.medreminder.domain.repository.MedicineRepository

class DeleteMedicine(
    private val repository: MedicineRepository,
) {
    suspend operator fun invoke(id: Long) = repository.deleteMedicine(id)
}
