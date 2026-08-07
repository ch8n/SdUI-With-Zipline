package com.ch8n.medreminder.presentation.medicines

import cafe.adriel.voyager.core.model.StateScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import com.ch8n.medreminder.core.DoseLabelFormatter
import com.ch8n.medreminder.core.ServerManager
import com.ch8n.medreminder.domain.model.MedicineEntry
import com.ch8n.medreminder.domain.usecase.DeleteMedicine
import com.ch8n.medreminder.domain.usecase.ListMedicines
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MedicinesUiState(
    val entries: List<MedicineEntry> = emptyList(),
    val removingIds: Set<Long> = emptySet(),
)

class MedicinesViewModel(
    listMedicines: ListMedicines,
    private val deleteMedicine: DeleteMedicine,
) : StateScreenModel<MedicinesUiState>(MedicinesUiState()) {
    val medicines: StateFlow<List<MedicineEntry>> = listMedicines()
        .stateIn(screenModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        screenModelScope.launch {
            medicines.collect { entries -> mutableState.update { it.copy(entries = entries) } }
        }
    }

    fun delete(entry: MedicineEntry) {
        mutableState.update { it.copy(removingIds = it.removingIds + entry.medicine.id) }
        screenModelScope.launch {
            deleteMedicine(entry.medicine.id)
            kotlinx.coroutines.delay(260)
            mutableState.update { it.copy(removingIds = it.removingIds - entry.medicine.id) }
        }
    }
}
