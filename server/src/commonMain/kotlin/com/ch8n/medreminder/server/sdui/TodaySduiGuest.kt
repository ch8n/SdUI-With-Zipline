package com.ch8n.medreminder.server.sdui

import com.ch8n.medreminder.core.sdui.SduiNode
import com.ch8n.medreminder.core.sdui.SduiScreens
import com.ch8n.medreminder.core.sdui.TodayPayload
import com.ch8n.medreminder.core.sdui.TodaySduiService
import com.ch8n.medreminder.server.MedicineRules

/**
 * Maps domain [TodayPayload] → design-system [SduiNode] tree.
 * Uses shared [SduiScreens.buildTodayScreen] so guest + host stay one source of truth.
 */
class TodaySduiGuest(
    private val rules: MedicineRules = MedicineRules()
) : TodaySduiService {

    override fun renderTodayScreen(payload: TodayPayload): SduiNode {
        val tip = rules.adherenceTip(
            takenCount = payload.summary.takenCount,
            pendingCount = payload.summary.pendingCount,
            skippedCount = payload.summary.skippedCount,
        )
        return SduiScreens.buildTodayScreen(payload, tip)
    }
}
