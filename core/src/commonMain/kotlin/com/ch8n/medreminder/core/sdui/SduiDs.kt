package com.ch8n.medreminder.core.sdui

/**
 * Thin factories so guest trees read like design-system composition.
 * All return [SduiNode] with the correct [SduiNodeTypes] discriminator.
 */
object SduiDs {

    fun column(
        id: String,
        spacing: Int = 12,
        alignment: String = SduiAlignments.START,
        children: List<SduiNode>,
    ) = SduiNode(
        type = SduiNodeTypes.COLUMN,
        id = id,
        spacing = spacing,
        alignment = alignment,
        children = children,
    )

    fun row(
        id: String,
        spacing: Int = 8,
        alignment: String = SduiAlignments.CENTER,
        children: List<SduiNode>,
    ) = SduiNode(
        type = SduiNodeTypes.ROW,
        id = id,
        spacing = spacing,
        alignment = alignment,
        children = children,
    )

    fun lazyColumn(
        id: String,
        spacing: Int = 12,
        height: Int? = null,
        children: List<SduiNode>,
    ) = SduiNode(
        type = SduiNodeTypes.LAZY_COLUMN,
        id = id,
        spacing = spacing,
        height = height,
        children = children,
    )

    fun lazyRow(
        id: String,
        spacing: Int = 8,
        height: Int? = null,
        children: List<SduiNode>,
    ) = SduiNode(
        type = SduiNodeTypes.LAZY_ROW,
        id = id,
        spacing = spacing,
        height = height,
        children = children,
    )

    fun grid(
        id: String,
        columns: Int = 2,
        spacing: Int = 8,
        children: List<SduiNode>,
    ) = SduiNode(
        type = SduiNodeTypes.GRID,
        id = id,
        spacing = spacing,
        children = children,
        extras = mapOf(SduiExtras.COLUMNS to columns.toString()),
    )

    fun lazyGrid(
        id: String,
        columns: Int = 2,
        spacing: Int = 8,
        height: Int? = null,
        children: List<SduiNode>,
    ) = SduiNode(
        type = SduiNodeTypes.LAZY_GRID,
        id = id,
        spacing = spacing,
        height = height,
        children = children,
        extras = mapOf(SduiExtras.COLUMNS to columns.toString()),
    )

    fun spacer(id: String, height: Int? = null, width: Int? = null) = SduiNode(
        type = SduiNodeTypes.SPACER,
        id = id,
        height = height,
        width = width,
    )

    fun text(
        id: String,
        text: String,
        style: String = SduiTextStyles.BODY_MEDIUM,
        color: String? = null,
    ) = SduiNode(
        type = SduiNodeTypes.TEXT,
        id = id,
        text = text,
        style = style,
        color = color,
    )

    fun box(
        id: String,
        children: List<SduiNode>,
        padding: Int? = null,
        alignment: String? = null,
    ) = SduiNode(
        type = SduiNodeTypes.BOX,
        id = id,
        padding = padding,
        alignment = alignment,
        children = children,
    )

    fun divider(
        id: String,
        color: String? = null,
    ) = SduiNode(
        type = SduiNodeTypes.DIVIDER,
        id = id,
        color = color,
    )

    fun textField(
        id: String,
        text: String,
        title: String? = null,
        enabled: Boolean = true,
        action: SduiAction? = null,
    ) = SduiNode(
        type = SduiNodeTypes.TEXT_FIELD,
        id = id,
        text = text,
        title = title,
        enabled = enabled,
        action = action,
    )

    fun pixelCard(
        id: String,
        padding: Int = 16,
        borderWidth: Int = 2,
        color: String? = null,
        children: List<SduiNode>,
    ) = SduiNode(
        type = SduiNodeTypes.PIXEL_CARD,
        id = id,
        padding = padding,
        borderWidth = borderWidth,
        color = color,
        children = children,
    )

    fun pixelBadge(id: String, text: String, color: String = SduiColors.PRIMARY) = SduiNode(
        type = SduiNodeTypes.PIXEL_BADGE,
        id = id,
        text = text,
        color = color,
    )

    fun pixelProgress(
        id: String,
        progress: Int,
        segments: Int = 10,
        color: String = SduiColors.PRIMARY,
    ) = SduiNode(
        type = SduiNodeTypes.PIXEL_PROGRESS,
        id = id,
        progress = progress,
        segments = segments,
        color = color,
    )

    fun pixelButton(
        id: String,
        text: String,
        action: SduiAction,
        variant: String = SduiVariants.PRIMARY,
        enabled: Boolean = true,
    ) = SduiNode(
        type = SduiNodeTypes.PIXEL_BUTTON,
        id = id,
        text = text,
        variant = variant,
        enabled = enabled,
        action = action,
    )

    fun pixelIconFrame(
        id: String,
        symbol: String,
        color: String? = null,
    ) = SduiNode(
        type = SduiNodeTypes.PIXEL_ICON_FRAME,
        id = id,
        symbol = symbol,
        color = color,
    )

    fun pixelChip(
        id: String,
        text: String,
        selected: Boolean = false,
        action: SduiAction? = null,
    ) = SduiNode(
        type = SduiNodeTypes.PIXEL_CHIP,
        id = id,
        text = text,
        selected = selected,
        action = action,
    )

    fun doseCard(
        id: String,
        title: String,
        text: String,
        status: String,
        scheduledTime: String,
        description: String? = null,
        children: List<SduiNode> = emptyList(),
    ) = SduiNode(
        type = SduiNodeTypes.DOSE_CARD,
        id = id,
        title = title,
        text = text,
        description = description,
        status = status,
        children = children,
        extras = mapOf(SduiExtras.SCHEDULED_TIME to scheduledTime),
    )

    fun emptyState(
        id: String,
        title: String,
        description: String,
        action: SduiAction? = null,
        text: String? = null,
    ) = SduiNode(
        type = SduiNodeTypes.EMPTY_STATE,
        id = id,
        title = title,
        description = description,
        text = text,
        action = action,
    )

    fun medicineCard(
        id: String,
        title: String,
        text: String,
        symbol: String? = null,
        description: String? = null,
        colorTag: String? = null,
        scheduleLabel: String? = null,
        children: List<SduiNode> = emptyList(),
    ) = SduiNode(
        type = SduiNodeTypes.MEDICINE_CARD,
        id = id,
        title = title,
        text = text,
        symbol = symbol ?: title.take(1).uppercase(),
        description = description,
        children = children,
        extras = buildMap {
            colorTag?.let { put(SduiExtras.COLOR_TAG, it) }
            scheduleLabel?.let { put(SduiExtras.SCHEDULE_LABEL, it) }
        },
    )
}
