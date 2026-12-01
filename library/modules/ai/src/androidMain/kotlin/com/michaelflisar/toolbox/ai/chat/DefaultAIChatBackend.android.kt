package com.michaelflisar.toolbox.ai.chat

import android.os.Build
import com.google.mlkit.genai.common.DownloadStatus
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.prompt.Generation
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

internal fun createAndroidDefaultAIChatBackend(): AIChatBackend =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        GeminiNanoAIChatBackend()
    } else {
        UnsupportedAIChatBackend
    }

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

private class GeminiNanoAIChatBackend : AIChatBackend {
    private val model by lazy { Generation.getClient() }
    private var initializationError: Exception? = null

    override suspend fun prepare() {
        try {
            model
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (error: Exception) {
            initializationError = error
        }
    }

    override suspend fun availability(): AIBackendStatus {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return AIBackendStatus(isSupported = false)
        }
        initializationError?.let { throw it }
        return when (model.checkStatus()) {
            FeatureStatus.AVAILABLE -> AIBackendStatus(
                isSupported = true,
                isAvailable = true,
            )
            FeatureStatus.DOWNLOADABLE -> AIBackendStatus(
                isSupported = true,
                isDownloadable = true,
            )
            FeatureStatus.DOWNLOADING -> AIBackendStatus(
                isSupported = true,
                isDownloading = true,
            )
            else -> AIBackendStatus(isSupported = false)
        }
    }

    override fun downloadModel(): Flow<AIModelDownloadProgress> = flow {
        check(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            "This device does not support local AI."
        }
        model.download().collect { status ->
            when (status) {
                is DownloadStatus.DownloadProgress ->
                    emit(AIModelDownloadProgress(downloadedBytes = status.totalBytesDownloaded))
                is DownloadStatus.DownloadFailed -> throw status.e
                else -> Unit
            }
        }
    }

    override suspend fun respond(
        messages: List<AIChatMessage>,
        actions: List<AIActionSpec>,
        config: AIChatConfig,
    ): AIBackendResponse {
        check(availability().isAvailable) {
            "The on-device AI model is not available."
        }
        val response = model.generateContent(buildPrompt(messages, actions, config))
            .candidates.firstOrNull()?.text?.trim().orEmpty()
        check(response.isNotEmpty()) {
            "The on-device AI returned an empty response."
        }
        if (response.startsWith("{")) {
            val responseObject = try {
                json.parseToJsonElement(response) as? JsonObject
            } catch (_: SerializationException) {
                null
            }
            if (responseObject != null) {
                val actionName = responseObject["action"]?.jsonPrimitive?.contentOrNull
                if (actionName != null) {
                    val arguments = responseObject["arguments"] as? JsonObject
                        ?: error("The AI action call did not include a JSON arguments object.")
                    return AIBackendResponse.CallAction(actionName, arguments)
                }
            }
        }
        return AIBackendResponse.Message(content = response)
    }

    private fun buildPrompt(
        messages: List<AIChatMessage>,
        actions: List<AIActionSpec>,
        config: AIChatConfig,
    ): String = buildString {
        appendLine(config.systemPrompt)
        if (actions.isNotEmpty()) {
            appendLine("Available actions and their JSON input schemas:")
            actions.forEach { action ->
                appendLine("- ${action.name}: ${action.description}; schema=${action.inputSchema}")
            }
            appendLine(
                "When calling an action, respond only with a JSON object in this format: " +
                    """{"action":"<name>","arguments":{...}}. For a final answer, follow """ +
                    "the user's requested response format; this JSON format is only for " +
                    "action calls. Never invent action results. " +
                    "When an action result is present, answer naturally using its relevant " +
                    "values. Do not copy the raw JSON into the message unless the user " +
                    "explicitly asks for it."
            )
        }
        appendLine("Conversation:")
        messages.forEach { message ->
            when (message.role) {
                AIMessageRole.User -> appendLine("User: ${message.content}")
                AIMessageRole.Assistant -> appendLine("Assistant: ${message.content}")
                AIMessageRole.ActionResult -> appendLine(
                    "JSON result from action ${message.actionName}: ${message.content}"
                )
            }
        }
        append("Assistant:")
    }

    private companion object {
        val json = Json
    }
}
