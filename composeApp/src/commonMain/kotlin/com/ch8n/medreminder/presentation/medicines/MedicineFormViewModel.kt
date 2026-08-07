package com.ch8n.medreminder.presentation.medicines

import cafe.adriel.voyager.core.model.StateScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import com.ch8n.medreminder.domain.model.Medicine
import com.ch8n.medreminder.domain.model.MedicineEntry
import com.ch8n.medreminder.domain.usecase.AddMedicine
import com.ch8n.medreminder.domain.usecase.GetMedicine
import com.ch8n.medreminder.domain.usecase.UpdateMedicine
import com.ch8n.medreminder.core.sdui.SduiAction
import com.ch8n.medreminder.core.sdui.SduiFormScreens
import com.ch8n.medreminder.core.sdui.SduiNode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MedicineFormUiState(
    val name: String = "",
    val dosageText: String = "",
    val notes: String = "",
    val hour: String = "08",
    val minute: String = "00",
    val daysOfWeekMask: Int = 127,
    val colorTag: String = "mint",
    val createdAtEpochMs: Long = 0L,
    val editingId: Long? = null,
    val scheduleId: Long? = null,
    val isSaving: Boolean = false,
    val saved: Boolean = false,
    val error: String? = null,
)

class MedicineFormViewModel(
    private val getMedicine: GetMedicine,
    private val addMedicine: AddMedicine,
    private val updateMedicine: UpdateMedicine,
) : StateScreenModel<MedicineFormUiState>(MedicineFormUiState()) {

    val tree: StateFlow<SduiNode> = state.map { uiState ->
        SduiFormScreens.buildMedicineForm(
            isEditing = uiState.editingId != null,
            name = uiState.name,
            dosage = uiState.dosageText,
            notes = uiState.notes,
            hour = uiState.hour,
            minute = uiState.minute,
            daysMask = uiState.daysOfWeekMask,
            colorTag = uiState.colorTag,
            error = uiState.error,
            isSaving = uiState.isSaving,
        )
    }.stateIn(
        scope = screenModelScope,
        started = SharingStarted.Eagerly,
        initialValue = SduiFormScreens.buildMedicineForm(
            isEditing = false,
            name = "",
            dosage = "",
            notes = "",
            hour = "08",
            minute = "00",
            daysMask = 127,
            colorTag = "mint",
        ),
    )

    fun onSduiAction(action: SduiAction) {
        when (action.type) {
            SduiFormScreens.UPDATE_FIELD -> {
                val field = action.arg.orEmpty()
                val value = action.payload["value"].orEmpty()
                when (field) {
                    "name" -> updateName(value)
                    "dosageText", "dosage" -> updateDosage(value)
                    "notes" -> updateNotes(value)
                    "hour" -> updateHour(value)
                    "minute" -> updateMinute(value)
                }
            }
            SduiFormScreens.TOGGLE_DAY -> {
                val bitIndex = action.arg?.toIntOrNull()
                if (bitIndex != null) {
                    val dayBit = 1 shl bitIndex
                    val currentMask = mutableState.value.daysOfWeekMask
                    val newMask = currentMask xor dayBit
                    if (newMask != 0) {
                        updateDaysOfWeekMask(newMask)
                    }
                }
            }
            SduiFormScreens.SET_COLOR -> {
                val color = action.arg.orEmpty()
                if (color.isNotBlank()) {
                    updateColor(color)
                }
            }
            SduiFormScreens.SAVE_FORM -> {
                save()
            }
        }
    }
    fun load(id: Long?) {
        if (id == null) return
        if (mutableState.value.editingId == id) return
        screenModelScope.launch {
            getMedicine(id)?.let { entry ->
                mutableState.value = entry.toFormState()
            }
        }
    }

    fun updateName(value: String) = mutableState.update { it.copy(name = value, error = null) }
    fun updateDosage(value: String) = mutableState.update { it.copy(dosageText = value, error = null) }
    fun updateNotes(value: String) = mutableState.update { it.copy(notes = value) }
    fun updateHour(value: String) = mutableState.update { it.copy(hour = value.filter(Char::isDigit).take(2)) }
    fun updateMinute(value: String) = mutableState.update { it.copy(minute = value.filter(Char::isDigit).take(2)) }
    fun updateDaysOfWeekMask(mask: Int) = mutableState.update { it.copy(daysOfWeekMask = mask, error = null) }
    fun updateColor(value: String) = mutableState.update { it.copy(colorTag = value) }

    fun save() {
        val current = mutableState.value
        if (current.name.isBlank()) {
            mutableState.update { it.copy(error = "Medicine name is required") }
            return
        }
        if (current.dosageText.isBlank()) {
            mutableState.update { it.copy(error = "Dosage is required (e.g. 500 mg)") }
            return
        }
        if (current.daysOfWeekMask <= 0) {
            mutableState.update { it.copy(error = "Select at least one day of the week") }
            return
        }
        val hour = current.hour.toIntOrNull()
        val minute = current.minute.toIntOrNull()
        if (hour == null || minute == null || hour !in 0..23 || minute !in 0..59) {
            mutableState.update { it.copy(error = "Choose a valid daily time, such as 08:30") }
            return
        }
        mutableState.update { it.copy(isSaving = true, error = null) }
        screenModelScope.launch {
            runCatching {
                val editingId = current.editingId
                if (editingId == null) {
                    addMedicine(
                        name = current.name,
                        dosageText = current.dosageText,
                        notes = current.notes,
                        colorTag = current.colorTag,
                        hour = hour,
                        minute = minute,
                        daysOfWeekMask = current.daysOfWeekMask,
                    )
                } else {
                    updateMedicine(
                        medicine = Medicine(
                            id = editingId,
                            name = current.name,
                            dosageText = current.dosageText,
                            notes = current.notes,
                            colorTag = current.colorTag,
                            createdAtEpochMs = current.createdAtEpochMs,
                        ),
                        scheduleId = current.scheduleId ?: 0L,
                        hour = hour,
                        minute = minute,
                        notes = current.notes,
                        colorTag = current.colorTag,
                        daysOfWeekMask = current.daysOfWeekMask,
                    )
                }
            }.onSuccess {
                mutableState.update { it.copy(isSaving = false, saved = true) }
            }.onFailure { error ->
                mutableState.update {
                    it.copy(isSaving = false, error = error.message ?: "Could not save medicine")
                }
            }
        }
    }
}

private fun MedicineEntry.toFormState() = MedicineFormUiState(
    name = medicine.name,
    dosageText = medicine.dosageText,
    notes = medicine.notes.orEmpty(),
    hour = schedule.hour.toString().padStart(2, '0'),
    minute = schedule.minute.toString().padStart(2, '0'),
    daysOfWeekMask = schedule.daysOfWeekMask,
    colorTag = medicine.colorTag ?: "mint",
    createdAtEpochMs = medicine.createdAtEpochMs,
    editingId = medicine.id,
    scheduleId = schedule.id,
)
