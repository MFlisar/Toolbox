package com.michaelflisar.toolbox.ai.chat

import androidx.compose.runtime.Immutable

/** Shared assistant behavior and action-call limits for one chat instance. */
@Immutable
@ConsistentCopyVisibility
data class AIChatConfig internal constructor(
    /** Instructions supplied to the backend for each response. */
    val systemPrompt: String,
    /** Maximum action calls the service executes while producing one reply. */
    val maxActionCalls: Int,
) {
    init {
        require(maxActionCalls > 0) { "The action call limit must be greater than zero." }
    }
}