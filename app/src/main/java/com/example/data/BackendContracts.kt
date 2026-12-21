package com.example.data

import kotlinx.coroutines.flow.Flow

/**
 * Explicit backend connection state. No fake/mock records are ever emitted.
 */
sealed interface BackendStatus {
  data object NotConfigured : BackendStatus
  data object Connected : BackendStatus
  data class Error(val message: String) : BackendStatus
}

data class UserProfile(
  val uid: String,
  val uniqueId: String,
  val displayName: String,
  val phoneMasked: String?,
  val photoUrl: String?,
  val lastSeenEpochMs: Long?,
  val online: Boolean,
)

data class ChatSummary(
  val conversationId: String,
  val peerUid: String,
  val peerName: String,
  val peerPhotoUrl: String?,
  val lastMessageText: String,
  val lastMessageTimestampMs: Long,
  val unreadCount: Int,
)

data class CallLogEntry(
  val callId: String,
  val peerUid: String,
  val peerName: String,
  val isVideo: Boolean,
  val isMissed: Boolean,
  val isOutgoing: Boolean,
  val durationSeconds: Long,
  val startedAtMs: Long,
)

/**
 * Repository contracts ready to wire to Firebase Auth, Cloud Firestore,
 * Firebase Storage, FCM, and WebRTC signaling once the user configures Firebase.
 */
interface MessagingBackend {
  val status: BackendStatus
  fun observeConversations(): Flow<List<ChatSummary>>
  fun observeCallHistory(): Flow<List<CallLogEntry>>
  fun observeContacts(): Flow<List<UserProfile>>
  suspend fun searchUsersByIdOrPhone(query: String): Result<List<UserProfile>>
}
