package com.ch8n.medreminder.server.sdui

import com.ch8n.medreminder.core.sdui.SduiAction
import com.ch8n.medreminder.core.sdui.SduiActions
import com.ch8n.medreminder.core.sdui.SduiAlignments
import com.ch8n.medreminder.core.sdui.SduiColors
import com.ch8n.medreminder.core.sdui.SduiDoseStatuses
import com.ch8n.medreminder.core.sdui.SduiIcons
import com.ch8n.medreminder.core.sdui.SduiNode
import com.ch8n.medreminder.core.sdui.SduiNodeTypes
import com.ch8n.medreminder.core.sdui.SduiTextStyles
import com.ch8n.medreminder.core.sdui.SduiVariants
import com.ch8n.medreminder.core.sdui.TodayPayload
import com.ch8n.medreminder.core.sdui.TodaySduiService
import com.ch8n.medreminder.server.MedicineRules

class TodaySduiGuest(
    private val rules: MedicineRules = MedicineRules()
) : TodaySduiService {

    override fun renderTodayScreen(payload: TodayPayload): SduiNode {
        val children = mutableListOf<SduiNode>()

        // 1. Date Header
        children.add(
            SduiNode(
                type = SduiNodeTypes.TEXT,
                id = "header_date",
                text = payload.dateLabel,
                style = SduiTextStyles.HEADLINE_SMALL,
                color = SduiColors.PRIMARY
            )
        )

        // 2. Today Adherence Progress Card (Compound)
        val calculatedProgress = if (payload.summary.totalCount > 0) {
            (payload.summary.takenCount * 100) / payload.summary.totalCount
        } else 0

        children.add(
            SduiNode(
                type = SduiNodeTypes.PROGRESS_CARD,
                id = "adherence_progress",
                title = "TODAY'S PROGRESS",
                takenCount = payload.summary.takenCount,
                pendingCount = payload.summary.pendingCount,
                skippedCount = payload.summary.skippedCount,
                totalCount = payload.summary.totalCount,
                progress = calculatedProgress,
                segments = 10
            )
        )

        // 3. Banner with Adherence Tip (Compound)
        val tip = rules.adherenceTip(
            takenCount = payload.summary.takenCount,
            pendingCount = payload.summary.pendingCount,
            skippedCount = payload.summary.skippedCount
        )

        val (bannerVariant, bannerIcon) = when {
            payload.summary.skippedCount > 0 -> SduiVariants.WARNING to SduiIcons.ALERT
            payload.summary.pendingCount == 0 && payload.summary.skippedCount == 0 && payload.summary.totalCount > 0 ->
                SduiVariants.SUCCESS to SduiIcons.CHECK
            else -> SduiVariants.INFO to SduiIcons.LIGHTBULB
        }

        children.add(
            SduiNode(
                type = SduiNodeTypes.BANNER,
                id = "adherence_banner",
                title = "TIP // ",
                description = tip,
                icon = bannerIcon,
                variant = bannerVariant
            )
        )

        // 4. Dose List or Empty State
        if (payload.doses.isEmpty()) {
            children.add(
                SduiNode(
                    type = SduiNodeTypes.EMPTY_STATE,
                    id = "empty_doses",
                    title = "Your day starts here",
                    description = "Add your medicines and we’ll keep the next dose close at hand.",
                    action = SduiAction(type = SduiActions.OPEN_MEDICINES)
                )
            )
        } else {
            children.add(
                SduiNode(
                    type = SduiNodeTypes.TEXT,
                    id = "doses_title",
                    text = "Today's Doses",
                    style = SduiTextStyles.TITLE_LARGE,
                    color = SduiColors.PRIMARY
                )
            )

            for (dose in payload.doses) {
                val buttonChildren = mutableListOf<SduiNode>()
                if (dose.status == SduiDoseStatuses.PENDING) {
                    buttonChildren.add(
                        SduiNode(
                            type = SduiNodeTypes.PIXEL_BUTTON,
                            id = "btn_taken_${dose.id}",
                            text = "TAKE DOSE",
                            variant = SduiVariants.SUCCESS,
                            enabled = true,
                            action = SduiAction(
                                type = SduiActions.MARK_TAKEN,
                                arg = dose.id
                            )
                        )
                    )
                    buttonChildren.add(
                        SduiNode(
                            type = SduiNodeTypes.PIXEL_BUTTON,
                            id = "btn_skipped_${dose.id}",
                            text = "SKIP",
                            variant = SduiVariants.DANGER,
                            enabled = true,
                            action = SduiAction(
                                type = SduiActions.MARK_SKIPPED,
                                arg = dose.id
                            )
                        )
                    )
                }

                children.add(
                    SduiNode(
                        type = SduiNodeTypes.DOSE_CARD,
                        id = "dose_card_${dose.id}",
                        doseId = dose.id,
                        medicineName = dose.medicineName,
                        dosageLabel = dose.dosageText,
                        scheduledTime = dose.scheduledTime,
                        status = dose.status,
                        notes = dose.notes,
                        children = buttonChildren
                    )
                )
            }
        }

        return SduiNode(
            type = SduiNodeTypes.COLUMN,
            id = "root_column",
            alignment = SduiAlignments.START,
            spacing = 12,
            children = children
        )
    }
}

