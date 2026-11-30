package com.michaelflisar.toolbox.ai.actions

import com.michaelflisar.toolbox.ai.chat.AIActionSpec
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.encodeToJsonElement

interface AIAction<Args, Result> {
    val spec: AIActionSpec
    val argsSerializer: KSerializer<Args>
    val resultSerializer: KSerializer<Result>

    suspend fun execute(args: Args): Result
}

class AIActionRegistry(
    actions: List<AIAction<*, *>>,
    private val json: Json = Json,
) {
    private val registeredActions = actions.map { registerAction(it, json) }
    private val actionsByName = registeredActions.associateBy { it.spec.name }

    init {
        require(actionsByName.size == actions.size) {
            "AI action names must be unique."
        }
    }

    val specs: List<AIActionSpec> = registeredActions.map { it.spec }

    suspend fun execute(name: String, arguments: JsonObject): JsonElement {
        val action = actionsByName[name]
            ?: error("The assistant requested an unregistered AI action: $name")
        return action.execute(arguments)
    }
}

private class RegisteredAIAction(
    val spec: AIActionSpec,
    val execute: suspend (JsonObject) -> JsonElement,
)

private fun <Args, Result> registerAction(
    action: AIAction<Args, Result>,
    json: Json,
) = RegisteredAIAction(action.spec) { arguments ->
    val args = json.decodeFromJsonElement(action.argsSerializer, arguments)
    val result = action.execute(args)
    json.encodeToJsonElement(action.resultSerializer, result)
}
