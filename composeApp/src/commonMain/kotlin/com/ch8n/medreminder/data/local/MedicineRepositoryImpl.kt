package com.ch8n.medreminder.data.local

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.db.SqlDriver
import com.ch8n.medreminder.data.local.db.MedReminderDb
import com.ch8n.medreminder.domain.model.DoseLog
import com.ch8n.medreminder.domain.model.DoseSchedule
import com.ch8n.medreminder.domain.model.DoseStatus
import com.ch8n.medreminder.domain.model.Medicine
import com.ch8n.medreminder.domain.model.MedicineEntry
import com.ch8n.medreminder.domain.model.TodayDose
import com.ch8n.medreminder.domain.repository.DoseScheduleInput
import com.ch8n.medreminder.domain.repository.MedicineRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.toInstant

class MedicineRepositoryImpl(
    driver: SqlDriver,
) : MedicineRepository {
    private val database = MedReminderDb(driver)
    private val medicineQueries = database.medicineEntityQueries
    private val scheduleQueries = database.doseScheduleEntityQueries
    private val logQueries = database.doseLogEntityQueries
    private val ioDispatcher = Dispatchers.Default

    init {
        seedIfEmpty()
    }

    private fun seedIfEmpty() {
        val existing = medicineQueries.selectAllMedicines().executeAsList()
        if (existing.isEmpty()) {
            val now = kotlinx.datetime.Clock.System.now().toEpochMilliseconds()
            database.transaction {
                medicineQueries.insertMedicine(
                    name = "Vitamin D3",
                    dosageText = "1000 IU",
                    notes = "Take with breakfast",
                    colorTag = "sun",
                    createdAtEpochMs = now,
                )
                val medicineId = medicineQueries.selectLatestMedicineId().executeAsOne()
                scheduleQueries.insertSchedule(
                    medicineId = medicineId,
                    hour = 9L,
                    minute = 0L,
                    daysOfWeekMask = 127L,
                    enabled = 1L,
                )
            }
        }
    }

    override fun observeMedicines(): Flow<List<MedicineEntry>> =
        medicineQueries.selectAllMedicines()
            .asFlow()
            .mapToList(ioDispatcher)
            .map { medicines ->
                medicines.mapNotNull { medicine ->
                    scheduleQueries.selectScheduleForMedicine(medicine.id)
                        .executeAsOneOrNull()
                        ?.let { schedule -> medicine.toDomain(schedule) }
                }
            }

    override suspend fun getMedicine(id: Long): MedicineEntry? = withContext(ioDispatcher) {
        val medicine = medicineQueries.selectMedicineById(id).executeAsOneOrNull() ?: return@withContext null
        val schedule = scheduleQueries.selectScheduleForMedicine(id).executeAsOneOrNull()
            ?: return@withContext null
        medicine.toDomain(schedule)
    }

    override suspend fun addMedicine(
        medicine: Medicine,
        schedule: DoseScheduleInput,
    ): MedicineEntry = withContext(ioDispatcher) {
        var medicineId = 0L
        var scheduleId = 0L
        database.transaction {
            medicineQueries.insertMedicine(
                name = medicine.name,
                dosageText = medicine.dosageText,
                notes = medicine.notes,
                colorTag = medicine.colorTag,
                createdAtEpochMs = medicine.createdAtEpochMs,
            )
            medicineId = medicineQueries.selectLatestMedicineId().executeAsOne()
            scheduleQueries.insertSchedule(
                medicineId = medicineId,
                hour = schedule.hour.toLong(),
                minute = schedule.minute.toLong(),
                daysOfWeekMask = schedule.daysOfWeekMask.toLong(),
                enabled = if (schedule.enabled) 1L else 0L,
            )
            scheduleId = scheduleQueries.selectLatestScheduleId().executeAsOne()
        }
        MedicineEntry(
            medicine = medicine.copy(id = medicineId),
            schedule = DoseSchedule(
                id = scheduleId,
                medicineId = medicineId,
                hour = schedule.hour,
                minute = schedule.minute,
                daysOfWeekMask = schedule.daysOfWeekMask,
                enabled = schedule.enabled,
            ),
        )
    }

    override suspend fun updateMedicine(
        medicine: Medicine,
        schedule: DoseScheduleInput,
    ): MedicineEntry = withContext(ioDispatcher) {
        database.transaction {
            medicineQueries.updateMedicine(
                name = medicine.name,
                dosageText = medicine.dosageText,
                notes = medicine.notes,
                colorTag = medicine.colorTag,
                id = medicine.id,
            )
            scheduleQueries.updateSchedule(
                hour = schedule.hour.toLong(),
                minute = schedule.minute.toLong(),
                daysOfWeekMask = schedule.daysOfWeekMask.toLong(),
                enabled = if (schedule.enabled) 1L else 0L,
                id = schedule.id,
            )
        }
        MedicineEntry(
            medicine = medicine,
            schedule = DoseSchedule(
                id = schedule.id,
                medicineId = medicine.id,
                hour = schedule.hour,
                minute = schedule.minute,
                daysOfWeekMask = schedule.daysOfWeekMask,
                enabled = schedule.enabled,
            ),
        )
    }

    override suspend fun deleteMedicine(id: Long) = withContext(ioDispatcher) {
        database.transaction {
            logQueries.deleteLogsForMedicine(id)
            scheduleQueries.deleteSchedulesForMedicine(id)
            medicineQueries.deleteMedicine(id)
        }
    }

    override suspend fun getTodayDoses(
        date: LocalDate,
        dayStartEpochMs: Long,
        dayEndEpochMs: Long,
    ): List<TodayDose> = withContext(ioDispatcher) {
        val timeZone = TimeZone.currentSystemDefault()
        val dayBit = 1 shl (date.dayOfWeek.isoDayNumber - 1)
        scheduleQueries.selectEnabledSchedules().executeAsList().forEach { schedule ->
            if (schedule.daysOfWeekMask.toInt() and dayBit == 0) return@forEach
            val scheduledFor = LocalDateTime(
                date = date,
                time = LocalTime(schedule.hour.toInt(), schedule.minute.toInt()),
            ).toInstant(timeZone).toEpochMilliseconds()
            if (scheduledFor !in dayStartEpochMs until dayEndEpochMs) return@forEach
            if (logQueries.countLogForScheduleAt(schedule.id, scheduledFor).executeAsOne() == 0L) {
                logQueries.insertDoseLog(
                    medicineId = schedule.medicineId,
                    scheduleId = schedule.id,
                    scheduledForEpochMs = scheduledFor,
                    takenAtEpochMs = null,
                    status = DoseStatus.PENDING.name,
                )
            }
        }
        logQueries.selectTodayDoses(dayStartEpochMs, dayEndEpochMs)
            .executeAsList()
            .map { it.toDomain() }
    }

    override suspend fun updateDoseStatus(
        logId: Long,
        status: DoseStatus,
        takenAtEpochMs: Long?,
    ) = withContext(ioDispatcher) {
        logQueries.updateDoseLog(
            takenAtEpochMs = takenAtEpochMs,
            status = status.name,
            id = logId,
        )
    }
}

private fun com.ch8n.medreminder.data.local.db.MedicineEntity.toDomain(
    schedule: com.ch8n.medreminder.data.local.db.DoseScheduleEntity,
): MedicineEntry = MedicineEntry(
    medicine = Medicine(
        id = id,
        name = name,
        dosageText = dosageText,
        notes = notes,
        colorTag = colorTag,
        createdAtEpochMs = createdAtEpochMs,
    ),
    schedule = schedule.toDomain(),
)

private fun com.ch8n.medreminder.data.local.db.DoseScheduleEntity.toDomain() =
    DoseSchedule(
        id = id,
        medicineId = medicineId,
        hour = hour.toInt(),
        minute = minute.toInt(),
        daysOfWeekMask = daysOfWeekMask.toInt(),
        enabled = enabled != 0L,
    )

private fun com.ch8n.medreminder.data.local.db.SelectTodayDoses.toDomain() = TodayDose(
    medicine = Medicine(
        id = medicineId,
        name = medicineName,
        dosageText = medicineDosageText,
        notes = medicineNotes,
        colorTag = medicineColorTag,
        createdAtEpochMs = medicineCreatedAtEpochMs,
    ),
    schedule = DoseSchedule(
        id = scheduleId,
        medicineId = scheduleMedicineId,
        hour = scheduleHour.toInt(),
        minute = scheduleMinute.toInt(),
        daysOfWeekMask = scheduleDaysOfWeekMask.toInt(),
        enabled = scheduleEnabled != 0L,
    ),
    log = DoseLog(
        id = logId,
        medicineId = medicineId,
        scheduleId = scheduleId,
        scheduledForEpochMs = logScheduledForEpochMs,
        takenAtEpochMs = logTakenAtEpochMs,
        status = runCatching { DoseStatus.valueOf(logStatus) }.getOrDefault(DoseStatus.PENDING),
    ),
)
