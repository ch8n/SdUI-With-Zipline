package com.ch8n.medreminder.core

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow

typealias DoseLabelFormatter = (medicineName: String, dosageText: String) -> String

/**
 * Platform host for dynamic medicine rules (Zipline on Android/iOS, stub on desktop).
 * Named as a use-case-style entry so presentation/data never talk about "managers".
 */
interface MedicineRulesUseCase {

    val data: MutableStateFlow<String>
    val doseLabel: MutableStateFlow<DoseLabelFormatter>

    val scope: CoroutineScope

    fun start()

    fun updateAdherence(takenCount: Int, pendingCount: Int, skippedCount: Int)

    fun stop()
}
