package com.ch8n.medreminder.core.sdui

/**
 * Closed presentation catalog.
 *
 * Visual types mirror [DesignSystemCatalog] / host Pixel* + compound components.
 * Layout scaffolding is allowed so guest can compose **screens** from DS nodes.
 * Domain-shaped mega-types (PROGRESS_CARD, BANNER, …) are not catalog entries —
 * compose them from PIXEL_* + TEXT in the guest.
 */
object SduiNodeTypes {
    // Layout scaffolding
    const val COLUMN = "COLUMN"
    const val ROW = "ROW"
    const val SPACER = "SPACER"
    const val TEXT = "TEXT"
    const val BOX = "BOX"
    const val DIVIDER = "DIVIDER"
    const val LAZY_COLUMN = "LAZY_COLUMN"
    const val LAZY_ROW = "LAZY_ROW"
    const val GRID = "GRID"
    const val LAZY_GRID = "LAZY_GRID"

    // Design-system primitives (Layer A) — host Pixel*
    const val PIXEL_CARD = "PIXEL_CARD"
    const val PIXEL_BADGE = "PIXEL_BADGE"
    const val PIXEL_PROGRESS = "PIXEL_PROGRESS"
    const val PIXEL_BUTTON = "PIXEL_BUTTON"
    const val PIXEL_ICON_FRAME = "PIXEL_ICON_FRAME"
    const val PIXEL_CHIP = "PIXEL_CHIP"
    const val TEXT_FIELD = "TEXT_FIELD"

    // Design-system compounds (Layer B) — host catalog cards / feedback
    const val DOSE_CARD = "DOSE_CARD"
    const val EMPTY_STATE = "EMPTY_STATE"
    const val MEDICINE_CARD = "MEDICINE_CARD"
}

object SduiTextStyles {
    const val DISPLAY_SMALL = "DISPLAY_SMALL"
    const val HEADLINE_SMALL = "HEADLINE_SMALL"
    const val TITLE_LARGE = "TITLE_LARGE"
    const val BODY_LARGE = "BODY_LARGE"
    const val BODY_MEDIUM = "BODY_MEDIUM"
    const val LABEL_LARGE = "LABEL_LARGE"
    const val LABEL_MEDIUM = "LABEL_MEDIUM"
    const val LABEL_SMALL = "LABEL_SMALL"

    // Aliases
    const val HEADER_1 = HEADLINE_SMALL
    const val HEADER_2 = TITLE_LARGE
    const val BODY = BODY_MEDIUM
    const val CAPTION = LABEL_SMALL
    const val OVERLINE = LABEL_MEDIUM
}

object SduiColors {
    const val PRIMARY = "PRIMARY"
    const val ON_PRIMARY = "ON_PRIMARY"
    const val SECONDARY = "SECONDARY"
    const val ON_SURFACE = "ON_SURFACE"
    const val ON_SURFACE_MUTED = "ON_SURFACE_MUTED"
    const val SUCCESS = "SUCCESS"
    const val WARNING = "WARNING"
    const val ERROR = "ERROR"
    const val DANGER = ERROR
    const val SURFACE = "SURFACE"
    const val SURFACE_VARIANT = "SURFACE_VARIANT"
    const val ACCENT = PRIMARY
}

object SduiVariants {
    const val PRIMARY = "PRIMARY"
    const val SECONDARY = "SECONDARY"
    const val SUCCESS = "SUCCESS"
    const val DANGER = "DANGER"
    const val WARNING = "WARNING"
    const val INFO = "INFO"
    const val OUTLINED = "OUTLINED"
    const val TEXT = "TEXT"
}

object SduiIcons {
    const val INFO = "INFO"
    const val CHECK = "CHECK"
    const val LIGHTBULB = "LIGHTBULB"
    const val ALERT = "ALERT"
}

object SduiAlignments {
    const val START = "START"
    const val CENTER = "CENTER"
    const val END = "END"
}

object SduiArrangements {
    const val SPACE_BETWEEN = "SPACE_BETWEEN"
    const val SPACE_EVENLY = "SPACE_EVENLY"
    const val SPACE_AROUND = "SPACE_AROUND"
    const val START = "START"
    const val CENTER = "CENTER"
    const val END = "END"
}

object SduiDoseStatuses {
    const val PENDING = "PENDING"
    const val TAKEN = "TAKEN"
    const val SKIPPED = "SKIPPED"
}

object SduiActions {
    const val MARK_TAKEN = "mark_taken"
    const val MARK_SKIPPED = "mark_skipped"
    const val OPEN_MEDICINES = "open_medicines"
    const val REFRESH = "refresh"
    const val EDIT_MEDICINE = "edit_medicine"
    const val DELETE_MEDICINE = "delete_medicine"
    const val OPEN_ADD_MEDICINE = "open_add_medicine"
    const val OPEN_COMPONENT = "open_component"
}

/** Optional extras keys for catalog components. */
object SduiExtras {
    const val SCHEDULED_TIME = "scheduledTime"
    const val COLOR_TAG = "colorTag"
    const val SCHEDULE_LABEL = "scheduleLabel"
    const val COLUMNS = "columns"
    const val WEIGHT = "weight"
    const val ARRANGEMENT = "arrangement"
    const val MAX_LINES = "maxLines"
}
