package com.ch8n.medreminder.presentation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import cafe.adriel.voyager.koin.getScreenModel
import com.ch8n.medreminder.presentation.medicines.MedicineFormScreen
import com.ch8n.medreminder.presentation.medicines.MedicinesContent
import com.ch8n.medreminder.presentation.medicines.MedicinesViewModel
import com.ch8n.medreminder.presentation.today.TodayContent
import com.ch8n.medreminder.presentation.today.TodayViewModel

object MainScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val todayViewModel = getScreenModel<TodayViewModel>()
        val medicinesViewModel = getScreenModel<MedicinesViewModel>()
        var selectedTab by rememberSaveable { mutableIntStateOf(0) }
        val labels = listOf("Today", "Medicines")
        val icons = listOf(Icons.Default.Home, Icons.Default.List)

        Scaffold(
            floatingActionButton = {
                FloatingActionButton(onClick = { navigator.push(MedicineFormScreen()) }) {
                    Icon(Icons.Default.Add, contentDescription = "Add medicine")
                }
            },
            bottomBar = {
                NavigationBar {
                    labels.forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Icon(icons[index], contentDescription = null) },
                            label = { Text(label) },
                        )
                    }
                }
            },
        ) { paddingValues ->
            when (selectedTab) {
                0 -> TodayContent(
                    viewModel = todayViewModel,
                    modifier = androidx.compose.ui.Modifier.padding(paddingValues),
                    onAdd = { navigator.push(MedicineFormScreen()) },
                )
                else -> MedicinesContent(
                    viewModel = medicinesViewModel,
                    modifier = androidx.compose.ui.Modifier.padding(paddingValues),
                    onAdd = { navigator.push(MedicineFormScreen()) },
                    onEdit = { id -> navigator.push(MedicineFormScreen(id)) },
                )
            }
        }
    }
}
