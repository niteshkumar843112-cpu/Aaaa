package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chats")
data class ChatEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val isGroup: Boolean = false,
    val avatarColorHex: Long = 0xFF066744,
    val avatarInitials: String = "IN",
    val lastMessage: String = "",
    val lastTimestamp: Long = System.currentTimeMillis(),
    val unreadCount: Int = 0,
    val isPinned: Boolean = false,
    val isMuted: Boolean = false,
    val isBlocked: Boolean = false,
    val memberCount: Int = 1,
    val aboutOrBio: String = "Hey there! I am using WhatsApp 0.2 Indian."
)

enum class MessageType {
    TEXT, IMAGE, VIDEO, VOICE
}

enum class MessageStatus {
    SENT, DELIVERED, READ
}

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val chatId: Long,
    val senderName: String,
    val isFromMe: Boolean,
    val content: String,
    val type: String = MessageType.TEXT.name,
    val mediaUri: String? = null,
    val voiceDurationSec: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = MessageStatus.READ.name
)

@Entity(tableName = "status_stories")
data class StatusStoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val authorName: String,
    val avatarColorHex: Long = 0xFF066744,
    val caption: String,
    val mediaUri: String? = null,
    val backgroundColorHex: Long = 0xFF066744,
    val timestamp: Long = System.currentTimeMillis(),
    val isViewed: Boolean = false,
    val isMine: Boolean = false
)

enum class CallDirection {
    INCOMING, OUTGOING, MISSED
}

@Entity(tableName = "call_logs")
data class CallLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val contactName: String,
    val avatarColorHex: Long = 0xFF066744,
    val isVideoCall: Boolean = false,
    val direction: String = CallDirection.OUTGOING.name,
    val durationSec: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val targetName: String,
    val reason: String,
    val timestamp: Long = System.currentTimeMillis()
)
