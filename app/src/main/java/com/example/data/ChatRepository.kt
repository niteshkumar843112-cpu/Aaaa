package com.example.data

import kotlinx.coroutines.flow.Flow

class ChatRepository(private val dao: AppDao) {

    val chats: Flow<List<ChatEntity>> = dao.observeChats()
    val stories: Flow<List<StatusStoryEntity>> = dao.observeStories()
    val callLogs: Flow<List<CallLogEntity>> = dao.observeCallLogs()

    fun observeChat(chatId: Long): Flow<ChatEntity?> = dao.observeChat(chatId)
    fun observeMessages(chatId: Long): Flow<List<MessageEntity>> = dao.observeMessages(chatId)

    suspend fun seedInitialDataIfEmpty() {
        if (dao.getChatCount() > 0) return

        val now = System.currentTimeMillis()

        val aaravId = dao.insertChat(
            ChatEntity(
                name = "Aarav Sharma",
                isGroup = false,
                avatarColorHex = 0xFF066744,
                avatarInitials = "AS",
                lastMessage = "Namaste! Are we meeting at India Gate at 6?",
                lastTimestamp = now - 5 * 60_000,
                unreadCount = 2,
                isPinned = true,
                aboutOrBio = "Exploring Delhi | Coffee & Code"
            )
        )
        val familyId = dao.insertChat(
            ChatEntity(
                name = "Family Parivar",
                isGroup = true,
                avatarColorHex = 0xFFE67E22,
                avatarInitials = "FP",
                lastMessage = "Maa: Dinner is ready, come home soon!",
                lastTimestamp = now - 22 * 60_000,
                unreadCount = 3,
                isPinned = true,
                memberCount = 8,
                aboutOrBio = "Our loving Indian family group"
            )
        )
        val priyaId = dao.insertChat(
            ChatEntity(
                name = "Priya Verma",
                isGroup = false,
                avatarColorHex = 0xFF006A6A,
                avatarInitials = "PV",
                lastMessage = "Sent you the Diwali celebration photos!",
                lastTimestamp = now - 90 * 60_000,
                unreadCount = 0,
                aboutOrBio = "Mumbai | Designer"
            )
        )
        val techGroupId = dao.insertChat(
            ChatEntity(
                name = "Indian Android Devs",
                isGroup = true,
                avatarColorHex = 0xFF2E5A88,
                avatarInitials = "IA",
                lastMessage = "Rohan: Jetpack Compose 2026 release is super smooth!",
                lastTimestamp = now - 4 * 3600_000,
                unreadCount = 1,
                memberCount = 24,
                aboutOrBio = "Kotlin, Compose & Android Builders"
            )
        )

        // Seed messages for Aarav
        dao.insertMessage(
            MessageEntity(
                chatId = aaravId,
                senderName = "Aarav Sharma",
                isFromMe = false,
                content = "Hey! Chai pe milte hain aaj shaam?",
                timestamp = now - 12 * 60_000
            )
        )
        dao.insertMessage(
            MessageEntity(
                chatId = aaravId,
                senderName = "Me",
                isFromMe = true,
                content = "Haan bilkul! Let's catch up.",
                timestamp = now - 9 * 60_000
            )
        )
        dao.insertMessage(
            MessageEntity(
                chatId = aaravId,
                senderName = "Aarav Sharma",
                isFromMe = false,
                content = "Namaste! Are we meeting at India Gate at 6?",
                timestamp = now - 5 * 60_000
            )
        )

        // Seed messages for Family Parivar
        dao.insertMessage(
            MessageEntity(
                chatId = familyId,
                senderName = "Papa",
                isFromMe = false,
                content = "Good morning everyone! Have a wonderful day.",
                timestamp = now - 120 * 60_000
            )
        )
        dao.insertMessage(
            MessageEntity(
                chatId = familyId,
                senderName = "Maa",
                isFromMe = false,
                content = "Dinner is ready, come home soon!",
                timestamp = now - 22 * 60_000
            )
        )

        // Seed messages for Priya & Tech Group
        dao.insertMessage(
            MessageEntity(
                chatId = priyaId,
                senderName = "Priya Verma",
                isFromMe = false,
                content = "Sent you the Diwali celebration photos!",
                timestamp = now - 90 * 60_000
            )
        )
        dao.insertMessage(
            MessageEntity(
                chatId = techGroupId,
                senderName = "Rohan",
                isFromMe = false,
                content = "Jetpack Compose 2026 release is super smooth!",
                timestamp = now - 4 * 3600_000
            )
        )

        // Seed Status Stories
        dao.insertStory(
            StatusStoryEntity(
                authorName = "Aarav Sharma",
                avatarColorHex = 0xFF066744,
                caption = "Evening chai at Connaught Place!",
                backgroundColorHex = 0xFF066744,
                timestamp = now - 45 * 60_000,
                isViewed = false
            )
        )
        dao.insertStory(
            StatusStoryEntity(
                authorName = "Priya Verma",
                avatarColorHex = 0xFF006A6A,
                caption = "Marine Drive sunset vibes",
                backgroundColorHex = 0xFFE67E22,
                timestamp = now - 3 * 3600_000,
                isViewed = false
            )
        )
        dao.insertStory(
            StatusStoryEntity(
                authorName = "Rohan Patel",
                avatarColorHex = 0xFF2E5A88,
                caption = "Shipping WhatsApp 0.2 Indian today!",
                backgroundColorHex = 0xFF2E5A88,
                timestamp = now - 6 * 3600_000,
                isViewed = true
            )
        )

        // Seed Call Logs
        dao.insertCallLog(
            CallLogEntity(
                contactName = "Aarav Sharma",
                avatarColorHex = 0xFF066744,
                isVideoCall = false,
                direction = CallDirection.INCOMING.name,
                durationSec = 185,
                timestamp = now - 40 * 60_000
            )
        )
        dao.insertCallLog(
            CallLogEntity(
                contactName = "Priya Verma",
                avatarColorHex = 0xFF006A6A,
                isVideoCall = true,
                direction = CallDirection.OUTGOING.name,
                durationSec = 420,
                timestamp = now - 3 * 3600_000
            )
        )
        dao.insertCallLog(
            CallLogEntity(
                contactName = "Family Parivar",
                avatarColorHex = 0xFFE67E22,
                isVideoCall = true,
                direction = CallDirection.MISSED.name,
                durationSec = 0,
                timestamp = now - 8 * 3600_000
            )
        )
    }

    suspend fun createChat(name: String, isGroup: Boolean, memberCount: Int): Long {
        val initials = name.trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "IN" }
        val colors = listOf(0xFF066744, 0xFFE67E22, 0xFF006A6A, 0xFF2E5A88, 0xFF7B3E19)
        val chosenColor = colors[(name.length) % colors.size]
        return dao.insertChat(
            ChatEntity(
                name = name.trim(),
                isGroup = isGroup,
                avatarColorHex = chosenColor,
                avatarInitials = initials,
                lastMessage = if (isGroup) "Group created" else "Say Namaste!",
                lastTimestamp = System.currentTimeMillis(),
                memberCount = if (isGroup) memberCount.coerceAtLeast(2) else 1
            )
        )
    }

    suspend fun sendMessage(
        chat: ChatEntity,
        senderName: String,
        content: String,
        type: MessageType = MessageType.TEXT,
        mediaUri: String? = null,
        voiceDurationSec: Int = 0
    ) {
        val now = System.currentTimeMillis()
        dao.insertMessage(
            MessageEntity(
                chatId = chat.id,
                senderName = senderName,
                isFromMe = true,
                content = content,
                type = type.name,
                mediaUri = mediaUri,
                voiceDurationSec = voiceDurationSec,
                timestamp = now,
                status = MessageStatus.READ.name
            )
        )
        val preview = when (type) {
            MessageType.TEXT -> content
            MessageType.IMAGE -> "Photo"
            MessageType.VIDEO -> "Video"
            MessageType.VOICE -> "Voice message (${voiceDurationSec}s)"
        }
        dao.updateChat(
            chat.copy(
                lastMessage = preview,
                lastTimestamp = now,
                unreadCount = 0
            )
        )
    }

    suspend fun clearUnread(chatId: Long) = dao.clearUnread(chatId)
    suspend fun setBlocked(chatId: Long, blocked: Boolean) = dao.setBlocked(chatId, blocked)
    suspend fun setPinned(chatId: Long, pinned: Boolean) = dao.setPinned(chatId, pinned)
    suspend fun deleteChat(chatId: Long) {
        dao.deleteMessagesForChat(chatId)
        dao.deleteChat(chatId)
    }

    suspend fun addStory(
        authorName: String,
        caption: String,
        mediaUri: String?,
        backgroundColorHex: Long
    ) {
        dao.insertStory(
            StatusStoryEntity(
                authorName = authorName,
                avatarColorHex = 0xFF066744,
                caption = caption,
                mediaUri = mediaUri,
                backgroundColorHex = backgroundColorHex,
                timestamp = System.currentTimeMillis(),
                isViewed = false,
                isMine = true
            )
        )
    }

    suspend fun markStoryViewed(storyId: Long) = dao.markStoryViewed(storyId)

    suspend fun logCall(contactName: String, avatarColorHex: Long, isVideo: Boolean, durationSec: Int) {
        dao.insertCallLog(
            CallLogEntity(
                contactName = contactName,
                avatarColorHex = avatarColorHex,
                isVideoCall = isVideo,
                direction = CallDirection.OUTGOING.name,
                durationSec = durationSec,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun submitReport(targetName: String, reason: String) {
        dao.insertReport(
            ReportEntity(
                targetName = targetName,
                reason = reason.trim().ifBlank { "Inappropriate content" }
            )
        )
    }
}
