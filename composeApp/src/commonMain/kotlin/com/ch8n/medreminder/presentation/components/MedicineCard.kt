package com.ch8n.medreminder.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ch8n.medreminder.domain.model.MedicineEntry

@Composable
fun MedicineCard(
    entry: MedicineEntry,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PixelCard(
        modifier = modifier.fillMaxWidth(),
        backgroundColor = MaterialTheme.colorScheme.surface,
        borderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
        borderWidth = 1.5.dp,
        contentPadding = 14.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PixelIconFrame(
                symbol = entry.medicine.name.take(1).uppercase(),
                containerColor = tagColor(entry.medicine.colorTag),
                contentColor = Color.White,
                borderColor = MaterialTheme.colorScheme.onSurface,
                size = 46.dp,
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(entry.medicine.name, style = MaterialTheme.typography.titleLarge)
                Text(
                    entry.medicine.dosageText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.AccessTime,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "${com.ch8n.medreminder.presentation.medicines.formatDaysOfWeekMask(entry.schedule.daysOfWeekMask)} AT ${formatTime(entry.schedule.hour, entry.schedule.minute)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 5.dp),
                    )
                }
            }
            Surface(
                onClick = onEdit,
                shape = RoundedCornerShape(4.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)),
                modifier = Modifier.padding(end = 4.dp),
            ) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = "Edit ${entry.medicine.name}",
                    modifier = Modifier.padding(8.dp).size(16.dp),
                )
            }
            Surface(
                onClick = onDelete,
                shape = RoundedCornerShape(4.dp),
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete ${entry.medicine.name}",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(8.dp).size(16.dp),
                )
            }
        }
    }
}

private fun tagColor(tag: String?): Color = when (tag) {
    "coral" -> Color(0xFFE58D83)
    "lavender" -> Color(0xFF9C8ED7)
    "sun" -> Color(0xFFE5B44E)
    else -> Color(0xFF0E7C7B)
}
