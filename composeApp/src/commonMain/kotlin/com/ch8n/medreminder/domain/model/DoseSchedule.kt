package com.ch8n.medreminder.domain.model

data class DoseSchedule(
    val id: Long = 0L,
    val medicineId: Long,
    val hour: Int,
    val minute: Int,
    val daysOfWeekMask: Int = EVERY_DAY_MASK,
    val enabled: Boolean = true,
)

const val EVERY_DAY_MASK: Int = 127
