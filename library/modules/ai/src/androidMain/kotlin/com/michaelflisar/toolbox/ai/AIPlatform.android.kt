package com.michaelflisar.toolbox.ai

import androidx.compose.runtime.Composable
import com.michaelflisar.toolbox.ai.chat.AIChatBackend
import com.michaelflisar.toolbox.ai.chat.SpeechInputController
import com.michaelflisar.toolbox.ai.chat.createAndroidDefaultAIChatBackend
import com.michaelflisar.toolbox.ai.chat.rememberAndroidSpeechInputController

internal actual object AIPlatform {
    actual fun createDefaultAIChatBackend(): AIChatBackend =
        createAndroidDefaultAIChatBackend()

    @Composable
    actual fun rememberSpeechInputController(
        prompt: String,
        onResult: (String) -> Unit,
        onUnavailable: () -> Unit,
    ): SpeechInputController = rememberAndroidSpeechInputController(
        prompt = prompt,
        onResult = onResult,
        onUnavailable = onUnavailable,
    )
}
