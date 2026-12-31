package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CallLogEntity
import com.example.data.ChatEntity
import com.example.data.ChatRepository
import com.example.data.MessageEntity
import com.example.data.MessageType
import com.example.data.PreferencesManager
import com.example.data.StatusStoryEntity
import com.example.data.UserSettings
import com.example.media.VoiceAudioHelper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ChatFilter {
    ALL, UNREAD, GROUPS
}

data class ActiveCallState(
    val contactName: String,
    val avatarColorHex: Long,
    val isVideoCall: Boolean,
    val startTimeMs: Long = System.currentTimeMillis()
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val repository = ChatRepository(db.appDao())
    private val preferences = PreferencesManager(application)
    val voiceHelper = VoiceAudioHelper(application)

    val settings: StateFlow<UserSettings> = preferences.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _chatFilter = MutableStateFlow(ChatFilter.ALL)
    val chatFilter: StateFlow<ChatFilter> = _chatFilter.asStateFlow()

    val allChats: StateFlow<List<ChatEntity>> = repository.chats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredChats: StateFlow<List<ChatEntity>> = combine(
        repository.chats,
        _searchQuery,
        _chatFilter
    ) { chats, query, filter ->
        chats.filter { chat ->
            val matchesQuery = query.isBlank() ||
                chat.name.contains(query, ignoreCase = true) ||
                chat.lastMessage.contains(query, ignoreCase = true)
            val matchesFilter = when (filter) {
                ChatFilter.ALL -> true
                ChatFilter.UNREAD -> chat.unreadCount > 0
                ChatFilter.GROUPS -> chat.isGroup
            }
            matchesQuery && matchesFilter
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedChatId = MutableStateFlow<Long?>(null)
    val selectedChatId: StateFlow<Long?> = _selectedChatId.asStateFlow()

    val activeChat: StateFlow<ChatEntity?> = _selectedChatId
        .flatMapLatest { id -> if (id == null) flowOf(null) else repository.observeChat(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val activeMessages: StateFlow<List<MessageEntity>> = _selectedChatId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.observeMessages(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val stories: StateFlow<List<StatusStoryEntity>> = repository.stories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val callLogs: StateFlow<List<CallLogEntity>> = repository.callLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeCall = MutableStateFlow<ActiveCallState?>(null)
    val activeCall: StateFlow<ActiveCallState?> = _activeCall.asStateFlow()

    init {
        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setChatFilter(filter: ChatFilter) {
        _chatFilter.value = filter
    }

    fun openChat(chatId: Long) {
        _selectedChatId.value = chatId
        viewModelScope.launch {
            repository.clearUnread(chatId)
        }
    }

    fun closeChat() {
        voiceHelper.stopPlayback()
        _selectedChatId.value = null
    }

    fun createNewChat(name: String, isGroup: Boolean, memberCount: Int = 2) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val newId = repository.createChat(name, isGroup, memberCount)
            _selectedChatId.value = newId
        }
    }

    fun sendTextMessage(chat: ChatEntity, text: String) {
        if (text.isBlank() || chat.isBlocked) return
        viewModelScope.launch {
            repository.sendMessage(
                chat = chat,
                senderName = settings.value.userName,
                content = text.trim(),
                type = MessageType.TEXT
            )
        }
    }

    fun sendMediaMessage(chat: ChatEntity, uri: String, isVideo: Boolean) {
        if (chat.isBlocked) return
        viewModelScope.launch {
            repository.sendMessage(
                chat = chat,
                senderName = settings.value.userName,
                content = if (isVideo) "Video" else "Photo",
                type = if (isVideo) MessageType.VIDEO else MessageType.IMAGE,
                mediaUri = uri
            )
        }
    }

    fun sendVoiceMessage(chat: ChatEntity, filePath: String?, durationSec: Int) {
        if (chat.isBlocked) return
        viewModelScope.launch {
            repository.sendMessage(
                chat = chat,
                senderName = settings.value.userName,
                content = "Voice message",
                type = MessageType.VOICE,
                mediaUri = filePath,
                voiceDurationSec = durationSec
            )
        }
    }

    fun toggleBlock(chat: ChatEntity) {
        viewModelScope.launch {
            repository.setBlocked(chat.id, !chat.isBlocked)
        }
    }

    fun togglePin(chat: ChatEntity) {
        viewModelScope.launch {
            repository.setPinned(chat.id, !chat.isPinned)
        }
    }

    fun deleteChat(chatId: Long) {
        viewModelScope.launch {
            if (_selectedChatId.value == chatId) _selectedChatId.value = null
            repository.deleteChat(chatId)
        }
    }

    fun reportContact(targetName: String, reason: String) {
        viewModelScope.launch {
            repository.submitReport(targetName, reason)
        }
    }

    fun addStory(caption: String, mediaUri: String?, bgColorHex: Long) {
        viewModelScope.launch {
            repository.addStory(
                authorName = settings.value.userName,
                caption = caption.ifBlank { "Shared a moment" },
                mediaUri = mediaUri,
                backgroundColorHex = bgColorHex
            )
        }
    }

    fun markStoryViewed(storyId: Long) {
        viewModelScope.launch {
            repository.markStoryViewed(storyId)
        }
    }

    fun startCall(contactName: String, avatarColorHex: Long, isVideo: Boolean) {
        _activeCall.value = ActiveCallState(
            contactName = contactName,
            avatarColorHex = avatarColorHex,
            isVideoCall = isVideo
        )
    }

    fun endCall() {
        val call = _activeCall.value ?: return
        val durationSec = (((System.currentTimeMillis() - call.startTimeMs) / 1000L).toInt()).coerceAtLeast(1)
        _activeCall.value = null
        viewModelScope.launch {
            repository.logCall(call.contactName, call.avatarColorHex, call.isVideoCall, durationSec)
        }
    }

    // Settings updates
    fun setDarkMode(enabled: Boolean) { viewModelScope.launch { preferences.setDarkMode(enabled) } }
    fun setLanguage(code: String) { viewModelScope.launch { preferences.setLanguage(code) } }
    fun setNotificationsEnabled(enabled: Boolean) { viewModelScope.launch { preferences.setNotificationsEnabled(enabled) } }
    fun setMessageSoundEnabled(enabled: Boolean) { viewModelScope.launch { preferences.setMessageSoundEnabled(enabled) } }
    fun setReadReceiptsEnabled(enabled: Boolean) { viewModelScope.launch { preferences.setReadReceiptsEnabled(enabled) } }
    fun setLastSeenPrivacy(value: String) { viewModelScope.launch { preferences.setLastSeenPrivacy(value) } }
    fun setAppLockEnabled(enabled: Boolean) { viewModelScope.launch { preferences.setAppLockEnabled(enabled) } }
    fun updateProfile(name: String, about: String) { viewModelScope.launch { preferences.updateProfile(name, about) } }

    override fun onCleared() {
        super.onCleared()
        voiceHelper.release()
    }
}
