package com.ch8n.medreminder.core.sdui

object SduiNodeTypes {
    // Layout primitives
    const val COLUMN = "COLUMN"
    const val ROW = "ROW"
    const val SPACER = "SPACER"

    // Design System Primitives
    const val PIXEL_CARD = "PIXEL_CARD"
    const val PIXEL_BADGE = "PIXEL_BADGE"
    const val PIXEL_PROGRESS = "PIXEL_PROGRESS"
    const val PIXEL_BUTTON = "PIXEL_BUTTON"
    const val PIXEL_ICON_FRAME = "PIXEL_ICON_FRAME"
    const val PIXEL_CHIP = "PIXEL_CHIP"
    const val TEXT = "TEXT"
    const val BUTTON = "BUTTON" // Generic alias for PIXEL_BUTTON

    // Domain Compounds
    const val DOSE_CARD = "DOSE_CARD"
    const val EMPTY_STATE = "EMPTY_STATE"
    const val PROGRESS_CARD = "PROGRESS_CARD"
    const val BANNER = "BANNER"
}

object SduiTextStyles {
    // Theme-aligned typography roles
    const val DISPLAY_SMALL = "DISPLAY_SMALL"
    const val HEADLINE_SMALL = "HEADLINE_SMALL"
    const val TITLE_LARGE = "TITLE_LARGE"
    const val BODY_LARGE = "BODY_LARGE"
    const val BODY_MEDIUM = "BODY_MEDIUM"
    const val LABEL_LARGE = "LABEL_LARGE"
    const val LABEL_MEDIUM = "LABEL_MEDIUM"
    const val LABEL_SMALL = "LABEL_SMALL"

    // Backward-compatibility aliases
    const val HEADER_1 = HEADLINE_SMALL
    const val HEADER_2 = TITLE_LARGE
    const val BODY = BODY_MEDIUM
    const val CAPTION = LABEL_SMALL
    const val OVERLINE = LABEL_MEDIUM
}

object SduiColors {
    // Semantic design tokens aligned to Theme.kt
    const val PRIMARY = "PRIMARY"
    const val ON_PRIMARY = "ON_PRIMARY"
    const val SECONDARY = "SECONDARY"
    const val ON_SURFACE = "ON_SURFACE"
    const val ON_SURFACE_MUTED = "ON_SURFACE_MUTED"
    const val SUCCESS = "SUCCESS" // TakenColor (0xFF278F59)
    const val WARNING = "WARNING" // PendingColor (0xFFD97706)
    const val ERROR = "ERROR"     // SkippedColor (0xFFDC2626)
    const val DANGER = ERROR      // Alias for ERROR/Skipped
    const val SURFACE = "SURFACE"
    const val SURFACE_VARIANT = "SURFACE_VARIANT"
    const val ACCENT = PRIMARY   // Backward-compatibility alias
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
}

