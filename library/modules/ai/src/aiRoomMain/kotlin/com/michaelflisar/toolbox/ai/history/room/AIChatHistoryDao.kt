package com.michaelflisar.toolbox.ai.history.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Register [AIChatHistoryEntity] in the app database and expose this DAO from that database.
 * This optional adapter is available on targets supported by the Room module.
 */
@Dao
interface AIChatHistoryDao {
    @Query(
        """
        SELECT * FROM ai_chat_sessions
        WHERE archived = 0 OR :includeArchived = 1
        ORDER BY updatedAtMillis DESC
        """
    )
    fun observeSessions(includeArchived: Boolean): Flow<List<AIChatHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(session: AIChatHistoryEntity)

    @Query("UPDATE ai_chat_sessions SET archived = :archived WHERE id = :sessionId")
    suspend fun setArchived(sessionId: String, archived: Boolean)

    @Query("DELETE FROM ai_chat_sessions WHERE id = :sessionId")
    suspend fun delete(sessionId: String)

    @Query("DELETE FROM ai_chat_sessions")
    suspend fun deleteAll()
}
