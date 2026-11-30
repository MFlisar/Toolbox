package com.michaelflisar.toolbox.ai.chat

internal fun createUnsupportedAIChatBackend(): AIChatBackend = UnsupportedAIChatBackend

private object UnsupportedAIChatBackend : AIChatBackend {
    override suspend fun availability() = AIBackendStatus(isSupported = false)

    override suspend fun respond(
        messages: List<AIChatMessage>,
        actions: List<AIActionSpec>,
        config: AIChatConfig,
    ): AIBackendResponse {
        error("This device does not support local AI.")
    }
}
