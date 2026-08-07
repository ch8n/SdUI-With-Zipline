package com.ch8n.medreminder.presentation.medicines

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ch8n.medreminder.presentation.sdui.SduiNavEvent
import com.ch8n.medreminder.presentation.sdui.SduiRenderNode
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
    ) {
        SduiRenderNode(
            node = tree,
            onAction = viewModel::onSduiAction,
            modifier = Modifier.fillMaxWidth(),
        )
    }

    state.pendingDelete?.let { entry ->
        DeleteMedicineAlertDialog(
            medicineName = entry.medicine.name,
            onConfirm = viewModel::confirmDelete,
            onDismiss = viewModel::cancelDelete,
        )
    }
}
