package com.ch8n.medreminder.presentation.medicines

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.koin.getScreenModel
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import androidx.compose.material3.FilterChip
import com.ch8n.medreminder.presentation.components.EmptyState
import com.ch8n.medreminder.presentation.components.MedicineCard
import com.ch8n.medreminder.presentation.components.formatTime
import org.koin.compose.koinInject

@Composable
fun MedicinesContent(
    viewModel: MedicinesViewModel = koinInject(),
    modifier: Modifier = Modifier,
    onAdd: () -> Unit,
    onEdit: (Long) -> Unit,
) {
    val state by viewModel.state.collectAsState()
    AnimatedVisibility(
        visible = true,
        modifier = modifier.fillMaxSize(),
        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 10 }),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(start = 20.dp, top = 24.dp, end = 20.dp, bottom = 14.dp)) {
                Text("Your medicines", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "A calm, simple rhythm for every day.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f),
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            AnimatedContent(
                targetState = state.entries.isEmpty(),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "medicine-empty-to-list",
            ) { isEmpty ->
                if (isEmpty) {
                    EmptyState(
                        title = "No medicines yet",
                        message = "Set up your first daily reminder in less than a minute.",
                        actionLabel = "Add medicine",
                        onAction = onAdd,
                        modifier = Modifier.padding(top = 36.dp),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(state.entries, key = { it.medicine.id }) { entry ->
                            AnimatedVisibility(
                                visible = entry.medicine.id !in state.removingIds,
                                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 5 }),
                                exit = fadeOut(),
                            ) {
                                MedicineCard(
                                    entry = entry,
                                    onEdit = { onEdit(entry.medicine.id) },
                                    onDelete = { viewModel.delete(entry) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

data class MedicineFormScreen(
    val medicineId: Long? = null,
) : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val viewModel = getScreenModel<MedicineFormViewModel>()
        val state by viewModel.state.collectAsState()
        LaunchedEffect(medicineId) { viewModel.load(medicineId) }
        LaunchedEffect(state.saved) {
            if (state.saved) navigator.pop()
        }
        MedicineFormContent(
            state = state,
            isEditing = medicineId != null,
            onBack = navigator::pop,
            onNameChanged = viewModel::updateName,
            onDosageChanged = viewModel::updateDosage,
            onNotesChanged = viewModel::updateNotes,
            onHourChanged = viewModel::updateHour,
            onMinuteChanged = viewModel::updateMinute,
            onDaysOfWeekMaskChanged = viewModel::updateDaysOfWeekMask,
            onColorChanged = viewModel::updateColor,
            onSave = viewModel::save,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MedicineFormContent(
    state: MedicineFormUiState,
    isEditing: Boolean,
    onBack: () -> Unit,
    onNameChanged: (String) -> Unit,
    onDosageChanged: (String) -> Unit,
    onNotesChanged: (String) -> Unit,
    onHourChanged: (String) -> Unit,
    onMinuteChanged: (String) -> Unit,
    onDaysOfWeekMaskChanged: (Int) -> Unit,
    onColorChanged: (String) -> Unit,
    onSave: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Edit medicine" else "Add medicine") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
            )
        },
        bottomBar = {
            Surface(shadowElevation = 8.dp) {
                Button(
                    onClick = onSave,
                    enabled = !state.isSaving,
                    modifier = Modifier.fillMaxWidth().padding(16.dp).imePadding(),
                ) {
                    if (state.isSaving) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Text(if (isEditing) "Save changes" else "Save medicine", modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("Medicine details", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = state.name,
                onValueChange = onNameChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Name") },
                placeholder = { Text("e.g. Vitamin D3") },
                singleLine = true,
            )
            OutlinedTextField(
                value = state.dosageText,
                onValueChange = onDosageChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Dosage") },
                placeholder = { Text("e.g. 1000 IU") },
                singleLine = true,
            )
            OutlinedTextField(
                value = state.notes,
                onValueChange = onNotesChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Notes (optional)") },
                placeholder = { Text("Take with water") },
                minLines = 2,
                maxLines = 3,
            )
            Text("Daily reminder", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = state.hour,
                    onValueChange = onHourChanged,
                    modifier = Modifier.weight(1f),
                    label = { Text("Hour (00-23)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = state.minute,
                    onValueChange = onMinuteChanged,
                    modifier = Modifier.weight(1f),
                    label = { Text("Minute (00-59)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
                Column(modifier = Modifier.weight(1.35f).padding(top = 8.dp)) {
                    Text("Time preview", style = MaterialTheme.typography.labelLarge)
                    Text(
                        formatTime(state.hour.toIntOrNull() ?: 0, state.minute.toIntOrNull() ?: 0),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Text("Schedule days", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 10.dp))
            DayOfWeekSelector(
                selectedMask = state.daysOfWeekMask,
                onMaskChanged = onDaysOfWeekMaskChanged,
            )
            Text("Color tag", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf("mint" to Color(0xFF56AFA2), "coral" to Color(0xFFE58D83), "lavender" to Color(0xFF9C8ED7), "sun" to Color(0xFFE5B44E)).forEach { (tag, color) ->
                    Surface(
                        modifier = Modifier.size(42.dp).clickable { onColorChanged(tag) },
                        shape = CircleShape,
                        color = color,
                        border = if (state.colorTag == tag) BorderStroke(3.dp, MaterialTheme.colorScheme.onSurface) else null,
                    ) {}
                }
            }
            state.error?.let { error ->
                Text(error, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
fun DayOfWeekSelector(
    selectedMask: Int,
    onMaskChanged: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            days.forEachIndexed { index, dayName ->
                val dayBit = 1 shl index
                val isSelected = (selectedMask and dayBit) != 0
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        val newMask = selectedMask xor dayBit
                        if (newMask != 0) {
                            onMaskChanged(newMask)
                        }
                    },
                    label = {
                        Text(
                            text = dayName,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Text(
            text = formatDaysOfWeekMask(selectedMask),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

fun formatDaysOfWeekMask(mask: Int): String {
    return when (mask) {
        127 -> "Repeats every day"
        31 -> "Repeats weekdays (Mon–Fri)"
        96 -> "Repeats weekends (Sat–Sun)"
        else -> {
            val names = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            val selected = names.filterIndexed { index, _ -> (mask and (1 shl index)) != 0 }
            if (selected.isEmpty()) "No days selected"
            else "Repeats on ${selected.joinToString(", ")}"
        }
    }
}
