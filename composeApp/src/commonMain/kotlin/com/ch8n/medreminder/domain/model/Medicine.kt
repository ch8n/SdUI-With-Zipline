package com.ch8n.medreminder.domain.model

data class Medicine(
    val id: Long = 0L,
    val name: String,
    val dosageText: String,
    val notes: String? = null,
    val colorTag: String? = null,
    val createdAtEpochMs: Long,
)
