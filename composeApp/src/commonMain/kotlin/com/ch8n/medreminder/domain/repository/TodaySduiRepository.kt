package com.ch8n.medreminder.domain.repository

import com.ch8n.medreminder.core.sdui.SduiNode
import com.ch8n.medreminder.core.sdui.TodayPayload
import kotlinx.coroutines.flow.StateFlow

interface TodaySduiRepository {
    val tree: StateFlow<SduiNode>
    fun update(payload: TodayPayload, tip: String)
    fun start() {}
    fun stop() {}
}
