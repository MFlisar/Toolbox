package com.michaelflisar.demo.ai

import com.michaelflisar.toolbox.ai.actions.AIAction
import com.michaelflisar.toolbox.ai.actions.NoArguments
import com.michaelflisar.toolbox.ai.chat.AIActionSpec
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

@Serializable
private data class NameArguments(val name: String)

@Serializable
private data class NumberArguments(val first: Int, val second: Int)

@Serializable
private data class TextArguments(val text: String)

@Serializable
private data class RepeatTextArguments(val text: String, val count: Int)

private class DemoAIAction<Arguments, Result>(
    override val spec: AIActionSpec,
    override val argsSerializer: KSerializer<Arguments>,
    override val resultSerializer: KSerializer<Result>,
    private val action: suspend (Arguments) -> Result,
) : AIAction<Arguments, Result> {
    override suspend fun execute(args: Arguments): Result = action(args)
}

private fun objectSchema(vararg properties: Pair<String, JsonElement>) = JsonObject(
    mapOf(
        "type" to JsonPrimitive("object"),
        "properties" to JsonObject(properties.toMap()),
        "required" to JsonArray(properties.map { JsonPrimitive(it.first) }),
    )
)

private fun stringSchema() = JsonObject(mapOf("type" to JsonPrimitive("string")))

private fun integerSchema() = JsonObject(mapOf("type" to JsonPrimitive("integer")))

private fun <Arguments, Result> action(
    name: String,
    description: String,
    inputSchema: JsonObject,
    argsSerializer: KSerializer<Arguments>,
    resultSerializer: KSerializer<Result>,
    execute: suspend (Arguments) -> Result,
) = DemoAIAction(
    spec = AIActionSpec(name, description, inputSchema),
    argsSerializer = argsSerializer,
    resultSerializer = resultSerializer,
    action = execute,
)

internal val DemoAIActions: List<AIAction<*, *>> = listOf(
    action(
        name = "getDemoInfo",
        description = "Returns a short description of the Toolbox AI demo.",
        inputSchema = objectSchema(),
        argsSerializer = NoArguments.serializer(),
        resultSerializer = String.serializer(),
    ) { "This is the Toolbox AI demo with ten callable actions." },
    action(
        name = "createGreeting",
        description = "Creates a friendly greeting for the given name.",
        inputSchema = objectSchema("name" to stringSchema()),
        argsSerializer = NameArguments.serializer(),
        resultSerializer = String.serializer(),
    ) { "Hello, ${it.name}!" },
    action(
        name = "addNumbers",
        description = "Adds two integers and returns their sum.",
        inputSchema = objectSchema(
            "first" to integerSchema(),
            "second" to integerSchema(),
        ),
        argsSerializer = NumberArguments.serializer(),
        resultSerializer = Int.serializer(),
    ) { it.first + it.second },
    action(
        name = "multiplyNumbers",
        description = "Multiplies two integers and returns their product.",
        inputSchema = objectSchema(
            "first" to integerSchema(),
            "second" to integerSchema(),
        ),
        argsSerializer = NumberArguments.serializer(),
        resultSerializer = Int.serializer(),
    ) { it.first * it.second },
    action(
        name = "reverseText",
        description = "Returns the supplied text in reverse order.",
        inputSchema = objectSchema("text" to stringSchema()),
        argsSerializer = TextArguments.serializer(),
        resultSerializer = String.serializer(),
    ) { it.text.reversed() },
    action(
        name = "uppercaseText",
        description = "Converts the supplied text to uppercase.",
        inputSchema = objectSchema("text" to stringSchema()),
        argsSerializer = TextArguments.serializer(),
        resultSerializer = String.serializer(),
    ) { it.text.uppercase() },
    action(
        name = "countWords",
        description = "Counts the words in the supplied text.",
        inputSchema = objectSchema("text" to stringSchema()),
        argsSerializer = TextArguments.serializer(),
        resultSerializer = Int.serializer(),
    ) { it.text.trim().split(Regex("\\s+")).count { word -> word.isNotEmpty() } },
    action(
        name = "repeatText",
        description = "Repeats text between zero and five times.",
        inputSchema = objectSchema(
            "text" to stringSchema(),
            "count" to integerSchema(),
        ),
        argsSerializer = RepeatTextArguments.serializer(),
        resultSerializer = String.serializer(),
    ) {
        require(it.count in 0..5) { "The repeat count must be between zero and five." }
        it.text.repeat(it.count)
    },
    action(
        name = "isPalindrome",
        description = "Checks whether the supplied text is a palindrome, ignoring punctuation and case.",
        inputSchema = objectSchema("text" to stringSchema()),
        argsSerializer = TextArguments.serializer(),
        resultSerializer = Boolean.serializer(),
    ) {
        val normalized = it.text.filter(Char::isLetterOrDigit).lowercase()
        normalized == normalized.reversed()
    },
    action(
        name = "randomNumber",
        description = "Returns a random integer between one and one hundred.",
        inputSchema = objectSchema(),
        argsSerializer = NoArguments.serializer(),
        resultSerializer = Int.serializer(),
    ) { kotlin.random.Random.nextInt(1, 101) },
)
