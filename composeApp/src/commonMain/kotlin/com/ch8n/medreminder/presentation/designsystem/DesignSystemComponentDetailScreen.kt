package com.ch8n.medreminder.presentation.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.ch8n.medreminder.core.sdui.SduiAlignments
import com.ch8n.medreminder.core.sdui.SduiColors
import com.ch8n.medreminder.core.sdui.SduiDs
import com.ch8n.medreminder.core.sdui.SduiExtras
import com.ch8n.medreminder.core.sdui.SduiNode
import com.ch8n.medreminder.core.sdui.SduiNodeTypes
import com.ch8n.medreminder.core.sdui.SduiTextStyles
import com.ch8n.medreminder.domain.model.DoseLog
import com.ch8n.medreminder.domain.model.DoseSchedule
import com.ch8n.medreminder.domain.model.DoseStatus
import com.ch8n.medreminder.domain.model.Medicine
import com.ch8n.medreminder.domain.model.MedicineEntry
import com.ch8n.medreminder.domain.model.TodayDose
import com.ch8n.medreminder.presentation.components.DoseCard
import com.ch8n.medreminder.presentation.components.EmptyState
import com.ch8n.medreminder.presentation.components.MedicineCard
import com.ch8n.medreminder.presentation.components.PixelBadge
import com.ch8n.medreminder.presentation.components.PixelButton
import com.ch8n.medreminder.presentation.components.PixelCard
import com.ch8n.medreminder.presentation.components.PixelChip
import com.ch8n.medreminder.presentation.components.PixelIconFrame
import com.ch8n.medreminder.presentation.components.PixelProgressBar
import com.ch8n.medreminder.presentation.sdui.SduiRenderNode
import com.ch8n.medreminder.presentation.theme.PendingColor
import com.ch8n.medreminder.presentation.theme.SkippedColor
import com.ch8n.medreminder.presentation.theme.TakenColor

data class DesignSystemComponentDetailScreen(val componentId: String) : Screen {

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val item = remember(componentId) { DesignSystemCatalog.getById(componentId) }

        Scaffold { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
            ) {
                // Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    PixelButton(
                        onClick = { navigator.pop() },
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        borderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "BACK",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(start = 6.dp),
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item?.name ?: componentId,
                            style = MaterialTheme.typography.titleLarge,
                        )
                        item?.category?.let { cat ->
                            Text(
                                text = cat.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }

                // Component Detail Sections
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    item {
                        when (componentId) {
                            "pixel_card" -> PixelCardShowcase()
                            "pixel_badge" -> PixelBadgeShowcase()
                            "pixel_progress" -> PixelProgressBarShowcase()
                            "pixel_button" -> PixelButtonShowcase()
                            "pixel_icon_frame" -> PixelIconFrameShowcase()
                            "pixel_chip" -> PixelChipShowcase()
                            "dose_card" -> DoseCardShowcase()
                            "empty_state" -> EmptyStateShowcase()
                            "medicine_card" -> MedicineCardShowcase()
                            "lazy_column" -> LazyColumnShowcase()
                            "lazy_row" -> LazyRowShowcase()
                            "grid" -> GridShowcase()
                            "lazy_grid" -> LazyGridShowcase()
                            "box" -> BoxShowcase()
                            "divider" -> DividerShowcase()
                            "text_field" -> TextFieldShowcase()
                            "column" -> ColumnShowcase()
                            "row" -> RowShowcase()
                            "spacer" -> SpacerShowcase()
                            "text" -> TextShowcase()
                            else -> Text("Unknown component ID: $componentId")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
        fontFamily = FontFamily.Monospace,
        modifier = Modifier.padding(bottom = 6.dp),
    )
}

@Composable
private fun PixelCardShowcase() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader("DEFAULT SURFACE")
        PixelCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = MaterialTheme.colorScheme.surface,
        ) {
            Text("Default Surface Card", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(4.dp))
            Text(
                "Standard surface background with 1.5.dp border and 16.dp padding.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            )
        }

        SectionHeader("SURFACE VARIANT BACKGROUND")
        PixelCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = MaterialTheme.colorScheme.surfaceVariant,
        ) {
            Text("Surface Variant Card", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(4.dp))
            Text(
                "Uses surfaceVariant color scheme token for secondary grouping.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            )
        }

        SectionHeader("TIGHT PADDING & THICK ACCENT BORDER")
        PixelCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = MaterialTheme.colorScheme.primaryContainer,
            borderColor = MaterialTheme.colorScheme.primary,
            borderWidth = 3.dp,
            contentPadding = 8.dp,
        ) {
            Text(
                "Compact Card (8.dp padding, 3.dp primary border)",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

@Composable
private fun PixelBadgeShowcase() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader("SEMANTIC STATUS BADGES")
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PixelBadge(text = "TAKEN", color = TakenColor)
            PixelBadge(text = "PENDING", color = PendingColor)
            PixelBadge(text = "SKIPPED", color = SkippedColor)
        }

        SectionHeader("PRIMARY & CONTAINER BADGES")
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PixelBadge(text = "PRIMARY DEFAULT", color = MaterialTheme.colorScheme.primary)
            PixelBadge(
                text = "SECONDARY",
                color = MaterialTheme.colorScheme.secondary,
            )
            PixelBadge(
                text = "HIGH PRIORITY",
                color = Color(0xFFE58D83),
                backgroundColor = Color(0xFFE58D83).copy(alpha = 0.15f),
                borderColor = Color(0xFFE58D83),
            )
        }
    }
}

@Composable
private fun PixelProgressBarShowcase() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader("PROGRESS 0%")
        PixelProgressBar(progress = 0f, modifier = Modifier.fillMaxWidth())

        SectionHeader("PROGRESS ~30%")
        PixelProgressBar(progress = 0.3f, modifier = Modifier.fillMaxWidth())

        SectionHeader("PROGRESS 50%")
        PixelProgressBar(progress = 0.5f, modifier = Modifier.fillMaxWidth())

        SectionHeader("PROGRESS 100%")
        PixelProgressBar(progress = 1.0f, modifier = Modifier.fillMaxWidth())

        SectionHeader("CUSTOM SEGMENT COUNT (5 SEGMENTS - 60%)")
        PixelProgressBar(
            progress = 0.6f,
            segments = 5,
            color = TakenColor,
            modifier = Modifier.fillMaxWidth(),
        )

        SectionHeader("CUSTOM SEGMENT COUNT (14 SEGMENTS - 75%)")
        PixelProgressBar(
            progress = 0.75f,
            segments = 14,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun PixelButtonShowcase() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader("PRIMARY (ENABLED)")
        PixelButton(
            onClick = {},
            modifier = Modifier.fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ) {
            Text("PRIMARY ACTION", style = MaterialTheme.typography.labelSmall)
        }

        SectionHeader("DISABLED STATE")
        PixelButton(
            onClick = {},
            enabled = false,
            modifier = Modifier.fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ) {
            Text("DISABLED ACTION", style = MaterialTheme.typography.labelSmall)
        }

        SectionHeader("SUCCESS CONTAINER (TAKEN COLOR)")
        PixelButton(
            onClick = {},
            modifier = Modifier.fillMaxWidth(),
            containerColor = TakenColor,
            contentColor = Color.White,
        ) {
            Text("TAKE DOSE", style = MaterialTheme.typography.labelSmall)
        }

        SectionHeader("DANGER / OUTLINE SKIP STYLE")
        PixelButton(
            onClick = {},
            modifier = Modifier.fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = SkippedColor,
            borderColor = SkippedColor,
        ) {
            Text("SKIP DOSE", style = MaterialTheme.typography.labelSmall)
        }

        SectionHeader("WITH ICON + TEXT (FAB STYLE)")
        PixelButton(
            onClick = {},
            modifier = Modifier.fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(
                text = "ADD MEDICINE",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(start = 6.dp),
            )
        }
    }
}

@Composable
private fun PixelIconFrameShowcase() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader("LETTER SYMBOL AVATARS")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PixelIconFrame(symbol = "A")
            PixelIconFrame(symbol = "M")
            PixelIconFrame(symbol = "V")
            PixelIconFrame(symbol = "Z")
        }

        SectionHeader("EMOJI & SYMBOL VARIANTS")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PixelIconFrame(symbol = "💊")
            PixelIconFrame(symbol = "✚")
            PixelIconFrame(symbol = "⏰")
            PixelIconFrame(symbol = "⭐")
        }

        SectionHeader("CONTAINER COLOR PALETTES")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PixelIconFrame(
                symbol = "A",
                containerColor = Color(0xFFE58D83),
                contentColor = Color.White,
            )
            PixelIconFrame(
                symbol = "M",
                containerColor = Color(0xFF9C8ED7),
                contentColor = Color.White,
            )
            PixelIconFrame(
                symbol = "S",
                containerColor = Color(0xFFE5B44E),
                contentColor = Color.White,
            )
            PixelIconFrame(
                symbol = "T",
                containerColor = TakenColor,
                contentColor = Color.White,
            )
        }
    }
}

@Composable
private fun PixelChipShowcase() {
    var interactiveSelected by remember { mutableStateOf(setOf("DAILY", "MORNING")) }
    val chipOptions = listOf("DAILY", "MORNING", "EVENING", "NIGHT", "AS NEEDED")

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader("STATIC STATES (SELECTED VS UNSELECTED)")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PixelChip(selected = true, onClick = {}, label = "SELECTED")
            PixelChip(selected = false, onClick = {}, label = "UNSELECTED")
        }

        SectionHeader("INTERACTIVE CHIP TOGGLES (CLICK TO SELECTION)")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            chipOptions.forEach { option ->
                val isSelected = interactiveSelected.contains(option)
                PixelChip(
                    selected = isSelected,
                    onClick = {
                        interactiveSelected = if (isSelected) {
                            interactiveSelected - option
                        } else {
                            interactiveSelected + option
                        }
                    },
                    label = option,
                )
            }
        }
    }
}

@Composable
private fun DoseCardShowcase() {
    val sampleMedicineWithNotes = remember {
        Medicine(
            id = 101L,
            name = "Amoxicillin",
            dosageText = "500 mg • 1 Capsule",
            notes = "Take after breakfast with full glass of water",
            colorTag = "coral",
            createdAtEpochMs = 1700000000000L,
        )
    }

    val sampleMedicineNoNotes = remember {
        Medicine(
            id = 102L,
            name = "Vitamin D3",
            dosageText = "2000 IU • 1 Tablet",
            notes = null,
            colorTag = "sun",
            createdAtEpochMs = 1700000000000L,
        )
    }

    val scheduleMorning = remember {
        DoseSchedule(id = 201L, medicineId = 101L, hour = 8, minute = 30)
    }

    val scheduleEvening = remember {
        DoseSchedule(id = 202L, medicineId = 102L, hour = 20, minute = 0)
    }

    val doseLabelFormat: (String, String) -> String = { name, dosage -> "$name • $dosage" }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader("PENDING DOSE (WITH NOTES & ACTION BUTTONS)")
        DoseCard(
            dose = TodayDose(
                medicine = sampleMedicineWithNotes,
                schedule = scheduleMorning,
                log = DoseLog(
                    id = 301L,
                    medicineId = 101L,
                    scheduleId = 201L,
                    scheduledForEpochMs = 1700000000000L,
                    status = DoseStatus.PENDING,
                ),
            ),
            doseLabel = doseLabelFormat,
            onTaken = {},
            onSkipped = {},
        )

        SectionHeader("PENDING DOSE (WITHOUT NOTES)")
        DoseCard(
            dose = TodayDose(
                medicine = sampleMedicineNoNotes,
                schedule = scheduleEvening,
                log = DoseLog(
                    id = 302L,
                    medicineId = 102L,
                    scheduleId = 202L,
                    scheduledForEpochMs = 1700000000000L,
                    status = DoseStatus.PENDING,
                ),
            ),
            doseLabel = doseLabelFormat,
            onTaken = {},
            onSkipped = {},
        )

        SectionHeader("TAKEN DOSE")
        DoseCard(
            dose = TodayDose(
                medicine = sampleMedicineWithNotes,
                schedule = scheduleMorning,
                log = DoseLog(
                    id = 303L,
                    medicineId = 101L,
                    scheduleId = 201L,
                    scheduledForEpochMs = 1700000000000L,
                    takenAtEpochMs = 1700003600000L,
                    status = DoseStatus.TAKEN,
                ),
            ),
            doseLabel = doseLabelFormat,
            onTaken = {},
            onSkipped = {},
        )

        SectionHeader("SKIPPED DOSE")
        DoseCard(
            dose = TodayDose(
                medicine = sampleMedicineNoNotes,
                schedule = scheduleEvening,
                log = DoseLog(
                    id = 304L,
                    medicineId = 102L,
                    scheduleId = 202L,
                    scheduledForEpochMs = 1700000000000L,
                    status = DoseStatus.SKIPPED,
                ),
            ),
            doseLabel = doseLabelFormat,
            onTaken = {},
            onSkipped = {},
        )
    }
}

@Composable
private fun EmptyStateShowcase() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader("WITH PRIMARY ACTION BUTTON")
        EmptyState(
            title = "No Medicines Added",
            message = "Your schedule list is currently empty. Tap below to create your first medicine reminder.",
            actionLabel = "Add Medicine",
            onAction = {},
        )

        SectionHeader("WITHOUT ACTION BUTTON")
        EmptyState(
            title = "All Doses Completed!",
            message = "Great job! You have logged all scheduled medicine doses for today.",
            actionLabel = null,
            onAction = null,
        )
    }
}

@Composable
private fun MedicineCardShowcase() {
    val entryCoral = remember {
        MedicineEntry(
            medicine = Medicine(
                id = 401L,
                name = "Amoxicillin",
                dosageText = "500 mg • 1 Capsule",
                notes = "Take after meal",
                colorTag = "coral",
                createdAtEpochMs = 1700000000000L,
            ),
            schedule = DoseSchedule(id = 501L, medicineId = 401L, hour = 8, minute = 30, daysOfWeekMask = 127),
        )
    }

    val entryLavender = remember {
        MedicineEntry(
            medicine = Medicine(
                id = 402L,
                name = "Metformin",
                dosageText = "850 mg • 1 Tablet",
                notes = null,
                colorTag = "lavender",
                createdAtEpochMs = 1700000000000L,
            ),
            schedule = DoseSchedule(id = 502L, medicineId = 402L, hour = 9, minute = 0, daysOfWeekMask = 62),
        )
    }

    val entrySun = remember {
        MedicineEntry(
            medicine = Medicine(
                id = 403L,
                name = "Vitamin D3",
                dosageText = "2000 IU • 1 Softgel",
                notes = "Weekly supplement",
                colorTag = "sun",
                createdAtEpochMs = 1700000000000L,
            ),
            schedule = DoseSchedule(id = 503L, medicineId = 403L, hour = 20, minute = 0, daysOfWeekMask = 64),
        )
    }

    val entryTealDefault = remember {
        MedicineEntry(
            medicine = Medicine(
                id = 404L,
                name = "Lisinopril",
                dosageText = "10 mg • 1 Tablet",
                notes = null,
                colorTag = null,
                createdAtEpochMs = 1700000000000L,
            ),
            schedule = DoseSchedule(id = 504L, medicineId = 404L, hour = 14, minute = 30, daysOfWeekMask = 127),
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader("CORAL COLOR TAG")
        MedicineCard(entry = entryCoral, onEdit = {}, onDelete = {})

        SectionHeader("LAVENDER COLOR TAG (WEEKDAYS)")
        MedicineCard(entry = entryLavender, onEdit = {}, onDelete = {})

        SectionHeader("SUN COLOR TAG (SUNDAY ONLY)")
        MedicineCard(entry = entrySun, onEdit = {}, onDelete = {})

        SectionHeader("DEFAULT TEAL TAG")
        MedicineCard(entry = entryTealDefault, onEdit = {}, onDelete = {})
    }
}

@Composable
private fun LazyColumnShowcase() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader("LAZY COLUMN SCAFFOLDING (HEIGHT = 200 DP)")
        val node = remember {
            SduiDs.lazyColumn(
                id = "lc_demo",
                spacing = 8,
                height = 200,
                children = (1..5).map { i ->
                    SduiDs.pixelBadge(id = "item_$i", text = "LAZY ITEM $i")
                },
            )
        }
        SduiRenderNode(node = node, onAction = {})
    }
}

@Composable
private fun LazyRowShowcase() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader("LAZY ROW SCAFFOLDING")
        val node = remember {
            SduiDs.lazyRow(
                id = "lr_demo",
                spacing = 12,
                children = (1..6).map { i ->
                    SduiDs.pixelBadge(id = "row_item_$i", text = "CHIP $i")
                },
            )
        }
        SduiRenderNode(node = node, onAction = {})
    }
}

@Composable
private fun GridShowcase() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader("NON-LAZY GRID (2 COLUMNS)")
        val node = remember {
            SduiDs.grid(
                id = "grid_demo",
                columns = 2,
                spacing = 8,
                children = (1..4).map { i ->
                    SduiDs.pixelCard(
                        id = "grid_item_$i",
                        children = listOf(SduiDs.text(id = "txt_$i", text = "Grid Cell $i")),
                    )
                },
            )
        }
        SduiRenderNode(node = node, onAction = {})
    }
}

@Composable
private fun LazyGridShowcase() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader("LAZY VERTICAL GRID (2 COLUMNS, HEIGHT = 180 DP)")
        val node = remember {
            SduiDs.lazyGrid(
                id = "lazy_grid_demo",
                columns = 2,
                spacing = 8,
                height = 180,
                children = (1..6).map { i ->
                    SduiDs.pixelCard(
                        id = "lazy_grid_item_$i",
                        children = listOf(SduiDs.text(id = "txt_$i", text = "Cell $i")),
                    )
                },
            )
        }
        SduiRenderNode(node = node, onAction = {})
    }
}

@Composable
private fun BoxShowcase() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader("BOX CONTAINER WITH PADDING & ALIGNMENT")
        val node = remember {
            SduiDs.box(
                id = "box_demo",
                padding = 16,
                alignment = SduiAlignments.CENTER,
                children = listOf(
                    SduiDs.pixelBadge(id = "badge_in_box", text = "CENTERED BOX CONTENT")
                )
            )
        }
        SduiRenderNode(node = node, onAction = {})
    }
}

@Composable
private fun DividerShowcase() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader("DEFAULT DIVIDER")
        SduiRenderNode(node = SduiDs.divider(id = "div1"), onAction = {})

        SectionHeader("PRIMARY COLORED DIVIDER")
        SduiRenderNode(
            node = SduiDs.divider(id = "div2", color = SduiColors.PRIMARY),
            onAction = {}
        )
    }
}

@Composable
private fun TextFieldShowcase() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader("OUTLINED TEXT FIELD WITH LABEL")
        val node = remember {
            SduiDs.textField(
                id = "tf_demo",
                text = "Amoxicillin 500mg",
                title = "Medicine Name",
                enabled = true
            )
        }
        SduiRenderNode(node = node, onAction = {})

        SectionHeader("DISABLED TEXT FIELD")
        val disabledNode = remember {
            SduiDs.textField(
                id = "tf_disabled",
                text = "Read only value",
                title = "Status",
                enabled = false
            )
        }
        SduiRenderNode(node = disabledNode, onAction = {})
    }
}

@Composable
private fun ColumnShowcase() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader("COLUMN WITH ARRANGEMENT & SPACING")
        val node = remember {
            SduiDs.column(
                id = "col_demo",
                spacing = 8,
                children = listOf(
                    SduiDs.text(id = "t1", text = "Top item"),
                    SduiDs.text(id = "t2", text = "Bottom item")
                )
            )
        }
        SduiRenderNode(node = node, onAction = {})
    }
}

@Composable
private fun RowShowcase() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader("ROW WITH CHILD WEIGHTS (WEIGHT 1 & WEIGHT 2)")
        val node = remember {
            SduiNode(
                type = SduiNodeTypes.ROW,
                id = "row_demo",
                spacing = 8,
                children = listOf(
                    SduiNode(
                        type = SduiNodeTypes.PIXEL_BADGE,
                        id = "w1",
                        text = "WEIGHT 1",
                        extras = mapOf(SduiExtras.WEIGHT to "1")
                    ),
                    SduiNode(
                        type = SduiNodeTypes.PIXEL_BADGE,
                        id = "w2",
                        text = "WEIGHT 2",
                        extras = mapOf(SduiExtras.WEIGHT to "2")
                    )
                )
            )
        }
        SduiRenderNode(node = node, onAction = {})
    }
}

@Composable
private fun SpacerShowcase() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader("SPACER (HEIGHT = 24 DP)")
        val node = remember {
            SduiDs.column(
                id = "spacer_demo_col",
                children = listOf(
                    SduiDs.text(id = "st1", text = "Above Spacer"),
                    SduiDs.spacer(id = "sp1", height = 24),
                    SduiDs.text(id = "st2", text = "Below Spacer")
                )
            )
        }
        SduiRenderNode(node = node, onAction = {})
    }
}

@Composable
private fun TextShowcase() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader("TYPOGRAPHY & MAX LINES TRUNCATION")
        val node = remember {
            SduiNode(
                type = SduiNodeTypes.TEXT,
                id = "txt_demo",
                text = "This is a long text line that will be truncated using maxLines extra property if it exceeds single line limit.",
                style = SduiTextStyles.BODY_MEDIUM,
                extras = mapOf(SduiExtras.MAX_LINES to "1")
            )
        }
        SduiRenderNode(node = node, onAction = {})
    }
}
