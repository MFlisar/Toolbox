package com.michaelflisar.toolbox.ai.chat

import com.michaelflisar.toolbox.ai.actions.AIActionRegistry

class AIService(
    private val backend: AIChatBackend,
    private val actions: AIActionRegistry,
    private val config: AIChatConfig = AIChatDialogDefaults.aiConfig(),
) {
    suspend fun reply(messages: List<AIChatMessage>): String {
        val conversation = messages.toMutableList()
        var actionCalls = 0
        while (true) {
            when (val response = backend.respond(conversation, actions.specs, config)) {
                is AIBackendResponse.Message -> return response.content
                is AIBackendResponse.CallAction -> {
                    if (actionCalls >= config.maxActionCalls) {
                        error("The assistant exceeded the action call limit.")
                    }
                    actionCalls += 1
                    val result = actions.execute(response.name, response.arguments)
                    conversation += AIChatMessage(
                        role = AIMessageRole.ActionResult,
                        content = result.toString(),
                        actionName = response.name,
                    )
                }
            }
        }
    }
}
