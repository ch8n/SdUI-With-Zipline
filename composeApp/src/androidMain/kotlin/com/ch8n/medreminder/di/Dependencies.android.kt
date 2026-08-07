package com.ch8n.medreminder.di

import com.ch8n.medreminder.data.local.DriverFactory
import com.ch8n.medreminder.core.AndroidMedicineRulesUseCase
import com.ch8n.medreminder.core.MedicineRulesUseCase
import kotlinx.coroutines.MainScope
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module
    get() = module {
        single { DriverFactory(androidContext()).createDriver() }
        single<MedicineRulesUseCase> {
            AndroidMedicineRulesUseCase(
                manifestUrl = "http://10.0.2.2:8080/manifest.zipline.json",
                scope = MainScope()
            )
        }
    }
