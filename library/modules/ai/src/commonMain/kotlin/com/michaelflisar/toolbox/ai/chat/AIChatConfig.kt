package com.michaelflisar.toolbox.ai.chat

import androidx.compose.runtime.Immutable

/** Shared assistant behavior and action-call limits for one chat instance. */
@Immutable
data class AIChatConfig(
    /** Instructions supplied to the backend for each response. */
    val systemPrompt: String = DEFAULT_SYSTEM_PROMPT,
    /** Maximum action calls the service executes while producing one reply. */
    val maxActionCalls: Int = DEFAULT_MAX_ACTION_CALLS,
) {
    init {
        require(maxActionCalls > 0) { "The action call limit must be greater than zero." }
    }

    companion object {
        const val DEFAULT_SYSTEM_PROMPT =
            "You are a helpful assistant. Answer in the language used by the user. " +
                "Use only information from the conversation and action results; clearly say " +
                "when you do not know."
        const val DEFAULT_MAX_ACTION_CALLS = 4
    }
}