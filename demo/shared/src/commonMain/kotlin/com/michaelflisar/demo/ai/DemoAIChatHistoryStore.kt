package com.michaelflisar.demo.ai

import com.michaelflisar.toolbox.ai.history.AIChatHistoryStore
import com.michaelflisar.toolbox.ai.history.AIChatSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

internal class DemoAIChatHistoryStore : AIChatHistoryStore {
    private val sessions = MutableStateFlow(emptyList<AIChatSession>())

    override fun observeSessions(includeArchived: Boolean): Flow<List<AIChatSession>> =
        sessions.map { current ->
            current
                .filter { includeArchived || !it.archived }
                .sortedByDescending(AIChatSession::updatedAtMillis)
        }

    override suspend fun save(session: AIChatSession) {
        sessions.update { current ->
            (current.filterNot { it.id == session.id } + session)
                .sortedByDescending(AIChatSession::updatedAtMillis)
        }
    }

    override suspend fun setArchived(sessionId: String, archived: Boolean) {
        sessions.update { current ->
            current.map { session ->
                if (session.id == sessionId) session.copy(archived = archived) else session
            }
        }
    }

    override suspend fun delete(sessionId: String) {
        sessions.update { current -> current.filterNot { it.id == sessionId } }
    }

    override suspend fun deleteAll() {
        sessions.value = emptyList()
    }
}
