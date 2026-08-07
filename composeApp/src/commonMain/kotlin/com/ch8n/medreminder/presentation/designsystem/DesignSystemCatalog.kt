package com.ch8n.medreminder.presentation.designsystem

/**
 * Host design-system catalog. Showcase ids + SDUI [sduiType] are 1:1 with
 * `SduiNodeTypes` visual nodes so presentation schema = these components.
 */
data class DesignSystemComponentItem(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    /** `SduiNode.type` value when driven by Zipline SDUI (null for layout-only docs). */
    val sduiType: String? = null,
)

object DesignSystemCatalog {
    val items = listOf(
        DesignSystemComponentItem(
            id = "pixel_card",
            name = "PixelCard",
            category = "Containers",
            description = "Bordered surface container with configurable background, border width, and padding. Compose screens by nesting children inside.",
            sduiType = "PIXEL_CARD",
        ),
        DesignSystemComponentItem(
            id = "pixel_badge",
            name = "PixelBadge",
            category = "Indicators",
            description = "Monospace uppercase tag badge for status and semantic highlights.",
            sduiType = "PIXEL_BADGE",
        ),
        DesignSystemComponentItem(
            id = "pixel_progress",
            name = "PixelProgressBar",
            category = "Indicators",
            description = "Segmented progress indicator bar with custom segment count and fill level.",
            sduiType = "PIXEL_PROGRESS",
        ),
        DesignSystemComponentItem(
            id = "pixel_button",
            name = "PixelButton",
            category = "Input",
            description = "Tactile retro button with spring press elevation animation and active/disabled states.",
            sduiType = "PIXEL_BUTTON",
        ),
        DesignSystemComponentItem(
            id = "pixel_icon_frame",
            name = "PixelIconFrame",
            category = "Icons",
            description = "Square bordered symbol or letter frame for medicine avatars and status icons.",
            sduiType = "PIXEL_ICON_FRAME",
        ),
        DesignSystemComponentItem(
            id = "pixel_chip",
            name = "PixelChip",
            category = "Input",
            description = "Selectable toggle chip with distinct surface and border highlights.",
            sduiType = "PIXEL_CHIP",
        ),
        DesignSystemComponentItem(
            id = "dose_card",
            name = "DoseCard",
            category = "Cards",
            description = "Scheduled dose item card: title/text/status + optional PIXEL_BUTTON children for Take/Skip.",
            sduiType = "DOSE_CARD",
        ),
        DesignSystemComponentItem(
            id = "empty_state",
            name = "EmptyState",
            category = "Feedback",
            description = "Illustrative empty placeholder state with optional primary action button.",
            sduiType = "EMPTY_STATE",
        ),
        DesignSystemComponentItem(
            id = "medicine_card",
            name = "MedicineCard",
            category = "Cards",
            description = "Medicine listing item: symbol, title, dosage text, optional schedule label and action children.",
            sduiType = "MEDICINE_CARD",
        ),
        DesignSystemComponentItem(
            id = "lazy_column",
            name = "LazyColumn",
            category = "Layout",
            description = "Scrollable vertical list container with item reuse and configurable item spacing.",
            sduiType = "LAZY_COLUMN",
        ),
        DesignSystemComponentItem(
            id = "lazy_row",
            name = "LazyRow",
            category = "Layout",
            description = "Scrollable horizontal list container with item reuse and configurable spacing.",
            sduiType = "LAZY_ROW",
        ),
        DesignSystemComponentItem(
            id = "grid",
            name = "Grid",
            category = "Layout",
            description = "Non-lazy column of rows chunked by column count with equal cell weighting.",
            sduiType = "GRID",
        ),
        DesignSystemComponentItem(
            id = "lazy_grid",
            name = "LazyVerticalGrid",
            category = "Layout",
            description = "Scrollable multi-column vertical grid container with fixed column count.",
            sduiType = "LAZY_GRID",
        ),
        DesignSystemComponentItem(
            id = "box",
            name = "Box",
            category = "Layout",
            description = "Freeform stacking container supporting alignment and padding.",
            sduiType = "BOX",
        ),
        DesignSystemComponentItem(
            id = "divider",
            name = "Divider",
            category = "Layout",
            description = "Horizontal separator line with optional custom color tint.",
            sduiType = "DIVIDER",
        ),
        DesignSystemComponentItem(
            id = "text_field",
            name = "TextField",
            category = "Input",
            description = "Outlined text input primitive supporting label title, enabled state, and action emissions.",
            sduiType = "TEXT_FIELD",
        ),
        DesignSystemComponentItem(
            id = "column",
            name = "Column",
            category = "Layout",
            description = "Vertical stack layout with configurable item spacing, padding, and arrangement.",
            sduiType = "COLUMN",
        ),
        DesignSystemComponentItem(
            id = "row",
            name = "Row",
            category = "Layout",
            description = "Horizontal stack layout with configurable item spacing, padding, weight, and arrangement.",
            sduiType = "ROW",
        ),
        DesignSystemComponentItem(
            id = "spacer",
            name = "Spacer",
            category = "Layout",
            description = "Fixed width or height blank layout element for custom spacing.",
            sduiType = "SPACER",
        ),
        DesignSystemComponentItem(
            id = "text",
            name = "Text",
            category = "Primitives",
            description = "Typography element supporting style tokens, color tokens, and maxLines formatting.",
            sduiType = "TEXT",
        ),
    )

    fun getById(id: String): DesignSystemComponentItem? = items.find { it.id == id }
}
