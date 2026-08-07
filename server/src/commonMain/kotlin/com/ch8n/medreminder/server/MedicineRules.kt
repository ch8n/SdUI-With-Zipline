package com.ch8n.medreminder.server

import com.ch8n.medreminder.core.MedicineRulesService

class MedicineRules : MedicineRulesService {
    override fun adherenceTip(takenCount: Int, pendingCount: Int, skippedCount: Int): String {
        return when {
            takenCount == 0 && pendingCount == 0 && skippedCount == 0 ->
                "Add a medicine to start your routine."
            pendingCount == 0 && skippedCount == 0 ->
                "Lovely work — all doses are on track today."
            skippedCount > 0 ->
                "Be kind to yourself. You can catch up with your next dose."
            pendingCount == 1 ->
                "One dose left today. You’ve got this."
            else ->
                "$pendingCount doses are waiting for you today."
        }
    }

    override fun formatDoseLabel(medicineName: String, dosageText: String): String {
        return "$medicineName · $dosageText"
    }
}
