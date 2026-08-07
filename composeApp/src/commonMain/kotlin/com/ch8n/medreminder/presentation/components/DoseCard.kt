package com.ch8n.medreminder.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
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
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formatTime(dose.schedule.hour, dose.schedule.minute),
                    style = androidx.compose.material3.MaterialTheme.typography.displaySmall,
                    color = statusColor,
                )
                Spacer(Modifier.width(12.dp))
                StatusPill(status = dose.status, color = statusColor)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = doseLabel(dose.medicine.name, dose.medicine.dosageText),
                style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
            )
            dose.medicine.notes?.takeIf { it.isNotBlank() }?.let { notes ->
                Text(
                    text = notes,
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f),
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            if (dose.status == DoseStatus.PENDING) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PressAnimatedButton(
                        label = "Take dose",
                        onClick = onTaken,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedButton(
                        onClick = onSkipped,
                        modifier = Modifier.weight(0.64f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SkippedColor),
                    ) {
                        Text("Skip")
                    }
                }
            }
        }
    }
}

@Composable
private fun PressAnimatedButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "button-press-scale",
    )
    Button(
        onClick = onClick,
        modifier = modifier.scale(scale),
        interactionSource = interactionSource,
    ) {
        AnimatedContent(
            targetState = label,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "button-label",
        ) { text -> Text(text) }
    }
}

@Composable
private fun StatusPill(status: DoseStatus, color: Color) {
    Text(
        text = status.name.lowercase().replaceFirstChar { it.uppercase() },
        color = color,
        style = androidx.compose.material3.MaterialTheme.typography.labelLarge,
        modifier = Modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 6.dp),
    )
}

fun formatTime(hour: Int, minute: Int): String =
    "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"
