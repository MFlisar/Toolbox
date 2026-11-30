package com.michaelflisar.toolbox.ai.chat

import androidx.compose.runtime.Composable

@Composable
internal fun rememberUnsupportedSpeechInputController(
    prompt: String,
    onResult: (String) -> Unit,
    onUnavailable: () -> Unit,
): SpeechInputController = object : SpeechInputController {
    override val isAvailable = false

    override fun start() = Unit
}
