package com.ch8n.medreminder.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.koin.getScreenModel
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.ch8n.medreminder.presentation.components.PixelButton
import com.ch8n.medreminder.presentation.designsystem.DesignSystemComponentDetailScreen
import com.ch8n.medreminder.presentation.designsystem.SystemSduiContent
import com.ch8n.medreminder.presentation.medicines.MedicineFormScreen
import com.ch8n.medreminder.presentation.medicines.MedicinesSduiContent
import com.ch8n.medreminder.presentation.medicines.MedicinesViewModel
import com.ch8n.medreminder.presentation.sdui.SduiNavEvent
import com.ch8n.medreminder.presentation.today.TodaySduiContent
import com.ch8n.medreminder.presentation.today.TodayViewModel

/** Fixed bottom tab bar height (matches pre-refactor compact bar). Content uses weight(1f) above it. */
private val BottomBarHeight = 64.dp

object MainScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val todayViewModel = getScreenModel<TodayViewModel>()
        val medicinesViewModel = getScreenModel<MedicinesViewModel>()
        var selectedTab by rememberSaveable { mutableIntStateOf(0) }
        val labels = listOf("TODAY", "MEDICINES", "SYSTEM")
        val icons = listOf(Icons.Default.Home, Icons.AutoMirrored.Filled.List, Icons.Default.Palette)

        val handleNavEvent: (SduiNavEvent) -> Unit = { event ->
            when (event) {
                SduiNavEvent.OpenAddMedicine -> navigator.push(MedicineFormScreen())
                SduiNavEvent.SwitchToMedicinesTab -> selectedTab = 1
                is SduiNavEvent.OpenEditMedicine -> navigator.push(MedicineFormScreen(event.medicineId))
                is SduiNavEvent.OpenComponent -> navigator.push(DesignSystemComponentDetailScreen(event.componentId))
            }
        }

        // Explicit column layout (not Scaffold bottomBar). Scaffold content + paddingValues
        // was still letting list content paint under the tab bar on desktop CMP.
        // Surface restores Scaffold's default containerColor = colorScheme.background
        // (warm LightPaper / dark charcoal) — bare Box is transparent and looked washed out.
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clipToBounds(),
                ) {
                    when (selectedTab) {
                        0 -> TodaySduiContent(
                            viewModel = todayViewModel,
                            modifier = Modifier.fillMaxSize(),
                            onNavEvent = handleNavEvent,
                        )
                        1 -> MedicinesSduiContent(
                            viewModel = medicinesViewModel,
                            modifier = Modifier.fillMaxSize(),
                            onNavEvent = handleNavEvent,
                        )
                        else -> SystemSduiContent(
                            modifier = Modifier.fillMaxSize(),
                            onSelectComponent = { componentId ->
                                navigator.push(DesignSystemComponentDetailScreen(componentId))
                            },
                        )
                    }
                }

                MainBottomBar(
                    labels = labels,
                    icons = icons,
                    selectedTab = selectedTab,
                    onSelectTab = { selectedTab = it },
                )
            }

            if (selectedTab != 2) {
                PixelButton(
                    onClick = { navigator.push(MedicineFormScreen()) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    borderColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = BottomBarHeight + 16.dp),
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add medicine", modifier = Modifier.size(20.dp))
                    Text(
                        text = "ADD",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }
            }
            } // Box
        } // Surface
    }
}

@Composable
private fun MainBottomBar(
    labels: List<String>,
    icons: List<androidx.compose.ui.graphics.vector.ImageVector>,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(BottomBarHeight)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            labels.forEachIndexed { index, label ->
                val selected = selectedTab == index
                Surface(
                    onClick = { onSelectTab(index) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(4.dp),
                    color = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    border = BorderStroke(
                        1.5.dp,
                        if (selected) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                        },
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = icons[index],
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = if (selected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            },
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            },
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                }
            }
        }
    }
}
