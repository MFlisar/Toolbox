package com.michaelflisar.toolbox.ai.history.room

import com.michaelflisar.toolbox.ai.chat.AIChatMessage
import com.michaelflisar.toolbox.ai.history.AIChatHistoryStore
import com.michaelflisar.toolbox.ai.history.AIChatSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString

/** Adapts the Room DAO to the common AI chat-history interface. */
class RoomAIChatHistoryStore(
    private val dao: AIChatHistoryDao,
    private val json: Json = Json { ignoreUnknownKeys = true },
) : AIChatHistoryStore {
    override fun observeSessions(includeArchived: Boolean): Flow<List<AIChatSession>> =
        dao.observeSessions(includeArchived).map { sessions ->
            sessions.map { it.toModel(json) }
        }

    override suspend fun save(session: AIChatSession) {
        dao.save(
            AIChatHistoryEntity(
                id = session.id,
                title = session.title,
                messagesJson = json.encodeToString<List<AIChatMessage>>(session.messages),
                createdAtMillis = session.createdAtMillis,
                updatedAtMillis = session.updatedAtMillis,
                archived = session.archived,
            )
        )
    }

    override suspend fun setArchived(sessionId: String, archived: Boolean) {
        dao.setArchived(sessionId, archived)
    }

    override suspend fun delete(sessionId: String) {
        dao.delete(sessionId)
    }

    override suspend fun deleteAll() {
        dao.deleteAll()
    }

    private fun AIChatHistoryEntity.toModel(json: Json) = AIChatSession(
        id = id,
        title = title,
        messages = json.decodeFromString<List<AIChatMessage>>(messagesJson),
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis,
        archived = archived,
    )
}
