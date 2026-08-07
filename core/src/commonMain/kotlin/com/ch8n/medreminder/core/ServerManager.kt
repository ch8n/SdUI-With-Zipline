package com.ch8n.medreminder.core

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow

typealias DoseLabelFormatter = (medicineName: String, dosageText: String) -> String

interface ServerManager {

    val data: MutableStateFlow<String>
    val doseLabel: MutableStateFlow<DoseLabelFormatter>

    val scope: CoroutineScope

    fun start()

    fun updateAdherence(takenCount: Int, pendingCount: Int, skippedCount: Int)

    fun stop()
}
