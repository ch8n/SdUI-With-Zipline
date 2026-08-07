package com.ch8n.medreminder.data.local

import android.content.Context
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import app.cash.sqldelight.db.SqlDriver
import com.ch8n.medreminder.data.local.db.MedReminderDb

actual class DriverFactory(
    private val context: Context,
) {
    actual fun createDriver(): SqlDriver = AndroidSqliteDriver(
        schema = MedReminderDb.Schema,
        context = context,
        name = "MedReminder.db",
    )
}
