package com.ch8n.medreminder.presentation.today

import cafe.adriel.voyager.core.model.StateScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import com.ch8n.medreminder.core.sdui.AdherenceSummaryPayload
import com.ch8n.medreminder.core.sdui.DosePayload
import com.ch8n.medreminder.core.sdui.SduiAction
import com.ch8n.medreminder.core.sdui.SduiActions
import com.ch8n.medreminder.core.sdui.SduiDoseStatuses
import com.ch8n.medreminder.core.sdui.SduiNode
import com.ch8n.medreminder.core.sdui.SduiScreens
import com.ch8n.medreminder.core.sdui.TodayPayload
import com.ch8n.medreminder.domain.model.AdherenceSummary
import com.ch8n.medreminder.domain.model.DoseStatus
import com.ch8n.medreminder.domain.model.TodayDose
import com.ch8n.medreminder.domain.repository.DoseLabelFormatter
import com.ch8n.medreminder.domain.repository.MedicineRepository
import com.ch8n.medreminder.domain.repository.MedicineRulesRepository
import com.ch8n.medreminder.domain.usecase.GetTodayDoses
import com.ch8n.medreminder.domain.usecase.MarkDoseSkipped
import com.ch8n.medreminder.domain.usecase.MarkDoseTaken
import com.ch8n.medreminder.presentation.components.formatTime
import com.ch8n.medreminder.presentation.sdui.SduiNavEvent
import com.ch8n.medreminder.domain.repository.TodaySduiRepository
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TodayUiState(
    val dateLabel: String = "Today",
    val doses: List<TodayDose> = emptyList(),
    val summary: AdherenceSummary = AdherenceSummary(),
    val isLoading: Boolean = true,
    val error: String? = null,
)

class TodayViewModel(
    private val todaySduiRepository: TodaySduiRepository,
    private val getTodayDoses: GetTodayDoses,
    private val markDoseTaken: MarkDoseTaken,
    private val markDoseSkipped: MarkDoseSkipped,
    private val medicineRulesRepository: MedicineRulesRepository,
    private val medicineRepository: MedicineRepository,
) : StateScreenModel<TodayUiState>(TodayUiState()) {
    private var refreshJob: Job? = null

    val tip: StateFlow<String> = medicineRulesRepository.tip.stateIn(
        scope = screenModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = "Add a medicine to start your routine.",
    )

    val doseLabel: StateFlow<DoseLabelFormatter> = medicineRulesRepository.doseLabel.stateIn(
        scope = screenModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = { name, dosage -> "$name · $dosage" },
    )

    private val _navEvents = MutableSharedFlow<SduiNavEvent>(extraBufferCapacity = 1)
    val navEvents: SharedFlow<SduiNavEvent> = _navEvents.asSharedFlow()

    val tree: StateFlow<SduiNode> = combine(todaySduiRepository.tree, state) { guestTree, uiState ->
        when {
            uiState.isLoading -> buildTodayLoadingScreen()
            uiState.error != null -> buildTodayErrorScreen(uiState.error)
            else -> guestTree
        }
    }.stateIn(
        scope = screenModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = buildTodayLoadingScreen(),
    )

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        mutableState.update {
            it.copy(isLoading = false, error = throwable.message ?: "Could not load today’s doses")
        }
    }

    init {
        medicineRulesRepository.start()
        todaySduiRepository.start()
        refresh()
        screenModelScope.launch {
            medicineRepository.observeMedicines().collect {
                refresh()
            }
        }
        screenModelScope.launch {
            tip.collect { currentTip ->
                todaySduiRepository.update(buildPayload(state.value), currentTip)
            }
        }
    }

    fun refresh() {
        refreshJob?.cancel()
        refreshJob = screenModelScope.launch(exceptionHandler) {
            mutableState.update { it.copy(isLoading = true, error = null) }
            val result = getTodayDoses()
            val newState = TodayUiState(
                dateLabel = result.dateLabel,
                doses = result.doses,
                summary = result.summary,
                isLoading = false,
            )
            mutableState.value = newState
            todaySduiRepository.update(buildPayload(newState), tip.value)
            medicineRulesRepository.updateAdherence(
                takenCount = result.summary.takenCount,
                pendingCount = result.summary.pendingCount,
                skippedCount = result.summary.skippedCount,
            )
        }
    }

    fun markTaken(dose: TodayDose) {
        updateDose { markDoseTaken(dose) }
    }

    fun markSkipped(dose: TodayDose) {
        updateDose { markDoseSkipped(dose) }
    }

    fun onSduiAction(action: SduiAction) {
        when (action.type) {
            SduiActions.MARK_TAKEN -> {
                val doseId = action.arg?.toLongOrNull() ?: return
                val dose = state.value.doses.find { it.log.id == doseId }
                if (dose != null) {
                    markTaken(dose)
                }
            }
            SduiActions.MARK_SKIPPED -> {
                val doseId = action.arg?.toLongOrNull() ?: return
                val dose = state.value.doses.find { it.log.id == doseId }
                if (dose != null) {
                    markSkipped(dose)
                }
            }
            SduiActions.OPEN_MEDICINES -> {
                _navEvents.tryEmit(SduiNavEvent.SwitchToMedicinesTab)
            }
            SduiActions.OPEN_ADD_MEDICINE -> {
                _navEvents.tryEmit(SduiNavEvent.OpenAddMedicine)
            }
            SduiActions.REFRESH -> {
                refresh()
            }
        }
    }

    private fun updateDose(action: suspend () -> Unit) {
        screenModelScope.launch(exceptionHandler) {
            action()
            refresh()
        }
    }

    private fun buildPayload(state: TodayUiState): TodayPayload {
        return TodayPayload(
            dateLabel = state.dateLabel,
            summary = AdherenceSummaryPayload(
                totalCount = state.summary.totalCount,
                takenCount = state.summary.takenCount,
                pendingCount = state.summary.pendingCount,
                skippedCount = state.summary.skippedCount,
            ),
            doses = state.doses.map { dose ->
                DosePayload(
                    id = dose.log.id.toString(),
                    medicineId = dose.medicine.id.toString(),
                    medicineName = dose.medicine.name,
                    dosageText = dose.medicine.dosageText,
                    scheduledTime = formatTime(dose.schedule.hour, dose.schedule.minute),
                    status = when (dose.status) {
                        DoseStatus.TAKEN -> SduiDoseStatuses.TAKEN
                        DoseStatus.SKIPPED -> SduiDoseStatuses.SKIPPED
                        DoseStatus.PENDING -> SduiDoseStatuses.PENDING
                    },
                    notes = dose.medicine.notes,
                )
            },
        )
    }

    private fun buildTodayLoadingScreen(): SduiNode = SduiScreens.buildTodayLoading()

    private fun buildTodayErrorScreen(error: String): SduiNode = SduiScreens.buildTodayError(error)

    override fun onDispose() {
        medicineRulesRepository.stop()
        todaySduiRepository.stop()
        super.onDispose()
    }
}
