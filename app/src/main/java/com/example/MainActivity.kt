package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.localization.stringsFor
import com.example.ui.MainViewModel
import com.example.ui.screens.ActiveCallOverlay
import com.example.ui.screens.CallsScreen
import com.example.ui.screens.ChatDetailScreen
import com.example.ui.screens.ChatsScreen
import com.example.ui.screens.NewChatDialog
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatusScreen
import com.example.ui.theme.WhatsAppIndianTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()

            WhatsAppIndianTheme(darkTheme = settings.isDarkMode) {
                WhatsAppIndianRoot(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhatsAppIndianRoot(viewModel: MainViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val allChats by viewModel.allChats.collectAsStateWithLifecycle()
    val filteredChats by viewModel.filteredChats.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val chatFilter by viewModel.chatFilter.collectAsStateWithLifecycle()
    val activeChat by viewModel.activeChat.collectAsStateWithLifecycle()
    val activeMessages by viewModel.activeMessages.collectAsStateWithLifecycle()
    val stories by viewModel.stories.collectAsStateWithLifecycle()
    val callLogs by viewModel.callLogs.collectAsStateWithLifecycle()
    val activeCall by viewModel.activeCall.collectAsStateWithLifecycle()

    val strings = remember(settings.languageCode) { stringsFor(settings.languageCode) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showNewChatDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        val currentChat = activeChat
        if (currentChat != null) {
            ChatDetailScreen(
                chat = currentChat,
                messages = activeMessages,
                isDarkMode = settings.isDarkMode,
                readReceiptsEnabled = settings.readReceiptsEnabled,
                strings = strings,
                voiceHelper = viewModel.voiceHelper,
                onBack = { viewModel.closeChat() },
                onSendText = { text -> viewModel.sendTextMessage(currentChat, text) },
                onSendMedia = { uri, isVideo -> viewModel.sendMediaMessage(currentChat, uri, isVideo) },
                onSendVoice = { path, dur -> viewModel.sendVoiceMessage(currentChat, path, dur) },
                onStartVoiceCall = {
                    viewModel.startCall(currentChat.name, currentChat.avatarColorHex, isVideo = false)
                },
                onStartVideoCall = {
                    viewModel.startCall(currentChat.name, currentChat.avatarColorHex, isVideo = true)
                },
                onToggleBlock = { viewModel.toggleBlock(currentChat) },
                onTogglePin = { viewModel.togglePin(currentChat) },
                onReport = { reason -> viewModel.reportContact(currentChat.name, reason) },
                onDeleteChat = { viewModel.deleteChat(currentChat.id) }
            )
        } else {
            Scaffold(
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                text = strings.appTitle,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        actions = {
                            TextButton(
                                onClick = {
                                    val nextLang = if (settings.languageCode == "en") "hi" else "en"
                                    viewModel.setLanguage(nextLang)
                                },
                                modifier = Modifier.testTag("quick_language_toggle")
                            ) {
                                Text(
                                    text = if (settings.languageCode == "en") "हिन्दी" else "EN",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            IconButton(
                                onClick = { viewModel.setDarkMode(!settings.isDarkMode) },
                                modifier = Modifier.testTag("quick_dark_mode_toggle")
                            ) {
                                Icon(
                                    imageVector = if (settings.isDarkMode) Icons.Filled.LightMode
                                    else Icons.Filled.DarkMode,
                                    contentDescription = strings.darkMode,
                                    tint = Color.White
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    )
                },
                floatingActionButton = {
                    if (selectedTab == 0) {
                        FloatingActionButton(
                            onClick = { showNewChatDialog = true },
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = Color.White,
                            modifier = Modifier.testTag("new_chat_fab")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AddComment,
                                contentDescription = strings.newChat
                            )
                        }
                    }
                },
                bottomBar = {
                    NavigationBar {
                        NavigationBarItem(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            icon = { Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = strings.tabChats) },
                            label = { Text(strings.tabChats) },
                            modifier = Modifier.testTag("nav_chats")
                        )
                        NavigationBarItem(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            icon = { Icon(Icons.Filled.AutoAwesome, contentDescription = strings.tabStatus) },
                            label = { Text(strings.tabStatus) },
                            modifier = Modifier.testTag("nav_status")
                        )
                        NavigationBarItem(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            icon = { Icon(Icons.Filled.Call, contentDescription = strings.tabCalls) },
                            label = { Text(strings.tabCalls) },
                            modifier = Modifier.testTag("nav_calls")
                        )
                        NavigationBarItem(
                            selected = selectedTab == 3,
                            onClick = { selectedTab = 3 },
                            icon = { Icon(Icons.Filled.Settings, contentDescription = strings.tabSettings) },
                            label = { Text(strings.tabSettings) },
                            modifier = Modifier.testTag("nav_settings")
                        )
                    }
                }
            ) { innerPadding ->
                val contentModifier = Modifier.padding(innerPadding)
                when (selectedTab) {
                    0 -> ChatsScreen(
                        chats = filteredChats,
                        searchQuery = searchQuery,
                        activeFilter = chatFilter,
                        strings = strings,
                        onSearchChange = viewModel::setSearchQuery,
                        onFilterChange = viewModel::setChatFilter,
                        onChatClick = { viewModel.openChat(it.id) },
                        modifier = contentModifier
                    )
                    1 -> StatusScreen(
                        stories = stories,
                        userName = settings.userName,
                        strings = strings,
                        onAddStory = viewModel::addStory,
                        onStoryViewed = viewModel::markStoryViewed,
                        modifier = contentModifier
                    )
                    2 -> CallsScreen(
                        callLogs = callLogs,
                        strings = strings,
                        onCallClick = { name, color, isVideo ->
                            viewModel.startCall(name, color, isVideo)
                        },
                        modifier = contentModifier
                    )
                    3 -> SettingsScreen(
                        settings = settings,
                        blockedCount = allChats.count { it.isBlocked },
                        strings = strings,
                        onToggleDarkMode = viewModel::setDarkMode,
                        onSelectLanguage = viewModel::setLanguage,
                        onToggleNotifications = viewModel::setNotificationsEnabled,
                        onToggleMessageSound = viewModel::setMessageSoundEnabled,
                        onToggleReadReceipts = viewModel::setReadReceiptsEnabled,
                        onSelectLastSeen = viewModel::setLastSeenPrivacy,
                        onToggleAppLock = viewModel::setAppLockEnabled,
                        onUpdateProfile = viewModel::updateProfile,
                        modifier = contentModifier
                    )
                }
            }
        }

        activeCall?.let { call ->
            ActiveCallOverlay(
                callState = call,
                strings = strings,
                onEndCall = { viewModel.endCall() }
            )
        }
    }

    if (showNewChatDialog) {
        NewChatDialog(
            strings = strings,
            onDismiss = { showNewChatDialog = false },
            onCreate = { name, isGroup, count ->
                showNewChatDialog = false
                viewModel.createNewChat(name, isGroup, count)
            }
        )
    }
}
