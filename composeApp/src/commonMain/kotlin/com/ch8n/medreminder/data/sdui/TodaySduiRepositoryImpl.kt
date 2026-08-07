package com.ch8n.medreminder.data.sdui

import com.ch8n.medreminder.core.sdui.SduiNode
import com.ch8n.medreminder.core.sdui.TodayPayload
import com.ch8n.medreminder.domain.repository.TodaySduiRepository
import kotlinx.coroutines.flow.StateFlow

class TodaySduiRepositoryImpl(
    private val localUseCase: LocalTodaySduiUseCase,
) : TodaySduiRepository {

    override val tree: StateFlow<SduiNode> = localUseCase.tree

    override fun update(payload: TodayPayload, tip: String) {
        localUseCase.updateTip(tip)
        localUseCase.updatePayload(payload)
    }

    override fun start() {
        localUseCase.start()
    }

    override fun stop() {
        localUseCase.stop()
    }
}
