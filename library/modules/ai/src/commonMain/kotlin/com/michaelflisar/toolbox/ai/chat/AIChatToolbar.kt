package com.michaelflisar.toolbox.ai.chat

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import com.michaelflisar.composestyled.StyledTheme
import com.michaelflisar.composestyled.classes.toIconComposable
import com.michaelflisar.composestyled.ui.components.StyledIconButton
import com.michaelflisar.composestyled.ui.components.StyledTopBar
import com.michaelflisar.composestyled.ui.icons.StyledIcons
import com.michaelflisar.composestyled.ui.primitives.StyledText
import com.michaelflisar.toolbox.ai.resources.Res
import com.michaelflisar.toolbox.ai.resources.ai_chat_hide_history
import com.michaelflisar.toolbox.ai.resources.ai_chat_history
import com.michaelflisar.toolbox.ai.resources.ai_chat_show_history
import com.michaelflisar.toolbox.ai.resources.ai_chat_settings_open
import org.jetbrains.compose.resources.stringResource

@Composable
fun AIChatToolbar(
    title: String,
    state: AIChatState,
    containerColor: Color = StyledTheme.colorScheme.surfaceHigh,
    showHistory: Boolean = false,
) {
    val showingHistory = showHistory && state.isHistoryVisible
    StyledTopBar(
        containerColor = containerColor,
        navigationIcon = {
            if (showingHistory) {
                StyledIconButton(
                    onClick = { state.isHistoryVisible = false },
                    enabled = state.isHistoryNavigationEnabled,
                    icon = Icons.AutoMirrored.Filled.ArrowBack.toIconComposable(),
                    contentDescription = stringResource(Res.string.ai_chat_hide_history),
                )
            }
        },
        actions = {
            if (showHistory && !showingHistory) {
                StyledIconButton(
                    onClick = { state.isHistoryVisible = true },
                    enabled = state.isHistoryNavigationEnabled,
                    icon = Icons.Default.History.toIconComposable(),
                    contentDescription = stringResource(Res.string.ai_chat_show_history),
                )
            }
            StyledIconButton(
                onClick = state.settingsDialogState::show,
                enabled = state.backendStatus?.isSupported == true,
                icon = StyledIcons.Settings,
                contentDescription = stringResource(Res.string.ai_chat_settings_open),
            )
        }
    ) {
        Column {
            StyledText(title)
            if (showingHistory) {
                StyledText(
                    text = stringResource(Res.string.ai_chat_history),
                    fontSize = 12.sp,
                    color = StyledTheme.colorScheme.onSurfaceHighSupporting,
                )
            }
        }
    }
}
