package com.ch8n.medreminder.domain.repository

import kotlinx.coroutines.flow.StateFlow

typealias DoseLabelFormatter = (medicineName: String, dosageText: String) -> String

interface MedicineRulesRepository {
    val tip: StateFlow<String>
    val doseLabel: StateFlow<DoseLabelFormatter>

    fun start()
    fun stop()
    fun updateAdherence(takenCount: Int, pendingCount: Int, skippedCount: Int)
}
