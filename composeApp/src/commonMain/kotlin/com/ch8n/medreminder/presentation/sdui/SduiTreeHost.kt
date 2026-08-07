package com.ch8n.medreminder.presentation.sdui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.dp
import com.ch8n.medreminder.core.sdui.SduiAction
import com.ch8n.medreminder.core.sdui.SduiNode
import com.ch8n.medreminder.core.sdui.SduiNodeTypes

@Composable
fun SduiTreeHost(
    tree: SduiNode,
    onAction: (SduiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isLazyRoot = when (tree.type) {
        SduiNodeTypes.LAZY_COLUMN,
        SduiNodeTypes.LAZY_ROW,
        SduiNodeTypes.LAZY_GRID -> true
        else -> false
    }

    if (isLazyRoot) {
        // Padding outside the Lazy* so the scroll viewport ends above any chrome;
        // contentPadding on LazyColumn is applied inside SduiRenderNode when height is unset.
        Box(
            modifier = modifier
                .fillMaxSize()
                .clipToBounds()
                .padding(horizontal = 20.dp)
                .padding(top = 20.dp, bottom = 12.dp),
        ) {
            SduiRenderNode(
                node = tree,
                onAction = onAction,
                modifier = Modifier.fillMaxSize(),
            )
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .clipToBounds()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 20.dp, bottom = 24.dp),
        ) {
            SduiRenderNode(
                node = tree,
                onAction = onAction,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}
