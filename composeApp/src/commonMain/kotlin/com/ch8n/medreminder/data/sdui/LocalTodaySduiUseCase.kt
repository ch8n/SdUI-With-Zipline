package com.ch8n.medreminder.data.sdui

import com.ch8n.medreminder.core.sdui.AdherenceSummaryPayload
import com.ch8n.medreminder.core.sdui.SduiNode
import com.ch8n.medreminder.core.sdui.SduiScreens
import com.ch8n.medreminder.core.sdui.TodayPayload
import com.ch8n.medreminder.core.sdui.TodaySduiUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LocalTodaySduiUseCase : TodaySduiUseCase {
    override val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private var lastPayload: TodayPayload? = null
    private var currentTip: String = "Add a medicine to start your routine."

    private val initialPayload = TodayPayload(
        dateLabel = "Today",
        summary = AdherenceSummaryPayload(0, 0, 0, 0),
        doses = emptyList(),
    )

    private val _tree = MutableStateFlow(
        SduiScreens.buildTodayScreen(initialPayload, currentTip)
    )
    override val tree: StateFlow<SduiNode> = _tree.asStateFlow()

    override fun start() {}
    override fun stop() {}

    override fun updatePayload(payload: TodayPayload) {
        lastPayload = payload
        _tree.value = SduiScreens.buildTodayScreen(payload, currentTip)
    }

    fun updateTip(tip: String) {
        currentTip = tip
        val payload = lastPayload ?: initialPayload
        _tree.value = SduiScreens.buildTodayScreen(payload, tip)
    }
}
