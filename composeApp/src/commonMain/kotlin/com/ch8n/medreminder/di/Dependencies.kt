package com.ch8n.medreminder.di

import app.cash.sqldelight.db.SqlDriver
import com.ch8n.medreminder.data.local.MedicineRepositoryImpl
import com.ch8n.medreminder.domain.repository.MedicineRepository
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
import org.koin.dsl.module

val sharedModules = module {
    single<MedicineRepository> { MedicineRepositoryImpl(get<SqlDriver>()) }
    factory { AddMedicine(get()) }
    factory { UpdateMedicine(get()) }
    factory { DeleteMedicine(get()) }
    factory { ListMedicines(get()) }
    factory { GetMedicine(get()) }
    factory { GetTodayDoses(get()) }
    factory { MarkDoseTaken(get()) }
    factory { MarkDoseSkipped(get()) }
}

val presentationModule = module {
    factory { TodayViewModel(get(), get(), get(), get()) }
    factory { MedicinesViewModel(get(), get()) }
    factory { MedicineFormViewModel(get(), get(), get()) }
}

expect val platformModule: Module

fun applicationModules() = listOf(sharedModules, presentationModule, platformModule)
