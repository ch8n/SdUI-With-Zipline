package com.ch8n.medreminder.core.sdui

import kotlinx.serialization.Serializable

/**
 * Zipline-safe design-system node.
 *
 * Props are the **union of design-system component APIs** (flat for QuickJS).
 * Each [type] only reads the fields listed in DESIGN-SDUI.md prop matrix.
 * Domain payloads never appear here — guest maps [TodayPayload] → tree of these nodes.
 */
@Serializable
data class SduiNode(
    val type: String,
    val id: String,
    // Content
    val text: String? = null,
    val title: String? = null,
    val description: String? = null,
    val symbol: String? = null,
    val status: String? = null,
    // Tokens
    val style: String? = null,
    val color: String? = null,
    val icon: String? = null,
    val variant: String? = null,
    // Layout
    val alignment: String? = null,
    val spacing: Int? = null,
    val height: Int? = null,
    val width: Int? = null,
    val padding: Int? = null,
    val borderWidth: Int? = null,
    // Indicators / input
    val progress: Int? = null,
    val segments: Int? = null,
    val selected: Boolean? = null,
    val enabled: Boolean? = null,
    // Interaction + tree
    val action: SduiAction? = null,
    val children: List<SduiNode> = emptyList(),
    /** Escape hatch for rare component props (scheduledTime, colorTag, …). */
    val extras: Map<String, String> = emptyMap(),
)

@Serializable
data class SduiAction(
    val type: String,
    val arg: String? = null,
    val payload: Map<String, String> = emptyMap(),
)

/** Host → guest domain snapshot (not presentation schema). */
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

@Serializable
data class MedicineListItemPayload(
    val id: String,
    val name: String,
    val dosageText: String,
    val colorTag: String? = null,
    val scheduleLabel: String? = null,
    val notes: String? = null,
)

@Serializable
data class SystemCatalogItemPayload(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val sduiType: String? = null,
)

