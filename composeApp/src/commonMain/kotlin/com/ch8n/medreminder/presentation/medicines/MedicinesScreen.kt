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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.koin.getScreenModel
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.ch8n.medreminder.presentation.components.EmptyState
import com.ch8n.medreminder.presentation.components.MedicineCard
import com.ch8n.medreminder.presentation.components.PixelBadge
import com.ch8n.medreminder.presentation.components.PixelButton
import com.ch8n.medreminder.presentation.components.PixelCard
import com.ch8n.medreminder.presentation.components.PixelChip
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Your medicines", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "A calm, simple rhythm for every day.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f),
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
                PixelBadge(
                    text = "${state.entries.size} ITEMS",
                    color = MaterialTheme.colorScheme.primary,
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
                        modifier = Modifier.padding(top = 24.dp),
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
                                    onDelete = { viewModel.requestDelete(entry) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    state.pendingDelete?.let { entry ->
        DeleteMedicineAlertDialog(
            medicineName = entry.medicine.name,
            onConfirm = viewModel::confirmDelete,
            onDismiss = viewModel::cancelDelete,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
data class MedicineFormScreen(
    val medicineId: Long? = null,
) : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val viewModel = getScreenModel<MedicineFormViewModel>()
        val state by viewModel.state.collectAsState()
        val formTree by viewModel.tree.collectAsState()
        LaunchedEffect(medicineId) { viewModel.load(medicineId) }
        LaunchedEffect(state.saved) {
            if (state.saved) navigator.pop()
        }
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            if (medicineId != null) "EDIT MEDICINE" else "ADD MEDICINE",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                    navigationIcon = {
                        Surface(
                            onClick = navigator::pop,
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)),
                            modifier = Modifier.padding(start = 12.dp, end = 8.dp),
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                modifier = Modifier.padding(6.dp).size(18.dp),
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                )
            },
        ) { paddingValues ->
            MedicineFormSduiContent(
                node = formTree,
                onAction = viewModel::onSduiAction,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
            )
        }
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
    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
    )
    val textFieldShape = RoundedCornerShape(4.dp)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEditing) "EDIT MEDICINE" else "ADD MEDICINE",
                        style = MaterialTheme.typography.labelLarge,
                    )
                },
                navigationIcon = {
                    Surface(
                        onClick = onBack,
                        shape = RoundedCornerShape(4.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)),
                        modifier = Modifier.padding(start = 12.dp, end = 8.dp),
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            modifier = Modifier.padding(6.dp).size(18.dp),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)),
            ) {
                PixelButton(
                    onClick = onSave,
                    enabled = !state.isSaving,
                    modifier = Modifier.fillMaxWidth().padding(16.dp).imePadding(),
                ) {
                    if (state.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    } else {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(
                            text = if (isEditing) "SAVE CHANGES" else "SAVE MEDICINE",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                }
            }
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("DETAILS //", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            OutlinedTextField(
                value = state.name,
                onValueChange = onNameChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Name") },
                placeholder = { Text("e.g. Vitamin D3") },
                singleLine = true,
                shape = textFieldShape,
                colors = textFieldColors,
            )
            OutlinedTextField(
                value = state.dosageText,
                onValueChange = onDosageChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Dosage") },
                placeholder = { Text("e.g. 1000 IU") },
                singleLine = true,
                shape = textFieldShape,
                colors = textFieldColors,
            )
            OutlinedTextField(
                value = state.notes,
                onValueChange = onNotesChanged,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Notes (optional)") },
                placeholder = { Text("Take with water") },
                minLines = 2,
                maxLines = 3,
                shape = textFieldShape,
                colors = textFieldColors,
            )

            Text("REMINDER TIME //", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = state.hour,
                    onValueChange = onHourChanged,
                    modifier = Modifier.weight(1f),
                    label = { Text("Hour (00-23)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = textFieldShape,
                    colors = textFieldColors,
                )
                OutlinedTextField(
                    value = state.minute,
                    onValueChange = onMinuteChanged,
                    modifier = Modifier.weight(1f),
                    label = { Text("Minute (00-59)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = textFieldShape,
                    colors = textFieldColors,
                )
                PixelCard(
                    modifier = Modifier.weight(1.35f).padding(top = 8.dp),
                    backgroundColor = MaterialTheme.colorScheme.primaryContainer,
                    borderColor = MaterialTheme.colorScheme.onSurface,
                    borderWidth = 1.5.dp,
                    contentPadding = 8.dp,
                ) {
                    Text("PREVIEW", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(
                        formatTime(state.hour.toIntOrNull() ?: 0, state.minute.toIntOrNull() ?: 0),
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            Text("SCHEDULE DAYS //", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 10.dp))
            DayOfWeekSelector(
                selectedMask = state.daysOfWeekMask,
                onMaskChanged = onDaysOfWeekMaskChanged,
            )

            Text("COLOR TAG //", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf("mint" to Color(0xFF0E7C7B), "coral" to Color(0xFFE58D83), "lavender" to Color(0xFF9C8ED7), "sun" to Color(0xFFE5B44E)).forEach { (tag, color) ->
                    Surface(
                        modifier = Modifier.size(40.dp).clickable { onColorChanged(tag) },
                        shape = RoundedCornerShape(4.dp),
                        color = color,
                        border = BorderStroke(
                            if (state.colorTag == tag) 3.dp else 1.5.dp,
                            if (state.colorTag == tag) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                        ),
                    ) {}
                }
            }

            state.error?.let { error ->
                Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 4.dp))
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
    val days = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            days.forEachIndexed { index, dayName ->
                val dayBit = 1 shl index
                val isSelected = (selectedMask and dayBit) != 0
                PixelChip(
                    selected = isSelected,
                    onClick = {
                        val newMask = selectedMask xor dayBit
                        if (newMask != 0) {
                            onMaskChanged(newMask)
                        }
                    },
                    label = dayName,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        PixelBadge(
            text = formatDaysOfWeekMask(selectedMask),
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

fun formatDaysOfWeekMask(mask: Int): String {
    return when (mask) {
        127 -> "REPEATS EVERY DAY"
        31 -> "REPEATS WEEKDAYS (MON–FRI)"
        96 -> "REPEATS WEEKENDS (SAT–SUN)"
        else -> {
            val names = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")
            val selected = names.filterIndexed { index, _ -> (mask and (1 shl index)) != 0 }
            if (selected.isEmpty()) "NO DAYS SELECTED"
            else "REPEATS ON ${selected.joinToString(", ")}"
        }
    }
}
