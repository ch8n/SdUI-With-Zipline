package com.ch8n.medreminder.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ch8n.medreminder.domain.model.DoseStatus
import com.ch8n.medreminder.domain.model.TodayDose
import com.ch8n.medreminder.presentation.theme.PendingColor
import com.ch8n.medreminder.presentation.theme.SkippedColor
import com.ch8n.medreminder.presentation.theme.TakenColor

@Composable
fun DoseCard(
    dose: TodayDose,
    doseLabel: (String, String) -> String,
    onTaken: () -> Unit,
    onSkipped: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val statusColor by animateColorAsState(
        targetValue = when (dose.status) {
            DoseStatus.TAKEN -> TakenColor
            DoseStatus.SKIPPED -> SkippedColor
            DoseStatus.PENDING -> PendingColor
        },
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "dose-status-color",
    )
    PixelCard(
        modifier = modifier.fillMaxWidth(),
        backgroundColor = MaterialTheme.colorScheme.surface,
        borderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
        borderWidth = 1.5.dp,
        contentPadding = 18.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formatTime(dose.schedule.hour, dose.schedule.minute),
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = (-1).sp,
                    ),
                    color = statusColor,
                )
            }
            PixelBadge(
                text = dose.status.name,
                color = statusColor,
                borderColor = statusColor,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = doseLabel(dose.medicine.name, dose.medicine.dosageText),
            style = MaterialTheme.typography.titleLarge,
        )
        dose.medicine.notes?.takeIf { it.isNotBlank() }?.let { notes ->
            Text(
                text = notes,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        if (dose.status == DoseStatus.PENDING) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PixelButton(
                    onClick = onTaken,
                    modifier = Modifier.weight(1f),
                    containerColor = TakenColor,
                    contentColor = Color.White,
                    borderColor = MaterialTheme.colorScheme.onSurface,
                ) {
                    Text("TAKE DOSE", style = MaterialTheme.typography.labelSmall)
                }
                PixelButton(
                    onClick = onSkipped,
                    modifier = Modifier.weight(0.64f),
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = SkippedColor,
                    borderColor = SkippedColor,
                ) {
                    Text("SKIP", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

fun formatTime(hour: Int, minute: Int): String =
    "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"
