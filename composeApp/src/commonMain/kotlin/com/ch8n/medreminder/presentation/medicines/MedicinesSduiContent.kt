package com.ch8n.medreminder.presentation.medicines

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.ch8n.medreminder.presentation.sdui.SduiNavEvent
import com.ch8n.medreminder.presentation.sdui.SduiTreeHost
import org.koin.compose.koinInject

@Composable
fun MedicinesSduiContent(
    viewModel: MedicinesViewModel = koinInject(),
    modifier: Modifier = Modifier,
    onNavEvent: (SduiNavEvent) -> Unit = {},
) {
    val tree by viewModel.tree.collectAsState()
    val state by viewModel.state.collectAsState()

    LaunchedEffect(viewModel) {
        viewModel.navEvents.collect { event ->
            onNavEvent(event)
        }
    }

    SduiTreeHost(
        tree = tree,
        onAction = viewModel::onSduiAction,
        modifier = modifier,
    )

    state.pendingDelete?.let { entry ->
        DeleteMedicineAlertDialog(
            medicineName = entry.medicine.name,
            onConfirm = viewModel::confirmDelete,
            onDismiss = viewModel::cancelDelete,
        )
    }
}
