package com.ch8n.medreminder.core.sdui

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow

interface TodaySduiUseCase {
    val tree: StateFlow<SduiNode>
    val scope: CoroutineScope

    fun start()
    fun stop()
    fun updatePayload(payload: TodayPayload)
}
