package com.ch8n.medreminder.data.local

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.ch8n.medreminder.data.local.db.MedReminderDb

actual class DriverFactory {
    actual fun createDriver(): SqlDriver = NativeSqliteDriver(
        schema = MedReminderDb.Schema,
        name = "MedReminder.db",
    )
}
