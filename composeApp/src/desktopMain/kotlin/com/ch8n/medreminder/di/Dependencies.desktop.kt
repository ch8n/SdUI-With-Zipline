package com.ch8n.medreminder.di

import app.cash.sqldelight.db.SqlDriver
import com.ch8n.medreminder.core.MedicineRulesUseCase
import com.ch8n.medreminder.data.local.DriverFactory
import com.ch8n.medreminder.desktop.DesktopMedicineRulesUseCase
import kotlinx.coroutines.MainScope
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module
    get() = module {
        single<SqlDriver> { DriverFactory().createDriver() }
        single<MedicineRulesUseCase> {
            DesktopMedicineRulesUseCase(
                scope = MainScope(),
                manifestUrl = DesktopMedicineRulesUseCase.DEFAULT_MANIFEST_URL,
            )
        }
    }
