package com.michaelflisar.toolbox.ai

import androidx.compose.runtime.Composable
import com.michaelflisar.toolbox.ai.chat.AIChatBackend
import com.michaelflisar.toolbox.ai.chat.SpeechInputController

internal expect object AIPlatform {
    fun createDefaultAIChatBackend(): AIChatBackend

    @Composable
    fun rememberSpeechInputController(
        prompt: String,
        onResult: (String) -> Unit,
        onUnavailable: () -> Unit,
    ): SpeechInputController
}
