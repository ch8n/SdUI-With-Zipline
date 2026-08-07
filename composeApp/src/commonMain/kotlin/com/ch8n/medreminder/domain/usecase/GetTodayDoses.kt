package com.ch8n.medreminder.domain.usecase

import com.ch8n.medreminder.domain.model.AdherenceSummary
import com.ch8n.medreminder.domain.model.DoseStatus
import com.ch8n.medreminder.domain.model.TodayDoses
import com.ch8n.medreminder.domain.repository.MedicineRepository
import kotlinx.datetime.Clock
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus

class GetTodayDoses(
    private val repository: MedicineRepository,
) {
    suspend operator fun invoke(now: Clock = Clock.System): TodayDoses {
        val instant = now.now()
        val timeZone = TimeZone.currentSystemDefault()
        val date = instant.toLocalDateTime(timeZone).date
        val start = date.atStartOfDayIn(timeZone)
        val end = (date + DatePeriod(days = 1)).atStartOfDayIn(timeZone)
        val doses = repository.getTodayDoses(
            date = date,
            dayStartEpochMs = start.toEpochMilliseconds(),
            dayEndEpochMs = end.toEpochMilliseconds(),
        )
        val summary = AdherenceSummary(
            takenCount = doses.count { it.status == DoseStatus.TAKEN },
            pendingCount = doses.count { it.status == DoseStatus.PENDING },
            skippedCount = doses.count { it.status == DoseStatus.SKIPPED },
        )
        return TodayDoses(
            dateLabel = date.toString(),
            doses = doses,
            summary = summary,
        )
    }
}
