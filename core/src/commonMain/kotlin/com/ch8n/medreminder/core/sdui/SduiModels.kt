package com.ch8n.medreminder.core.sdui

import kotlinx.serialization.Serializable

@Serializable
data class SduiNode(
    val type: String,
    val id: String,
    val text: String? = null,
    val title: String? = null,
    val description: String? = null,
    val style: String? = null,
    val color: String? = null,
    val icon: String? = null,
    val variant: String? = null,
    val alignment: String? = null,
    val spacing: Int? = null,
    val height: Int? = null,
    val width: Int? = null,
    val doseId: String? = null,
    val medicineName: String? = null,
    val dosageLabel: String? = null,
    val scheduledTime: String? = null,
    val status: String? = null,
    val enabled: Boolean? = null,
    val action: SduiAction? = null,
    val children: List<SduiNode> = emptyList(),
    val extras: Map<String, String> = emptyMap(),
    val notes: String? = null,
    val progress: Int? = null,
    val segments: Int? = null,
    val selected: Boolean? = null,
    val symbol: String? = null,
    val padding: Int? = null,
    val borderWidth: Int? = null,
    val takenCount: Int? = null,
    val pendingCount: Int? = null,
    val skippedCount: Int? = null,
    val totalCount: Int? = null,
)

@Serializable
data class SduiAction(
    val type: String,
    val arg: String? = null,
    val payload: Map<String, String> = emptyMap(),
)

@Serializable
data class TodayPayload(
    val dateLabel: String,
    val summary: AdherenceSummaryPayload,
    val doses: List<DosePayload>,
)

@Serializable
data class AdherenceSummaryPayload(
    val totalCount: Int,
    val takenCount: Int,
    val pendingCount: Int,
    val skippedCount: Int,
)

@Serializable
data class DosePayload(
    val id: String,
    val medicineId: String,
    val medicineName: String,
    val dosageText: String,
    val scheduledTime: String,
    val status: String,
    val notes: String? = null,
)

