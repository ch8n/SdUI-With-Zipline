package com.ch8n.medreminder.presentation.sdui

sealed interface SduiNavEvent {
    data object OpenAddMedicine : SduiNavEvent
    data class OpenEditMedicine(val medicineId: Long) : SduiNavEvent
    data class OpenComponent(val componentId: String) : SduiNavEvent
    data object SwitchToMedicinesTab : SduiNavEvent
}
