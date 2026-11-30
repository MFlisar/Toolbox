package com.michaelflisar.toolbox.ai.history.room

import androidx.room.Entity
import androidx.room.PrimaryKey

/** A persisted chat session row for the optional Room-backed history store. */
@Entity(tableName = "ai_chat_sessions")
data class AIChatHistoryEntity(
    @PrimaryKey val id: String,
    val title: String,
    val messagesJson: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val archived: Boolean,
)
