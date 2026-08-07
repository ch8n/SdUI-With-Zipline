package com.ch8n.medreminder.server

import app.cash.zipline.Zipline
import com.ch8n.medreminder.core.MedicineRulesService

private val zipline by lazy { Zipline.get() }

@OptIn(ExperimentalJsExport::class)
@JsExport
fun main() {
    val service = MedicineRules()
    zipline.bind<MedicineRulesService>(
        name = "MedicineRulesService",
        instance = service,
    )
}
