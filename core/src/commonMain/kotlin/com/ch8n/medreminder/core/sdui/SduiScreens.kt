package com.ch8n.medreminder.core.sdui

object SduiScreens {

    fun buildTodayScreen(
        payload: TodayPayload,
        tip: String,
    ): SduiNode {
        val children = mutableListOf<SduiNode>()

        children.add(
            SduiDs.text(
                id = "header_date",
                text = payload.dateLabel,
                style = SduiTextStyles.HEADLINE_SMALL,
                color = SduiColors.PRIMARY,
            )
        )

        children.add(progressBlock(payload))
        children.add(tipBanner(payload, tip))

        if (payload.doses.isEmpty()) {
            children.add(
                SduiDs.emptyState(
                    id = "empty_doses",
                    title = "Your day starts here",
                    description = "Add your medicines and we’ll keep the next dose close at hand.",
                    text = "Add medicines",
                    action = SduiAction(type = SduiActions.OPEN_MEDICINES),
                )
            )
        } else {
            children.add(
                SduiDs.text(
                    id = "doses_title",
                    text = "Today's Doses",
                    style = SduiTextStyles.TITLE_LARGE,
                    color = SduiColors.PRIMARY,
                )
            )
            val doseNodes = payload.doses.map { dose -> doseCardNode(dose) }
            children.add(
                SduiDs.lazyColumn(
                    id = "doses_lazy",
                    spacing = 12,
                    height = 480,
                    children = doseNodes,
                )
            )
        }

        return SduiDs.column(id = "root_today_column", spacing = 12, children = children)
    }

    fun buildTodayLoading(): SduiNode {
        return SduiDs.column(
            id = "today_loading_root",
            spacing = 12,
            children = listOf(
                SduiDs.text(
                    id = "today_loading_text",
                    text = "Loading today's doses…",
                    style = SduiTextStyles.BODY_LARGE,
                    color = SduiColors.ON_SURFACE_MUTED,
                )
            )
        )
    }

    fun buildTodayError(message: String): SduiNode {
        return SduiDs.emptyState(
            id = "today_error_root",
            title = "Something went wrong",
            description = message,
            text = "Retry",
            action = SduiAction(type = SduiActions.REFRESH),
        )
    }

    private fun progressBlock(payload: TodayPayload): SduiNode {
        val total = payload.summary.totalCount
        val progress = if (total > 0) {
            (payload.summary.takenCount * 100) / total
        } else {
            0
        }
        return SduiDs.pixelCard(
            id = "adherence_progress",
            padding = 16,
            children = listOf(
                SduiDs.text(
                    id = "progress_title",
                    text = "TODAY'S PROGRESS",
                    style = SduiTextStyles.LABEL_MEDIUM,
                    color = SduiColors.ON_SURFACE_MUTED,
                ),
                SduiDs.spacer(id = "progress_gap_1", height = 8),
                SduiDs.pixelProgress(
                    id = "progress_bar",
                    progress = progress,
                    segments = 10,
                    color = SduiColors.PRIMARY,
                ),
                SduiDs.spacer(id = "progress_gap_2", height = 10),
                SduiDs.row(
                    id = "progress_badges",
                    spacing = 8,
                    children = listOf(
                        SduiDs.pixelBadge(
                            id = "badge_taken",
                            text = "${payload.summary.takenCount} TAKEN",
                            color = SduiColors.SUCCESS,
                        ),
                        SduiDs.pixelBadge(
                            id = "badge_pending",
                            text = "${payload.summary.pendingCount} PENDING",
                            color = SduiColors.WARNING,
                        ),
                        SduiDs.pixelBadge(
                            id = "badge_skipped",
                            text = "${payload.summary.skippedCount} SKIPPED",
                            color = SduiColors.ERROR,
                        ),
                    ),
                ),
            ),
        )
    }

    private fun tipBanner(payload: TodayPayload, tip: String): SduiNode {
        val (variantColor, symbol) = when {
            payload.summary.skippedCount > 0 -> SduiColors.WARNING to "!"
            payload.summary.pendingCount == 0 &&
                payload.summary.skippedCount == 0 &&
                payload.summary.totalCount > 0 -> SduiColors.SUCCESS to "✓"
            else -> SduiColors.PRIMARY to "💡"
        }
        return SduiDs.pixelCard(
            id = "adherence_banner",
            padding = 14,
            color = SduiColors.SURFACE_VARIANT,
            children = listOf(
                SduiDs.row(
                    id = "banner_header",
                    spacing = 12,
                    children = listOf(
                        SduiDs.pixelIconFrame(
                            id = "banner_icon",
                            symbol = symbol,
                            color = variantColor,
                        ),
                        SduiDs.text(
                            id = "banner_title",
                            text = "TIP",
                            style = SduiTextStyles.LABEL_LARGE,
                            color = variantColor,
                        ),
                    ),
                ),
                SduiDs.spacer(id = "banner_gap", height = 8),
                SduiDs.text(
                    id = "banner_body",
                    text = tip,
                    style = SduiTextStyles.BODY_MEDIUM,
                    color = SduiColors.ON_SURFACE,
                ),
            ),
        )
    }

    private fun doseCardNode(dose: DosePayload): SduiNode {
        val actions = mutableListOf<SduiNode>()
        if (dose.status == SduiDoseStatuses.PENDING) {
            actions.add(
                SduiDs.pixelButton(
                    id = "btn_taken_${dose.id}",
                    text = "TAKE DOSE",
                    variant = SduiVariants.SUCCESS,
                    action = SduiAction(type = SduiActions.MARK_TAKEN, arg = dose.id),
                )
            )
            actions.add(
                SduiDs.pixelButton(
                    id = "btn_skipped_${dose.id}",
                    text = "SKIP",
                    variant = SduiVariants.DANGER,
                    action = SduiAction(type = SduiActions.MARK_SKIPPED, arg = dose.id),
                )
            )
        }
        return SduiDs.doseCard(
            id = dose.id,
            title = dose.medicineName,
            text = dose.dosageText,
            description = dose.notes,
            status = dose.status,
            scheduledTime = dose.scheduledTime,
            children = actions,
        )
    }

    fun buildMedicinesScreen(
        medicines: List<MedicineListItemPayload>,
    ): SduiNode {
        val children = mutableListOf<SduiNode>()

        children.add(
            SduiDs.row(
                id = "header_medicines",
                spacing = 12,
                children = listOf(
                    SduiDs.text(
                        id = "header_title",
                        text = "Your medicines",
                        style = SduiTextStyles.HEADLINE_SMALL,
                        color = SduiColors.PRIMARY,
                    ),
                    SduiDs.pixelBadge(
                        id = "header_count",
                        text = "${medicines.size} ITEMS",
                        color = SduiColors.PRIMARY,
                    ),
                ),
            )
        )

        if (medicines.isEmpty()) {
            children.add(
                SduiDs.emptyState(
                    id = "empty_medicines",
                    title = "No medicines yet",
                    description = "Set up your first daily reminder in less than a minute.",
                    text = "Add medicine",
                    action = SduiAction(type = SduiActions.OPEN_ADD_MEDICINE),
                )
            )
        } else {
            val medicineNodes = medicines.map { medicine ->
                SduiDs.medicineCard(
                    id = medicine.id,
                    title = medicine.name,
                    text = medicine.dosageText,
                    colorTag = medicine.colorTag,
                    scheduleLabel = medicine.scheduleLabel,
                    description = medicine.notes,
                    children = listOf(
                        SduiDs.pixelButton(
                            id = "btn_edit_${medicine.id}",
                            text = "EDIT",
                            variant = SduiVariants.SECONDARY,
                            action = SduiAction(type = SduiActions.EDIT_MEDICINE, arg = medicine.id),
                        ),
                        SduiDs.pixelButton(
                            id = "btn_delete_${medicine.id}",
                            text = "DELETE",
                            variant = SduiVariants.DANGER,
                            action = SduiAction(type = SduiActions.DELETE_MEDICINE, arg = medicine.id),
                        ),
                    ),
                )
            }
            children.add(
                SduiDs.lazyColumn(
                    id = "medicines_lazy",
                    spacing = 12,
                    height = 500,
                    children = medicineNodes,
                )
            )
        }

        return SduiDs.column(id = "root_medicines_column", spacing = 12, children = children)
    }

    fun buildSystemCatalogScreen(
        items: List<SystemCatalogItemPayload>,
    ): SduiNode {
        // Root LAZY_COLUMN (no fixed height): host fills remaining space above bottom nav
        // and scrolls only the list — avoids nested scroll + fixed 600dp overflow under the bar.
        val header = SduiDs.column(
            id = "header_system",
            spacing = 4,
            children = listOf(
                SduiDs.text(
                    id = "system_title",
                    text = "DESIGN SYSTEM",
                    style = SduiTextStyles.HEADLINE_SMALL,
                    color = SduiColors.PRIMARY,
                ),
                SduiDs.text(
                    id = "system_subtitle",
                    text = "Soft Retro-Minimal / Pixel components",
                    style = SduiTextStyles.BODY_MEDIUM,
                    color = SduiColors.ON_SURFACE_MUTED,
                ),
                SduiDs.spacer(id = "header_gap", height = 12),
            ),
        )

        val catalogNodes = items.map { item ->
            SduiDs.pixelCard(
                id = "card_${item.id}",
                padding = 14,
                children = listOf(
                    SduiDs.row(
                        id = "row_header_${item.id}",
                        spacing = 8,
                        children = listOf(
                            SduiDs.text(
                                id = "title_${item.id}",
                                text = item.name,
                                style = SduiTextStyles.TITLE_LARGE,
                            ),
                            SduiDs.pixelBadge(
                                id = "cat_${item.id}",
                                text = item.category,
                                color = SduiColors.PRIMARY,
                            ),
                        ),
                    ),
                    SduiDs.spacer(id = "gap_desc_${item.id}", height = 4),
                    SduiDs.text(
                        id = "desc_${item.id}",
                        text = item.description,
                        style = SduiTextStyles.BODY_MEDIUM,
                        color = SduiColors.ON_SURFACE_MUTED,
                    ),
                    SduiDs.spacer(id = "gap_btn_${item.id}", height = 8),
                    SduiDs.pixelButton(
                        id = "btn_open_${item.id}",
                        text = "VIEW COMPONENT",
                        variant = SduiVariants.PRIMARY,
                        action = SduiAction(type = SduiActions.OPEN_COMPONENT, arg = item.id),
                    ),
                ),
            )
        }

        return SduiDs.lazyColumn(
            id = "root_system_lazy",
            spacing = 12,
            height = null,
            children = listOf(header) + catalogNodes,
        )
    }
}
