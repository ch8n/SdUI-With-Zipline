package com.ch8n.medreminder.presentation.medicines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ch8n.medreminder.core.sdui.SduiAction
import com.ch8n.medreminder.core.sdui.SduiNode
import com.ch8n.medreminder.core.sdui.SduiNodeTypes
import com.ch8n.medreminder.presentation.sdui.SduiRenderNode

@Composable
fun MedicineFormSduiContent(
    node: SduiNode,
    onAction: (SduiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    RenderFormNode(node = node, onAction = onAction, modifier = modifier)
}

@Composable
private fun RenderFormNode(
    node: SduiNode,
    onAction: (SduiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (node.type) {
        "TEXT_FIELD" -> {
            val textFieldColors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
            )
            val textFieldShape = RoundedCornerShape(4.dp)
            OutlinedTextField(
                value = node.text.orEmpty(),
                onValueChange = { newValue ->
                    node.action?.let { action ->
                        onAction(action.copy(payload = mapOf("value" to newValue)))
                    }
                },
                modifier = modifier.fillMaxWidth(),
                label = node.title?.let { titleText -> { Text(titleText) } },
                placeholder = node.description?.let { desc -> { Text(desc) } },
                singleLine = node.id != "field_notes",
                minLines = if (node.id == "field_notes") 2 else 1,
                maxLines = if (node.id == "field_notes") 3 else 1,
                keyboardOptions = if (node.id == "field_hour" || node.id == "field_minute") {
                    KeyboardOptions(keyboardType = KeyboardType.Number)
                } else {
                    KeyboardOptions.Default
                },
                shape = textFieldShape,
                colors = textFieldColors,
            )
        }

        "BOX" -> {
            Box(modifier = modifier) {
                node.children.forEach { child ->
                    RenderFormNode(child, onAction)
                }
            }
        }

        "DIVIDER" -> {
            HorizontalDivider(
                modifier = modifier.padding(vertical = (node.padding ?: 8).dp),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
            )
        }

        SduiNodeTypes.COLUMN -> {
            Column(
                modifier = modifier,
                verticalArrangement = Arrangement.spacedBy((node.spacing ?: 12).dp),
            ) {
                node.children.forEach { child ->
                    RenderFormNode(child, onAction, Modifier.fillMaxWidth())
                }
            }
        }

        SduiNodeTypes.ROW -> {
            Row(
                modifier = modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy((node.spacing ?: 8).dp),
            ) {
                node.children.forEach { child ->
                    val childModifier = when {
                        child.type == "TEXT_FIELD" && (child.id == "field_hour" || child.id == "field_minute") -> {
                            Modifier.weight(1f)
                        }
                        child.type == SduiNodeTypes.PIXEL_CARD && child.id == "time_preview" -> {
                            Modifier.weight(1.35f).padding(top = 8.dp)
                        }
                        child.type == SduiNodeTypes.PIXEL_CHIP && child.id.startsWith("day_") -> {
                            Modifier.weight(1f)
                        }
                        else -> Modifier
                    }
                    RenderFormNode(child, onAction, childModifier)
                }
            }
        }

        else -> {
            SduiRenderNode(node = node, onAction = onAction, modifier = modifier)
        }
    }
}
