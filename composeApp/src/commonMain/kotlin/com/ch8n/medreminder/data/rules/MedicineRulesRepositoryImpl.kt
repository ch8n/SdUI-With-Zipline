package com.ch8n.medreminder.data.rules

import com.ch8n.medreminder.core.MedicineRulesUseCase
import com.ch8n.medreminder.domain.repository.DoseLabelFormatter
import com.ch8n.medreminder.domain.repository.MedicineRulesRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MedicineRulesRepositoryImpl(
    private val medicineRulesUseCase: MedicineRulesUseCase,
) : MedicineRulesRepository {

    override val tip: StateFlow<String> = medicineRulesUseCase.data.asStateFlow()

    override val doseLabel: StateFlow<DoseLabelFormatter> = medicineRulesUseCase.doseLabel.asStateFlow()

    override fun start() {
        medicineRulesUseCase.start()
    }

    override fun stop() {
        medicineRulesUseCase.stop()
    }

    override fun updateAdherence(takenCount: Int, pendingCount: Int, skippedCount: Int) {
        medicineRulesUseCase.updateAdherence(takenCount, pendingCount, skippedCount)
    }
}
