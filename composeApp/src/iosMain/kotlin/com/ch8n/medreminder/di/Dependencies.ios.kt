package com.ch8n.medreminder.di

import com.ch8n.medreminder.core.IOSServerManager
import com.ch8n.medreminder.core.ServerManager
import com.ch8n.medreminder.data.local.DriverFactory
import app.cash.sqldelight.db.SqlDriver
import kotlinx.coroutines.MainScope
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module
    get() = module {
        single<SqlDriver> { DriverFactory().createDriver() }
        single<ServerManager> {
            IOSServerManager(
                manifestUrl = "http://localhost:8080/manifest.zipline.json",
                scope = MainScope()
            )
        }
    }
