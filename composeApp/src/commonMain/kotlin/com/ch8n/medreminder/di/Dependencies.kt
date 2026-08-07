package com.ch8n.medreminder.di

import app.cash.sqldelight.db.SqlDriver
import com.ch8n.medreminder.data.local.MedicineRepositoryImpl
import com.ch8n.medreminder.data.rules.MedicineRulesRepositoryImpl
import com.ch8n.medreminder.data.sdui.LocalTodaySduiUseCase
import com.ch8n.medreminder.data.sdui.TodaySduiRepositoryImpl
import com.ch8n.medreminder.domain.repository.MedicineRepository
import com.ch8n.medreminder.domain.repository.MedicineRulesRepository
import com.ch8n.medreminder.domain.repository.TodaySduiRepository
import com.ch8n.medreminder.domain.usecase.AddMedicine
import com.ch8n.medreminder.domain.usecase.DeleteMedicine
import com.ch8n.medreminder.domain.usecase.GetMedicine
import com.ch8n.medreminder.domain.usecase.GetTodayDoses
import com.ch8n.medreminder.domain.usecase.ListMedicines
import com.ch8n.medreminder.domain.usecase.MarkDoseSkipped
import com.ch8n.medreminder.domain.usecase.MarkDoseTaken
import com.ch8n.medreminder.domain.usecase.UpdateMedicine
import com.ch8n.medreminder.presentation.medicines.MedicinesViewModel
import com.ch8n.medreminder.presentation.medicines.MedicineFormViewModel
import com.ch8n.medreminder.presentation.today.TodayViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val sharedModules = module {
    single<MedicineRepository> { MedicineRepositoryImpl(get<SqlDriver>()) }
    single<MedicineRulesRepository> { MedicineRulesRepositoryImpl(get()) }
    single { LocalTodaySduiUseCase() }
    single<com.ch8n.medreminder.core.sdui.TodaySduiUseCase> { get<LocalTodaySduiUseCase>() }
    single<TodaySduiRepository> { TodaySduiRepositoryImpl(get()) }
    factoryOf(::AddMedicine)
    factoryOf(::UpdateMedicine)
    factoryOf(::DeleteMedicine)
    factoryOf(::ListMedicines)
    factoryOf(::GetMedicine)
    factoryOf(::GetTodayDoses)
    factoryOf(::MarkDoseTaken)
    factoryOf(::MarkDoseSkipped)
}

val presentationModule = module {
    factoryOf(::TodayViewModel)
    factoryOf(::MedicinesViewModel)
    factoryOf(::MedicineFormViewModel)
}

expect val platformModule: Module

fun applicationModules() = listOf(sharedModules, presentationModule, platformModule)
