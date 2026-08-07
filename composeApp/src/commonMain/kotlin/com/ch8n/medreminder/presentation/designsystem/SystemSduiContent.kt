package com.ch8n.medreminder.presentation.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.ch8n.medreminder.core.sdui.SduiActions
import com.ch8n.medreminder.core.sdui.SduiScreens
import com.ch8n.medreminder.core.sdui.SystemCatalogItemPayload
import com.ch8n.medreminder.presentation.sdui.SduiTreeHost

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

    SduiTreeHost(
        tree = tree,
        onAction = { action ->
            if (action.type == SduiActions.OPEN_COMPONENT) {
                action.arg?.let(onSelectComponent)
            }
        },
        modifier = modifier,
    )
}
