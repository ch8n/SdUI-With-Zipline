package com.ch8n.medreminder.core.sdui

object SduiFormScreens {
    const val UPDATE_FIELD = "form_update_field"  // arg = field name, payload map value=
    const val TOGGLE_DAY = "form_toggle_day"    // arg = bit index
    const val SET_COLOR = "form_set_color"      // arg = tag
    const val SAVE_FORM = "form_save"

    fun buildMedicineForm(
        isEditing: Boolean,
        name: String,
        dosage: String,
        notes: String,
        hour: String,
        minute: String,
        daysMask: Int,
        colorTag: String,
        error: String? = null,
        isSaving: Boolean = false,
    ): SduiNode {
        val days = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")
        val colorTags = listOf("mint", "coral", "lavender", "sun")

        val children = mutableListOf<SduiNode>()

        // 1. Details Section
        children.add(
            SduiDs.text(
                id = "details_header",
                text = "DETAILS //",
                style = SduiTextStyles.LABEL_MEDIUM,
                color = SduiColors.PRIMARY,
            )
        )
        children.add(
            SduiNode(
                type = "TEXT_FIELD",
                id = "field_name",
                title = "Name",
                text = name,
                description = "e.g. Vitamin D3",
                action = SduiAction(
                    type = UPDATE_FIELD,
                    arg = "name",
                    payload = mapOf("value" to name),
                ),
            )
        )
        children.add(
            SduiNode(
                type = "TEXT_FIELD",
                id = "field_dosage",
                title = "Dosage",
                text = dosage,
                description = "e.g. 1000 IU",
                action = SduiAction(
                    type = UPDATE_FIELD,
                    arg = "dosageText",
                    payload = mapOf("value" to dosage),
                ),
            )
        )
        children.add(
            SduiNode(
                type = "TEXT_FIELD",
                id = "field_notes",
                title = "Notes (optional)",
                text = notes,
                description = "Take with water",
                action = SduiAction(
                    type = UPDATE_FIELD,
                    arg = "notes",
                    payload = mapOf("value" to notes),
                ),
            )
        )

        // 2. Reminder Time Section
        children.add(
            SduiDs.text(
                id = "time_header",
                text = "REMINDER TIME //",
                style = SduiTextStyles.LABEL_MEDIUM,
                color = SduiColors.PRIMARY,
            )
        )
        val formattedTime = formatTimeText(hour, minute)
        children.add(
            SduiDs.row(
                id = "time_row",
                spacing = 12,
                children = listOf(
                    SduiNode(
                        type = "TEXT_FIELD",
                        id = "field_hour",
                        title = "Hour (00-23)",
                        text = hour,
                        action = SduiAction(
                            type = UPDATE_FIELD,
                            arg = "hour",
                            payload = mapOf("value" to hour),
                        ),
                    ),
                    SduiNode(
                        type = "TEXT_FIELD",
                        id = "field_minute",
                        title = "Minute (00-59)",
                        text = minute,
                        action = SduiAction(
                            type = UPDATE_FIELD,
                            arg = "minute",
                            payload = mapOf("value" to minute),
                        ),
                    ),
                    SduiDs.pixelCard(
                        id = "time_preview",
                        color = SduiColors.SURFACE_VARIANT,
                        children = listOf(
                            SduiDs.text(
                                id = "preview_label",
                                text = "PREVIEW",
                                style = SduiTextStyles.LABEL_SMALL,
                            ),
                            SduiDs.text(
                                id = "preview_value",
                                text = formattedTime,
                                style = SduiTextStyles.TITLE_LARGE,
                                color = SduiColors.PRIMARY,
                            ),
                        ),
                    ),
                ),
            )
        )

        // 3. Schedule Days Section
        children.add(
            SduiDs.text(
                id = "days_header",
                text = "SCHEDULE DAYS //",
                style = SduiTextStyles.LABEL_MEDIUM,
                color = SduiColors.PRIMARY,
            )
        )
        val dayChips = days.mapIndexed { index, dayName ->
            val dayBit = 1 shl index
            val isSelected = (daysMask and dayBit) != 0
            SduiDs.pixelChip(
                id = "day_$index",
                text = dayName,
                selected = isSelected,
                action = SduiAction(
                    type = TOGGLE_DAY,
                    arg = index.toString(),
                ),
            )
        }
        children.add(
            SduiDs.column(
                id = "days_container",
                spacing = 8,
                children = listOf(
                    SduiDs.row(
                        id = "days_row",
                        spacing = 4,
                        children = dayChips,
                    ),
                    SduiDs.pixelBadge(
                        id = "days_summary",
                        text = formatDaysMask(daysMask),
                        color = SduiColors.PRIMARY,
                    ),
                ),
            )
        )

        // 4. Color Tag Section
        children.add(
            SduiDs.text(
                id = "color_header",
                text = "COLOR TAG //",
                style = SduiTextStyles.LABEL_MEDIUM,
                color = SduiColors.PRIMARY,
            )
        )
        val colorChips = colorTags.map { tag ->
            SduiDs.pixelChip(
                id = "color_$tag",
                text = tag.uppercase(),
                selected = (colorTag == tag),
                action = SduiAction(
                    type = SET_COLOR,
                    arg = tag,
                ),
            )
        }
        children.add(
            SduiDs.row(
                id = "color_row",
                spacing = 12,
                children = colorChips,
            )
        )

        // 5. Error message (if any)
        if (!error.isNullOrBlank()) {
            children.add(
                SduiDs.text(
                    id = "form_error",
                    text = error,
                    style = SduiTextStyles.LABEL_SMALL,
                    color = SduiColors.ERROR,
                )
            )
        }

        // 6. Save Button
        children.add(
            SduiDs.pixelButton(
                id = "save_button",
                text = if (isEditing) "SAVE CHANGES" else "SAVE MEDICINE",
                action = SduiAction(type = SAVE_FORM),
                enabled = !isSaving,
            )
        )

        return SduiDs.column(
            id = "medicine_form_root",
            spacing = 14,
            children = children,
        )
    }

    private fun formatTimeText(hourStr: String, minuteStr: String): String {
        val h = hourStr.toIntOrNull() ?: 0
        val m = minuteStr.toIntOrNull() ?: 0
        val period = if (h >= 12) "PM" else "AM"
        val h12 = when {
            h == 0 -> 12
            h > 12 -> h - 12
            else -> h
        }
        return "${h12.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')} $period"
    }

    private fun formatDaysMask(mask: Int): String {
        return when (mask) {
            127 -> "REPEATS EVERY DAY"
            31 -> "REPEATS WEEKDAYS (MON–FRI)"
            96 -> "REPEATS WEEKENDS (SAT–SUN)"
            else -> {
                val names = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")
                val selected = names.filterIndexed { index, _ -> (mask and (1 shl index)) != 0 }
                if (selected.isEmpty()) "NO DAYS SELECTED"
                else "REPEATS ON ${selected.joinToString(", ")}"
            }
        }
    }
}
