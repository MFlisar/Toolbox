package com.michaelflisar.toolbox.ai.chat

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.michaelflisar.composestyled.StyledTheme
import com.michaelflisar.composestyled.ui.components.StyledIconButton
import com.michaelflisar.composestyled.ui.components.StyledTopBar
import com.michaelflisar.composestyled.ui.icons.StyledIcons
import com.michaelflisar.composestyled.ui.primitives.StyledText
import com.michaelflisar.toolbox.ai.resources.Res
import com.michaelflisar.toolbox.ai.resources.ai_chat_settings_open
import org.jetbrains.compose.resources.stringResource

@Composable
fun AIChatToolbar(
    title: String,
    state: AIChatState,
    containerColor: Color = StyledTheme.colorScheme.surfaceHigh,
) {
    StyledTopBar(
        containerColor = containerColor,
        actions = {
            StyledIconButton(
                onClick = state.settingsDialogState::show,
                enabled = state.backendStatus?.isSupported == true,
                icon = StyledIcons.Settings,
                contentDescription = stringResource(Res.string.ai_chat_settings_open),
            )
        }
    ) {
        StyledText(title)
    }
}
