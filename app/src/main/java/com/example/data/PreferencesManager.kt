package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "whatsapp_indian_prefs")

data class UserSettings(
    val isDarkMode: Boolean = false,
    val languageCode: String = "en",
    val notificationsEnabled: Boolean = true,
    val messageSoundEnabled: Boolean = true,
    val readReceiptsEnabled: Boolean = true,
    val lastSeenPrivacy: String = "Everyone",
    val appLockEnabled: Boolean = false,
    val userName: String = "Nitesh Kumar",
    val userAbout: String = "Jai Hind | Available on WhatsApp 0.2 Indian"
)

class PreferencesManager(private val context: Context) {
    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val LANGUAGE = stringPreferencesKey("language_code")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val MESSAGE_SOUND = booleanPreferencesKey("message_sound_enabled")
        val READ_RECEIPTS = booleanPreferencesKey("read_receipts_enabled")
        val LAST_SEEN = stringPreferencesKey("last_seen_privacy")
        val APP_LOCK = booleanPreferencesKey("app_lock_enabled")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_ABOUT = stringPreferencesKey("user_about")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            isDarkMode = prefs[Keys.DARK_MODE] ?: false,
            languageCode = prefs[Keys.LANGUAGE] ?: "en",
            notificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: true,
            messageSoundEnabled = prefs[Keys.MESSAGE_SOUND] ?: true,
            readReceiptsEnabled = prefs[Keys.READ_RECEIPTS] ?: true,
            lastSeenPrivacy = prefs[Keys.LAST_SEEN] ?: "Everyone",
            appLockEnabled = prefs[Keys.APP_LOCK] ?: false,
            userName = prefs[Keys.USER_NAME] ?: "Nitesh Kumar",
            userAbout = prefs[Keys.USER_ABOUT] ?: "Available on WhatsApp 0.2 Indian"
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setLanguage(code: String) {
        context.dataStore.edit { it[Keys.LANGUAGE] = code }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS] = enabled }
    }

    suspend fun setMessageSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MESSAGE_SOUND] = enabled }
    }

    suspend fun setReadReceiptsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.READ_RECEIPTS] = enabled }
    }

    suspend fun setLastSeenPrivacy(value: String) {
        context.dataStore.edit { it[Keys.LAST_SEEN] = value }
    }

    suspend fun setAppLockEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.APP_LOCK] = enabled }
    }

    suspend fun updateProfile(name: String, about: String) {
        context.dataStore.edit {
            it[Keys.USER_NAME] = name
            it[Keys.USER_ABOUT] = about
        }
    }
}
