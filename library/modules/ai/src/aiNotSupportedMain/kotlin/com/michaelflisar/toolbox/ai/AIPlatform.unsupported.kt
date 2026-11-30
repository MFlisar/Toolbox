package com.michaelflisar.toolbox.ai

import androidx.compose.runtime.Composable
import com.michaelflisar.toolbox.ai.chat.AIChatBackend
import com.michaelflisar.toolbox.ai.chat.SpeechInputController
import com.michaelflisar.toolbox.ai.chat.createUnsupportedAIChatBackend
import com.michaelflisar.toolbox.ai.chat.rememberUnsupportedSpeechInputController

internal actual object AIPlatform {
    actual fun createDefaultAIChatBackend(): AIChatBackend =
        createUnsupportedAIChatBackend()

    @Composable
    actual fun rememberSpeechInputController(
        prompt: String,
        onResult: (String) -> Unit,
        onUnavailable: () -> Unit,
    ): SpeechInputController = rememberUnsupportedSpeechInputController(
        prompt = prompt,
        onResult = onResult,
        onUnavailable = onUnavailable,
    )
}
