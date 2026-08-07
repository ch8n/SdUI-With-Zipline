package com.ch8n.medreminder.desktop

import com.ch8n.medreminder.core.DoseLabelFormatter
import com.ch8n.medreminder.core.MedicineRulesUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow

class DesktopMedicineRulesUseCase(
    override val scope: CoroutineScope,
) : MedicineRulesUseCase {

    override val data = MutableStateFlow(
        "Desktop sandbox — Zipline host is off. Static tip + identity dose labels."
    )
    override val doseLabel = MutableStateFlow<DoseLabelFormatter> { medicineName, dosageText ->
        "$medicineName · $dosageText"
    }

    override fun start() = Unit

    override fun updateAdherence(takenCount: Int, pendingCount: Int, skippedCount: Int) {
        val total = takenCount + pendingCount + skippedCount
        data.value = when {
            total == 0 ->
                "Add a medicine to start building your daily routine."
            pendingCount > 0 && takenCount == 0 ->
                "You have $pendingCount pending dose${if (pendingCount > 1) "s" else ""} scheduled for today."
            pendingCount > 0 && takenCount > 0 ->
                "Great progress! $takenCount taken, $pendingCount more pending today."
            pendingCount == 0 && total > 0 && skippedCount == 0 ->
                "Awesome adherence! All $takenCount scheduled dose${if (takenCount > 1) "s" else ""} taken today."
            pendingCount == 0 && total > 0 ->
                "Today’s routine completed ($takenCount taken, $skippedCount skipped)."
            else ->
                "Stay consistent with your daily routine!"
        }
    }

    override fun stop() = Unit
}
