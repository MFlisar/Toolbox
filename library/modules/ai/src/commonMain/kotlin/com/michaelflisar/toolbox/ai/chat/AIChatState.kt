package com.michaelflisar.toolbox.ai.chat

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.michaelflisar.composestyled.ui.state.VisibilityDialogState
import com.michaelflisar.composestyled.ui.state.rememberDialogState

@Stable
class AIChatState internal constructor(
    internal val settingsDialogState: VisibilityDialogState,
) {
    internal var backendStatus by mutableStateOf<AIBackendStatus?>(null)
    internal var isHistoryVisible by mutableStateOf(false)
    internal var isHistoryNavigationEnabled by mutableStateOf(true)
}

@Composable
fun rememberAIChatState(): AIChatState {
    val settingsDialogState = rememberDialogState()
    return remember(settingsDialogState) { AIChatState(settingsDialogState) }
}
