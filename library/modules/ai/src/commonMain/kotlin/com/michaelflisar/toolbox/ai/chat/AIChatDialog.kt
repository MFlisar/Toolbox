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

object AIChatDialogDefaults {

    const val DEFAULT_SYSTEM_PROMPT =
        "You are a helpful assistant. Answer in the language used by the user. " +
            "Use only information from the conversation and action results; clearly say " +
            "when you do not know."
    const val DEFAULT_MAX_ACTION_CALLS = 4

    fun screenConfig(
        allowChatHistory: Boolean = true,
        allowNewChat: Boolean = true,
        allowArchiveChats: Boolean = true,
        allowDeleteChats: Boolean = true,
    ): ChatScreenConfig = ChatScreenConfig(
        allowChatHistory = allowChatHistory,
        allowNewChat = allowNewChat,
        allowArchiveChats = allowArchiveChats,
        allowDeleteChats = allowDeleteChats,
    )

    fun aiConfig(
        systemPrompt: String = DEFAULT_SYSTEM_PROMPT,
        maxActionCalls: Int = DEFAULT_MAX_ACTION_CALLS,
    ): AIChatConfig = AIChatConfig(
        systemPrompt = systemPrompt,
        maxActionCalls = maxActionCalls,
    )

    @Composable
    fun title(): String = stringResource(Res.string.title_ai_assistant)

    fun style(): StyledDialog.Style = StyledDialog.Style.BottomSheet(
        options = SheetOptions(
            initiallyExpanded = true,
            peekHeightFraction = 1f,
        ),
    )
}

@Composable
fun AIChatDialog(
    state: DialogState,
    actions: List<AIAction<*, *>>,
    title: String = AIChatDialogDefaults.title(),
    backend: AIChatBackend? = null,
    historyStore: AIChatHistoryStore? = null,
    config: ChatScreenConfig = AIChatDialogDefaults.screenConfig(),
    aiConfig: AIChatConfig = AIChatDialogDefaults.aiConfig(),
    style: StyledDialog.Style = AIChatDialogDefaults.style(),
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
                state = chatState,
                showHistory = config.allowChatHistory && historyStore != null,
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
