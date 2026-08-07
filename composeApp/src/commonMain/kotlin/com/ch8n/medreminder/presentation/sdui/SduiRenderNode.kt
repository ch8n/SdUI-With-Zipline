package com.ch8n.medreminder.presentation.sdui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as lazyGridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ch8n.medreminder.core.sdui.SduiAction
import com.ch8n.medreminder.core.sdui.SduiAlignments
import com.ch8n.medreminder.core.sdui.SduiArrangements
import com.ch8n.medreminder.core.sdui.SduiColors
import com.ch8n.medreminder.core.sdui.SduiDoseStatuses
import com.ch8n.medreminder.core.sdui.SduiExtras
import com.ch8n.medreminder.core.sdui.SduiNode
import com.ch8n.medreminder.core.sdui.SduiNodeTypes
import com.ch8n.medreminder.core.sdui.SduiTextStyles
import com.ch8n.medreminder.core.sdui.SduiVariants
import com.ch8n.medreminder.presentation.components.EmptyState
import com.ch8n.medreminder.presentation.components.PixelBadge
import com.ch8n.medreminder.presentation.components.PixelButton
import com.ch8n.medreminder.presentation.components.PixelCard
import com.ch8n.medreminder.presentation.components.PixelChip
import com.ch8n.medreminder.presentation.components.PixelIconFrame
import com.ch8n.medreminder.presentation.components.PixelProgressBar
import com.ch8n.medreminder.presentation.theme.PendingColor
import com.ch8n.medreminder.presentation.theme.SkippedColor
import com.ch8n.medreminder.presentation.theme.TakenColor

/**
 * Host design-system catalog renderer.
 * Maps [SduiNode] types → Pixel* / layout only — no domain models.
 */
@Composable
fun SduiRenderNode(
    node: SduiNode,
    onAction: (SduiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (node.type) {
        SduiNodeTypes.COLUMN -> {
            // Do not force fillMaxWidth — nested COLUMN inside ROW must size to content.
            // Callers pass Modifier.fillMaxWidth() on the root SduiRenderNode when needed.
            val colModifier = modifier
                .then(if (node.padding != null) Modifier.padding(node.padding!!.dp) else Modifier)
            val arrangement = node.extras[SduiExtras.ARRANGEMENT].toVerticalArrangement(node.spacing ?: 0)
            Column(
                modifier = colModifier,
                verticalArrangement = arrangement,
                horizontalAlignment = node.alignment.toHorizontalAlignment(),
            ) {
                node.children.forEach { child ->
                    val childWeight = child.extras[SduiExtras.WEIGHT]?.toFloatOrNull()
                    val childModifier = if (childWeight != null && childWeight > 0f) {
                        Modifier.fillMaxWidth().weight(childWeight)
                    } else {
                        Modifier.fillMaxWidth()
                    }
                    SduiRenderNode(child, onAction, childModifier)
                }
            }
        }

        SduiNodeTypes.ROW -> {
            val rowModifier = modifier
                .then(if (node.padding != null) Modifier.padding(node.padding!!.dp) else Modifier)
                .fillMaxWidth()
            val arrangement = node.extras[SduiExtras.ARRANGEMENT].toHorizontalArrangement(node.spacing ?: 0)
            Row(
                modifier = rowModifier,
                horizontalArrangement = arrangement,
                verticalAlignment = node.alignment.toVerticalAlignment(),
            ) {
                node.children.forEach { child ->
                    val childWeight = child.extras[SduiExtras.WEIGHT]?.toFloatOrNull()
                    val childModifier = if (childWeight != null && childWeight > 0f) {
                        Modifier.weight(childWeight)
                    } else {
                        Modifier
                    }
                    SduiRenderNode(child, onAction, childModifier)
                }
            }
        }

        SduiNodeTypes.BOX -> {
            val boxModifier = modifier
                .then(if (node.padding != null) Modifier.padding(node.padding!!.dp) else Modifier)
            Box(
                modifier = boxModifier,
                contentAlignment = node.alignment.toBoxAlignment(),
            ) {
                node.children.forEach { child ->
                    SduiRenderNode(child, onAction)
                }
            }
        }

        SduiNodeTypes.DIVIDER -> {
            HorizontalDivider(
                modifier = modifier,
                color = node.color.toColor(default = MaterialTheme.colorScheme.outlineVariant),
            )
        }

        SduiNodeTypes.TEXT_FIELD -> {
            var textValue by remember(node.text) { mutableStateOf(node.text.orEmpty()) }
            OutlinedTextField(
                value = textValue,
                onValueChange = { newText ->
                    textValue = newText
                    node.action?.let { action ->
                        onAction(action.copy(arg = newText))
                    }
                },
                label = node.title?.takeIf { it.isNotBlank() }?.let { { Text(it) } },
                enabled = node.enabled ?: true,
                modifier = modifier.fillMaxWidth(),
                singleLine = true,
            )
        }

        /**
         * [SduiNodeTypes.LAZY_COLUMN] renders a scrollable vertical list.
         * Modifier uses fillMaxWidth(); if [SduiNode.height] is specified, applies height(dp).
         * Vertical lazy layout without explicit height uses fillMaxWidth only (does not force fillMaxHeight
         * to avoid collapsing to 0 or infinite height crashes inside unbounded parent containers).
         */
        SduiNodeTypes.LAZY_COLUMN -> {
            val listModifier = node.lazyListModifier(modifier)
            // Extra bottom content padding so the last item can scroll fully into view
            // (hosts already reserve space above bottom nav; this is list-end breathing room).
            val contentPadding = if (node.height == null) {
                PaddingValues(bottom = 8.dp)
            } else {
                PaddingValues(0.dp)
            }
            LazyColumn(
                modifier = listModifier,
                contentPadding = contentPadding,
                verticalArrangement = Arrangement.spacedBy((node.spacing ?: 12).dp),
                horizontalAlignment = node.alignment.toHorizontalAlignment(),
            ) {
                items(
                    count = node.children.size,
                    key = { i -> node.children[i].lazyItemKey(parentId = node.id, index = i) },
                ) { i ->
                    SduiRenderNode(node.children[i], onAction, Modifier.fillMaxWidth())
                }
            }
        }

        /**
         * [SduiNodeTypes.LAZY_ROW] renders a scrollable horizontal list.
         * Modifier uses fillMaxWidth(); if [SduiNode.height] is specified, applies height(dp).
         */
        SduiNodeTypes.LAZY_ROW -> {
            val listModifier = node.lazyListModifier(modifier)
            LazyRow(
                modifier = listModifier,
                horizontalArrangement = Arrangement.spacedBy((node.spacing ?: 8).dp),
                verticalAlignment = node.alignment.toVerticalAlignment(),
            ) {
                items(
                    count = node.children.size,
                    key = { i -> node.children[i].lazyItemKey(parentId = node.id, index = i) },
                ) { i ->
                    SduiRenderNode(node.children[i], onAction)
                }
            }
        }

        /**
         * [SduiNodeTypes.GRID] renders a non-lazy Column of Rows chunked by column count.
         * Parses columns count from [SduiExtras.COLUMNS] (default 2, min 1).
         * Each cell gets Modifier.weight(1f) for equal width distribution across columns.
         */
        SduiNodeTypes.GRID -> {
            val columns = node.gridColumns()
            val spacing = (node.spacing ?: 8).dp
            Column(
                modifier = node.lazyListModifier(modifier),
                verticalArrangement = Arrangement.spacedBy(spacing),
            ) {
                node.children.chunked(columns).forEach { rowChildren ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing),
                        verticalAlignment = node.alignment.toVerticalAlignment(),
                    ) {
                        rowChildren.forEach { child ->
                            SduiRenderNode(child, onAction, Modifier.weight(1f))
                        }
                        // Pad incomplete last row so cells stay equal width.
                        if (rowChildren.size < columns) {
                            repeat(columns - rowChildren.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        /**
         * [SduiNodeTypes.LAZY_GRID] renders a LazyVerticalGrid with fixed columns.
         * Parses columns count from [SduiExtras.COLUMNS] (default 2, min 1).
         * Modifier uses fillMaxWidth(); if [SduiNode.height] is specified, applies height(dp).
         */
        SduiNodeTypes.LAZY_GRID -> {
            val columns = node.gridColumns()
            val spacing = (node.spacing ?: 8).dp
            val indexed = node.children.mapIndexed { index, child -> index to child }
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                modifier = node.lazyListModifier(modifier),
                verticalArrangement = Arrangement.spacedBy(spacing),
                horizontalArrangement = Arrangement.spacedBy(spacing),
            ) {
                lazyGridItems(
                    items = indexed,
                    key = { (index, child) -> child.lazyItemKey(parentId = node.id, index = index) },
                ) { (_, child) ->
                    SduiRenderNode(child, onAction, Modifier.fillMaxWidth())
                }
            }
        }

        SduiNodeTypes.SPACER -> {
            Spacer(
                modifier
                    .then(if (node.height != null) Modifier.height(node.height!!.dp) else Modifier)
                    .then(if (node.width != null) Modifier.width(node.width!!.dp) else Modifier),
            )
        }

        SduiNodeTypes.TEXT -> {
            val maxLines = node.extras[SduiExtras.MAX_LINES]?.toIntOrNull() ?: Int.MAX_VALUE
            Text(
                text = node.text.orEmpty(),
                style = node.style.toTextStyle(),
                color = node.color.toColor(default = Color.Unspecified),
                maxLines = maxLines,
                overflow = if (maxLines != Int.MAX_VALUE) TextOverflow.Ellipsis else TextOverflow.Clip,
                modifier = modifier,
            )
        }

        SduiNodeTypes.PIXEL_CARD -> {
            PixelCard(
                modifier = modifier.fillMaxWidth(),
                backgroundColor = node.color?.toColor() ?: MaterialTheme.colorScheme.surface,
                borderWidth = (node.borderWidth ?: 2).dp,
                contentPadding = (node.padding ?: 16).dp,
            ) {
                node.children.forEach { child ->
                    SduiRenderNode(child, onAction)
                }
            }
        }

        SduiNodeTypes.PIXEL_BADGE -> {
            val c = node.color.toColor()
            PixelBadge(
                text = node.text.orEmpty(),
                color = c,
                borderColor = c,
                modifier = modifier,
            )
        }

        SduiNodeTypes.PIXEL_PROGRESS -> {
            val p = ((node.progress ?: 0).coerceIn(0, 100)) / 100f
            PixelProgressBar(
                progress = p,
                segments = node.segments ?: 10,
                color = node.color.toColor(default = MaterialTheme.colorScheme.primary),
                modifier = modifier.fillMaxWidth(),
            )
        }

        SduiNodeTypes.PIXEL_BUTTON -> {
            val (container, content) = node.variant.toButtonColors()
            PixelButton(
                onClick = { node.action?.let(onAction) },
                enabled = node.enabled ?: true,
                containerColor = container,
                contentColor = content,
                modifier = modifier,
            ) {
                Text(
                    text = node.text.orEmpty().uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }

        SduiNodeTypes.PIXEL_ICON_FRAME -> {
            PixelIconFrame(
                symbol = node.symbol ?: node.text.orEmpty().ifEmpty { "?" },
                containerColor = (node.color?.toColor() ?: MaterialTheme.colorScheme.primary)
                    .copy(alpha = 0.15f),
                contentColor = node.color.toColor(default = MaterialTheme.colorScheme.primary),
                modifier = modifier,
            )
        }

        SduiNodeTypes.PIXEL_CHIP -> {
            PixelChip(
                selected = node.selected ?: false,
                onClick = { node.action?.let(onAction) },
                label = node.text.orEmpty(),
                modifier = modifier,
            )
        }

        SduiNodeTypes.DOSE_CARD -> DoseCardNode(node, onAction, modifier)
        SduiNodeTypes.EMPTY_STATE -> {
            EmptyState(
                title = node.title.orEmpty(),
                message = node.description.orEmpty(),
                actionLabel = node.text ?: if (node.action != null) "Continue" else null,
                onAction = node.action?.let { action -> { onAction(action) } },
                modifier = modifier,
            )
        }

        SduiNodeTypes.MEDICINE_CARD -> MedicineCardNode(node, onAction, modifier)

        else -> {
            Spacer(Modifier.height(0.dp))
        }
    }
}

@Composable
private fun DoseCardNode(
    node: SduiNode,
    onAction: (SduiAction) -> Unit,
    modifier: Modifier,
) {
    val statusColor = when (node.status) {
        SduiDoseStatuses.TAKEN -> TakenColor
        SduiDoseStatuses.SKIPPED -> SkippedColor
        else -> PendingColor
    }
    val time = node.extras[SduiExtras.SCHEDULED_TIME].orEmpty()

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
            Text(
                text = time.ifEmpty { "—" },
                style = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = (-1).sp,
                ),
                color = statusColor,
            )
            PixelBadge(
                text = node.status ?: SduiDoseStatuses.PENDING,
                color = statusColor,
                borderColor = statusColor,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = node.title.orEmpty(),
            style = MaterialTheme.typography.titleLarge,
        )
        if (!node.text.isNullOrBlank()) {
            Text(
                text = node.text.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f),
            )
        }
        node.description?.takeIf { it.isNotBlank() }?.let { notes ->
            Spacer(Modifier.height(4.dp))
            Text(
                text = notes,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
            )
        }
        if (node.children.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                node.children.forEach { child ->
                    SduiRenderNode(child, onAction)
                }
            }
        }
    }
}

@Composable
private fun MedicineCardNode(
    node: SduiNode,
    onAction: (SduiAction) -> Unit,
    modifier: Modifier,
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
            val tagColor = node.color?.toColor()
                ?: node.extras[SduiExtras.COLOR_TAG]?.let { token ->
                    // Allow semantic tokens; unknown tags fall back to primary container.
                    token.toColor(default = MaterialTheme.colorScheme.primaryContainer)
                }
                ?: MaterialTheme.colorScheme.primaryContainer
            PixelIconFrame(
                symbol = node.symbol ?: node.title.orEmpty().take(1).ifEmpty { "M" },
                containerColor = tagColor,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                size = 46.dp,
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(node.title.orEmpty(), style = MaterialTheme.typography.titleLarge)
                if (!node.text.isNullOrBlank()) {
                    Text(
                        node.text.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f),
                    )
                }
                node.extras[SduiExtras.SCHEDULE_LABEL]?.let { schedule ->
                    Text(
                        schedule,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                    )
                }
            }
            if (node.children.isNotEmpty()) {
                Row {
                    node.children.forEach { child ->
                        SduiRenderNode(child, onAction)
                    }
                }
            }
        }
    }
}

@Composable
private fun String?.toColor(default: Color = Color.Unspecified): Color =
    when (this) {
        SduiColors.PRIMARY, SduiColors.ACCENT -> MaterialTheme.colorScheme.primary
        SduiColors.ON_PRIMARY -> MaterialTheme.colorScheme.onPrimary
        SduiColors.SECONDARY -> MaterialTheme.colorScheme.secondary
        SduiColors.ON_SURFACE -> MaterialTheme.colorScheme.onSurface
        SduiColors.ON_SURFACE_MUTED -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f)
        SduiColors.SUCCESS -> TakenColor
        SduiColors.WARNING -> PendingColor
        SduiColors.ERROR, SduiColors.DANGER -> SkippedColor
        SduiColors.SURFACE -> MaterialTheme.colorScheme.surface
        SduiColors.SURFACE_VARIANT -> MaterialTheme.colorScheme.surfaceVariant
        null -> default
        else -> default
    }

@Composable
private fun String?.toTextStyle() = when (this) {
    SduiTextStyles.DISPLAY_SMALL -> MaterialTheme.typography.displaySmall
    SduiTextStyles.HEADLINE_SMALL, SduiTextStyles.HEADER_1 -> MaterialTheme.typography.headlineSmall
    SduiTextStyles.TITLE_LARGE, SduiTextStyles.HEADER_2 -> MaterialTheme.typography.titleLarge
    SduiTextStyles.BODY_LARGE -> MaterialTheme.typography.bodyLarge
    SduiTextStyles.BODY_MEDIUM, SduiTextStyles.BODY -> MaterialTheme.typography.bodyMedium
    SduiTextStyles.LABEL_LARGE -> MaterialTheme.typography.labelLarge
    SduiTextStyles.LABEL_MEDIUM, SduiTextStyles.OVERLINE -> MaterialTheme.typography.labelMedium
    SduiTextStyles.LABEL_SMALL, SduiTextStyles.CAPTION -> MaterialTheme.typography.labelSmall
    else -> MaterialTheme.typography.bodyMedium
}

@Composable
private fun String?.toButtonColors(): Pair<Color, Color> {
    val scheme = MaterialTheme.colorScheme
    return when (this) {
        SduiVariants.SUCCESS -> TakenColor to Color.White
        SduiVariants.DANGER -> SkippedColor to Color.White
        SduiVariants.WARNING -> PendingColor to Color.White
        SduiVariants.SECONDARY -> scheme.secondary to scheme.onSecondary
        SduiVariants.OUTLINED, SduiVariants.TEXT -> scheme.surface to scheme.onSurface
        else -> scheme.primary to scheme.onPrimary
    }
}

private fun String?.toBoxAlignment(): Alignment = when (this) {
    SduiAlignments.START -> Alignment.TopStart
    SduiAlignments.CENTER -> Alignment.Center
    SduiAlignments.END -> Alignment.TopEnd
    else -> Alignment.TopStart
}

private fun String?.toHorizontalArrangement(spacing: Int): Arrangement.Horizontal = when (this) {
    SduiArrangements.SPACE_BETWEEN -> Arrangement.SpaceBetween
    SduiArrangements.SPACE_EVENLY -> Arrangement.SpaceEvenly
    SduiArrangements.SPACE_AROUND -> Arrangement.SpaceAround
    SduiAlignments.START -> Arrangement.Start
    SduiAlignments.CENTER -> Arrangement.Center
    SduiAlignments.END -> Arrangement.End
    else -> Arrangement.spacedBy(spacing.dp)
}

private fun String?.toVerticalArrangement(spacing: Int): Arrangement.Vertical = when (this) {
    SduiArrangements.SPACE_BETWEEN -> Arrangement.SpaceBetween
    SduiArrangements.SPACE_EVENLY -> Arrangement.SpaceEvenly
    SduiArrangements.SPACE_AROUND -> Arrangement.SpaceAround
    SduiAlignments.START -> Arrangement.Top
    SduiAlignments.CENTER -> Arrangement.Center
    SduiAlignments.END -> Arrangement.Bottom
    else -> Arrangement.spacedBy(spacing.dp)
}

private fun String?.toHorizontalAlignment() = when (this) {
    SduiAlignments.CENTER -> Alignment.CenterHorizontally
    SduiAlignments.END -> Alignment.End
    else -> Alignment.Start
}

private fun String?.toVerticalAlignment() = when (this) {
    SduiAlignments.START -> Alignment.Top
    SduiAlignments.END -> Alignment.Bottom
    else -> Alignment.CenterVertically
}

/** fillMaxWidth + optional fixed height (prefer explicit height for Lazy* inside scroll parents). */
private fun SduiNode.lazyListModifier(base: Modifier): Modifier {
    // Explicit height wins (nested lazy inside scroll). Otherwise fill the parent
    // (SduiTreeHost passes fillMaxSize for lazy roots so lists stay above bottom nav).
    return if (height != null) {
        base.fillMaxWidth().height(height!!.dp)
    } else {
        base.fillMaxSize()
    }
}

private fun SduiNode.gridColumns(): Int =
    (extras[SduiExtras.COLUMNS]?.toIntOrNull() ?: 2).coerceAtLeast(1)

private fun SduiNode.lazyItemKey(parentId: String, index: Int): String =
    id.takeIf { it.isNotBlank() } ?: "${parentId}_$index"

