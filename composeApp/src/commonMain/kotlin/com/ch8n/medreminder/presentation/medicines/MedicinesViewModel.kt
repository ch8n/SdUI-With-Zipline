package com.ch8n.medreminder.presentation.medicines

import cafe.adriel.voyager.core.model.StateScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import com.ch8n.medreminder.core.sdui.MedicineListItemPayload
import com.ch8n.medreminder.core.sdui.SduiAction
import com.ch8n.medreminder.core.sdui.SduiActions
import com.ch8n.medreminder.core.sdui.SduiNode
import com.ch8n.medreminder.core.sdui.SduiScreens
import com.ch8n.medreminder.domain.model.MedicineEntry
import com.ch8n.medreminder.domain.usecase.DeleteMedicine
import com.ch8n.medreminder.domain.usecase.ListMedicines
import com.ch8n.medreminder.presentation.components.formatTime
import com.ch8n.medreminder.presentation.sdui.SduiNavEvent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MedicinesUiState(
    val entries: List<MedicineEntry> = emptyList(),
    val removingIds: Set<Long> = emptySet(),
    val pendingDelete: MedicineEntry? = null,
)

class MedicinesViewModel(
    listMedicines: ListMedicines,
    private val deleteMedicine: DeleteMedicine,
) : StateScreenModel<MedicinesUiState>(MedicinesUiState()) {
    val medicines: StateFlow<List<MedicineEntry>> = listMedicines()
        .stateIn(screenModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _navEvents = MutableSharedFlow<SduiNavEvent>(extraBufferCapacity = 1)
    val navEvents: SharedFlow<SduiNavEvent> = _navEvents.asSharedFlow()

    val tree: StateFlow<SduiNode> = medicines.map { entries ->
        val payloads = entries.map { entry ->
            MedicineListItemPayload(
                id = entry.medicine.id.toString(),
                name = entry.medicine.name,
                dosageText = entry.medicine.dosageText,
                colorTag = entry.medicine.colorTag,
                scheduleLabel = "${formatDaysOfWeekMask(entry.schedule.daysOfWeekMask)} AT ${formatTime(entry.schedule.hour, entry.schedule.minute)}",
                notes = entry.medicine.notes,
            )
        }
        SduiScreens.buildMedicinesScreen(payloads)
    }.stateIn(
        scope = screenModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SduiScreens.buildMedicinesScreen(emptyList()),
    )

    init {
        screenModelScope.launch {
            medicines.collect { entries -> mutableState.update { it.copy(entries = entries) } }
        }
    }

    fun requestDelete(entry: MedicineEntry) {
        mutableState.update { it.copy(pendingDelete = entry) }
    }

    fun confirmDelete() {
        val target = state.value.pendingDelete ?: return
        mutableState.update { it.copy(pendingDelete = null) }
        delete(target)
    }

    fun cancelDelete() {
        mutableState.update { it.copy(pendingDelete = null) }
    }

    fun delete(entry: MedicineEntry) {
        mutableState.update { it.copy(removingIds = it.removingIds + entry.medicine.id) }
        screenModelScope.launch {
            deleteMedicine(entry.medicine.id)
            kotlinx.coroutines.delay(260)
            mutableState.update { it.copy(removingIds = it.removingIds - entry.medicine.id) }
        }
    }

    fun onSduiAction(action: SduiAction) {
        when (action.type) {
            SduiActions.DELETE_MEDICINE -> {
                val id = action.arg?.toLongOrNull() ?: return
                val entry = medicines.value.find { it.medicine.id == id } ?: return
                requestDelete(entry)
            }
            SduiActions.EDIT_MEDICINE -> {
                val id = action.arg?.toLongOrNull() ?: return
                _navEvents.tryEmit(SduiNavEvent.OpenEditMedicine(id))
            }
            SduiActions.OPEN_ADD_MEDICINE -> {
                _navEvents.tryEmit(SduiNavEvent.OpenAddMedicine)
            }
        }
    }
}
