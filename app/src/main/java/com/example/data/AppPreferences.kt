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

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "videocallbd_prefs")

data class UserPreferences(
  val language: AppLanguage = AppLanguage.EN,
  val darkMode: Boolean = false,
  val hasEnteredApp: Boolean = false,
  val displayName: String = "",
  val uniqueUserId: String = "",
  val photoUri: String = "",
  val shareLastSeen: Boolean = true,
  val sendReadReceipts: Boolean = true,
  val allowStrangerCalls: Boolean = false,
  val notifMessages: Boolean = true,
  val notifIncomingCalls: Boolean = true,
  val notifMissedCalls: Boolean = true,
)

class AppPreferencesRepository(private val context: Context) {

  private object Keys {
    val LANGUAGE = stringPreferencesKey("language")
    val DARK_MODE = booleanPreferencesKey("dark_mode")
    val HAS_ENTERED_APP = booleanPreferencesKey("has_entered_app")
    val DISPLAY_NAME = stringPreferencesKey("display_name")
    val UNIQUE_USER_ID = stringPreferencesKey("unique_user_id")
    val PHOTO_URI = stringPreferencesKey("photo_uri")
    val SHARE_LAST_SEEN = booleanPreferencesKey("share_last_seen")
    val SEND_READ_RECEIPTS = booleanPreferencesKey("send_read_receipts")
    val ALLOW_STRANGER_CALLS = booleanPreferencesKey("allow_stranger_calls")
    val NOTIF_MESSAGES = booleanPreferencesKey("notif_messages")
    val NOTIF_INCOMING_CALLS = booleanPreferencesKey("notif_incoming_calls")
    val NOTIF_MISSED_CALLS = booleanPreferencesKey("notif_missed_calls")
  }

  val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
    val langCode = prefs[Keys.LANGUAGE] ?: AppLanguage.EN.code
    UserPreferences(
      language = AppLanguage.entries.firstOrNull { it.code == langCode } ?: AppLanguage.EN,
      darkMode = prefs[Keys.DARK_MODE] ?: false,
      hasEnteredApp = prefs[Keys.HAS_ENTERED_APP] ?: false,
      displayName = prefs[Keys.DISPLAY_NAME] ?: "",
      uniqueUserId = prefs[Keys.UNIQUE_USER_ID] ?: "",
      photoUri = prefs[Keys.PHOTO_URI] ?: "",
      shareLastSeen = prefs[Keys.SHARE_LAST_SEEN] ?: true,
      sendReadReceipts = prefs[Keys.SEND_READ_RECEIPTS] ?: true,
      allowStrangerCalls = prefs[Keys.ALLOW_STRANGER_CALLS] ?: false,
      notifMessages = prefs[Keys.NOTIF_MESSAGES] ?: true,
      notifIncomingCalls = prefs[Keys.NOTIF_INCOMING_CALLS] ?: true,
      notifMissedCalls = prefs[Keys.NOTIF_MISSED_CALLS] ?: true,
    )
  }

  suspend fun setLanguage(language: AppLanguage) {
    context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
  }

  suspend fun setDarkMode(enabled: Boolean) {
    context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
  }

  suspend fun setHasEnteredApp(entered: Boolean) {
    context.dataStore.edit { it[Keys.HAS_ENTERED_APP] = entered }
  }

  suspend fun saveProfile(displayName: String, uniqueUserId: String) {
    context.dataStore.edit { prefs ->
      prefs[Keys.DISPLAY_NAME] = displayName.trim().take(40)
      prefs[Keys.UNIQUE_USER_ID] = uniqueUserId.trim().lowercase().replace(Regex("[^a-z0-9._-]"), "").take(24)
    }
  }

  suspend fun savePhotoUri(uri: String) {
    context.dataStore.edit { it[Keys.PHOTO_URI] = uri }
  }

  suspend fun setShareLastSeen(enabled: Boolean) {
    context.dataStore.edit { it[Keys.SHARE_LAST_SEEN] = enabled }
  }

  suspend fun setSendReadReceipts(enabled: Boolean) {
    context.dataStore.edit { it[Keys.SEND_READ_RECEIPTS] = enabled }
  }

  suspend fun setAllowStrangerCalls(enabled: Boolean) {
    context.dataStore.edit { it[Keys.ALLOW_STRANGER_CALLS] = enabled }
  }

  suspend fun setNotifMessages(enabled: Boolean) {
    context.dataStore.edit { it[Keys.NOTIF_MESSAGES] = enabled }
  }

  suspend fun setNotifIncomingCalls(enabled: Boolean) {
    context.dataStore.edit { it[Keys.NOTIF_INCOMING_CALLS] = enabled }
  }

  suspend fun setNotifMissedCalls(enabled: Boolean) {
    context.dataStore.edit { it[Keys.NOTIF_MISSED_CALLS] = enabled }
  }

  suspend fun clearAll() {
    context.dataStore.edit { it.clear() }
  }
}
