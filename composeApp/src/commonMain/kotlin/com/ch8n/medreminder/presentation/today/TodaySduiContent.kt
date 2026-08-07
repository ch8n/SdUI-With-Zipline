package com.ch8n.medreminder.presentation.today

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.ch8n.medreminder.presentation.sdui.SduiNavEvent
import com.ch8n.medreminder.presentation.sdui.SduiTreeHost
import org.koin.compose.koinInject

@Composable
fun TodaySduiContent(
    viewModel: TodayViewModel = koinInject(),
    modifier: Modifier = Modifier,
    onNavEvent: (SduiNavEvent) -> Unit = {},
) {
    val tree by viewModel.tree.collectAsState()

    LaunchedEffect(viewModel) {
        viewModel.navEvents.collect { event ->
            onNavEvent(event)
        }
    }

    SduiTreeHost(
        tree = tree,
        onAction = viewModel::onSduiAction,
        modifier = modifier,
    )
}
