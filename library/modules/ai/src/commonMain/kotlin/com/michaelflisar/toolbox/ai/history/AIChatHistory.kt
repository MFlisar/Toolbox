package com.michaelflisar.toolbox.ai.history

import com.michaelflisar.toolbox.ai.chat.AIChatMessage
import kotlinx.coroutines.flow.Flow

data class AIChatSession(
    val id: String,
    val title: String,
    val messages: List<AIChatMessage>,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val archived: Boolean = false,
)

interface AIChatHistoryStore {
    /**
     * Observes active sessions, including archived ones when [includeArchived] is true.
     */
    fun observeSessions(includeArchived: Boolean = false): Flow<List<AIChatSession>>

    suspend fun save(session: AIChatSession)

    suspend fun setArchived(sessionId: String, archived: Boolean)

    suspend fun delete(sessionId: String)

    suspend fun deleteAll()
}
