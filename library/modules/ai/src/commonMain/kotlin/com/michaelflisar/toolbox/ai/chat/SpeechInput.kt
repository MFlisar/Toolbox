package com.michaelflisar.toolbox.ai.chat

internal interface SpeechInputController {
    val isAvailable: Boolean
    fun start()
}
