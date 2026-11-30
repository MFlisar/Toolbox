package com.michaelflisar.toolbox.ai.chat

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.michaelflisar.composestyled.ui.layout.StyledDialog
import com.michaelflisar.composestyled.ui.layout.StyledDialog.SheetOptions
import com.michaelflisar.composestyled.ui.state.DialogState
import com.michaelflisar.toolbox.ai.AIPlatform
import com.michaelflisar.toolbox.ai.actions.AIAction
import com.michaelflisar.toolbox.ai.history.AIChatHistoryStore
import com.michaelflisar.toolbox.ai.resources.Res
import com.michaelflisar.toolbox.ai.resources.title_ai_assistant
import org.jetbrains.compose.resources.stringResource

@Composable
fun AIChatDialog(
    state: DialogState,
    actions: List<AIAction<*, *>>,
    title: String = stringResource(Res.string.title_ai_assistant),
    backend: AIChatBackend? = null,
    historyStore: AIChatHistoryStore? = null,
    config: ChatScreenConfig = ChatScreenConfig(),
    aiConfig: AIChatConfig = AIChatConfig(),
    style: StyledDialog.Style = StyledDialog.Style.BottomSheet(
        options = SheetOptions(
            initiallyExpanded = true,
            peekHeightFraction = 1f,
        ),
    ),
) {
    val resolvedBackend = remember(backend) { backend ?: AIPlatform.createDefaultAIChatBackend() }
    val chatState = rememberAIChatState()
    LaunchedEffect(resolvedBackend) {
        resolvedBackend.prepare()
    }

    StyledDialog(
        state = state,
        style = style,
        title = {
            AIChatToolbar(
                title = title,
                state = chatState
            )
        },
    ) { paddingValues: PaddingValues ->
        AIChatScreen(
            paddingValues = paddingValues,
            backend = resolvedBackend,
            state = chatState,
            actions = actions,
            historyStore = historyStore,
            config = config,
            aiConfig = aiConfig,
        )
    }
}
