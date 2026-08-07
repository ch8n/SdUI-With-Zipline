package com.ch8n.medreminder.presentation.designsystem

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ch8n.medreminder.core.sdui.SduiActions
import com.ch8n.medreminder.core.sdui.SduiScreens
import com.ch8n.medreminder.core.sdui.SystemCatalogItemPayload
import com.ch8n.medreminder.presentation.sdui.SduiRenderNode

@Composable
fun SystemSduiContent(
    modifier: Modifier = Modifier,
    onSelectComponent: (String) -> Unit,
) {
    val tree = remember {
        val items = DesignSystemCatalog.items.map { item ->
            SystemCatalogItemPayload(
                id = item.id,
                name = item.name,
                category = item.category,
                description = item.description,
                sduiType = item.sduiType,
            )
        }
        SduiScreens.buildSystemCatalogScreen(items)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
    ) {
        SduiRenderNode(
            node = tree,
            onAction = { action ->
                if (action.type == SduiActions.OPEN_COMPONENT) {
                    action.arg?.let(onSelectComponent)
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
