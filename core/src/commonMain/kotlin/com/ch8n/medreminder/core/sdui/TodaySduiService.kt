package com.ch8n.medreminder.core.sdui

import app.cash.zipline.ZiplineService

interface TodaySduiService : ZiplineService {
    fun renderTodayScreen(payload: TodayPayload): SduiNode
}
