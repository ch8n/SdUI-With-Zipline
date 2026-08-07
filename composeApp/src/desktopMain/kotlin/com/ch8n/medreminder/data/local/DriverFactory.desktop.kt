package com.ch8n.medreminder.data.local

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.ch8n.medreminder.data.local.db.MedReminderDb
import java.io.File

actual class DriverFactory {
    actual fun createDriver(): SqlDriver {
        val dbFile = File(System.getProperty("java.io.tmpdir"), "MedReminder.db")
        // Check before open — JDBC may create an empty file on connect.
        val isNew = !dbFile.exists()
        return JdbcSqliteDriver("jdbc:sqlite:${dbFile.absolutePath}").also { driver ->
            if (isNew) {
                MedReminderDb.Schema.create(driver)
            }
        }
    }
}
