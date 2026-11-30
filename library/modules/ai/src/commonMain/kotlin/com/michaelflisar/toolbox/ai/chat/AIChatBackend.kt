package com.michaelflisar.toolbox.ai.chat

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

data class AIActionSpec(
    val name: String,
    val description: String,
    val inputSchema: JsonObject,
)

@Serializable
enum class AIMessageRole {
    User,
    Assistant,
    ActionResult,
}

@Serializable
data class AIChatMessage(
    val role: AIMessageRole,
    val content: String,
    val actionName: String? = null,
)

data class AIBackendStatus(
    val isSupported: Boolean,
    val isAvailable: Boolean = false,
    val isDownloadable: Boolean = false,
    val isDownloading: Boolean = false,
) {
    init {
        require(isSupported || !(isAvailable || isDownloadable || isDownloading)) {
            "An unsupported backend cannot be available or downloading."
        }
        require(!(isAvailable && (isDownloadable || isDownloading))) {
            "An available backend cannot also be downloadable or downloading."
        }
        require(!(isDownloadable && isDownloading)) {
            "A backend cannot be downloadable and downloading at the same time."
        }
    }
}

sealed interface AIBackendResponse {
    data class Message(val content: String) : AIBackendResponse
    data class CallAction(
        val name: String,
        val arguments: JsonObject = JsonObject(emptyMap()),
    ) : AIBackendResponse
}

data class AIModelDownloadProgress(
    val fraction: Float? = null,
    val downloadedBytes: Long? = null,
) {
    init {
        require(fraction == null || fraction.isFinite() && fraction in 0f..1f) {
            "Download progress must be between zero and one."
        }
        require(downloadedBytes == null || downloadedBytes >= 0L) {
            "Downloaded bytes cannot be negative."
        }
    }
}

interface AIChatBackend {
    suspend fun prepare() = Unit

    suspend fun availability(): AIBackendStatus

    fun downloadModel(): Flow<AIModelDownloadProgress> = flow {
        error("This backend does not support downloading a model.")
    }

    /**
     * Generates the next response using the supplied chat configuration. Implementations should
     * apply [AIChatConfig.systemPrompt] as system-level instructions.
     */
    suspend fun respond(
        messages: List<AIChatMessage>,
        actions: List<AIActionSpec>,
        config: AIChatConfig,
    ): AIBackendResponse
}
