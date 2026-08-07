package com.ch8n.medreminder.core

import app.cash.zipline.ZiplineService

interface MedicineRulesService : ZiplineService {
    /** Human tip or adherence message; this implementation can be hot-swapped. */
    fun adherenceTip(takenCount: Int, pendingCount: Int, skippedCount: Int): String

    /** Formats a dose label without requiring a native host update. */
    fun formatDoseLabel(medicineName: String, dosageText: String): String
}
