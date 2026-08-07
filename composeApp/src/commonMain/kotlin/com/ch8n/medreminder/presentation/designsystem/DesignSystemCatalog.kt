package com.ch8n.medreminder.presentation.designsystem

data class DesignSystemComponentItem(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
)

object DesignSystemCatalog {
    val items = listOf(
        DesignSystemComponentItem(
            id = "pixel_card",
            name = "PixelCard",
            category = "Containers",
            description = "Bordered surface container with configurable background, border width, and padding."
        ),
        DesignSystemComponentItem(
            id = "pixel_badge",
            name = "PixelBadge",
            category = "Indicators",
            description = "Monospace uppercase tag badge for status and semantic highlights."
        ),
        DesignSystemComponentItem(
            id = "pixel_progress",
            name = "PixelProgressBar",
            category = "Indicators",
            description = "Segmented progress indicator bar with custom segment count and fill level."
        ),
        DesignSystemComponentItem(
            id = "pixel_button",
            name = "PixelButton",
            category = "Input",
            description = "Tactile retro button with spring press elevation animation and active/disabled states."
        ),
        DesignSystemComponentItem(
            id = "pixel_icon_frame",
            name = "PixelIconFrame",
            category = "Icons",
            description = "Square bordered symbol or letter frame for medicine avatars and status icons."
        ),
        DesignSystemComponentItem(
            id = "pixel_chip",
            name = "PixelChip",
            category = "Input",
            description = "Selectable toggle chip with distinct surface and border highlights."
        ),
        DesignSystemComponentItem(
            id = "dose_card",
            name = "DoseCard",
            category = "Cards",
            description = "Scheduled dose item card supporting Pending (with Take/Skip actions), Taken, and Skipped states."
        ),
        DesignSystemComponentItem(
            id = "empty_state",
            name = "EmptyState",
            category = "Feedback",
            description = "Illustrative empty placeholder state with optional primary action button."
        ),
        DesignSystemComponentItem(
            id = "medicine_card",
            name = "MedicineCard",
            category = "Cards",
            description = "Medicine listing item showing dosage schedule, color tag avatar, and edit/delete actions."
        ),
    )

    fun getById(id: String): DesignSystemComponentItem? = items.find { it.id == id }
}
