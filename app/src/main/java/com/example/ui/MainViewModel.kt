package com.example.ui

import android.app.Application
import android.content.Context
import android.media.AudioManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.AppPreferencesRepository
import com.example.data.NetworkMonitor
import com.example.data.UserPreferences
import com.example.data.VoiceTestRecorder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab {
  CHATS,
  CALLS,
  CONTACTS,
  SETTINGS,
}

sealed interface AppDestination {
  data object Splash : AppDestination
  data object Welcome : AppDestination
  data object Main : AppDestination
  data object CameraCheck : AppDestination
  data object SetupGuide : AppDestination
  data object AdminPanel : AppDestination
}

data class VoiceTestUiState(
  val isRecording: Boolean = false,
  val isPlaying: Boolean = false,
  val hasClip: Boolean = false,
  val errorMessage: String? = null,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
  private val prefsRepo = AppPreferencesRepository(application)
  private val networkMonitor = NetworkMonitor(application)
  private val voiceRecorder = VoiceTestRecorder(application)
  private val audioManager = application.getSystemService(Context.AUDIO_SERVICE) as AudioManager

  val preferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000L),
    initialValue = UserPreferences(),
  )

  val isOnline: StateFlow<Boolean> = networkMonitor.isOnline.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000L),
    initialValue = true,
  )

  private val _destination = MutableStateFlow<AppDestination>(AppDestination.Splash)
  val destination: StateFlow<AppDestination> = _destination.asStateFlow()
  private var previousDestination: AppDestination = AppDestination.Main

  private val _activeTab = MutableStateFlow(MainTab.CHATS)
  val activeTab: StateFlow<MainTab> = _activeTab.asStateFlow()

  private val _voiceState = MutableStateFlow(VoiceTestUiState(hasClip = voiceRecorder.hasClip()))
  val voiceState: StateFlow<VoiceTestUiState> = _voiceState.asStateFlow()

  private val _speakerOn = MutableStateFlow(false)
  val speakerOn: StateFlow<Boolean> = _speakerOn.asStateFlow()

  fun finishSplash(hasEnteredApp: Boolean) {
    if (_destination.value == AppDestination.Splash) {
      _destination.value = if (hasEnteredApp) AppDestination.Main else AppDestination.Welcome
    }
  }

  fun enterApp() {
    viewModelScope.launch { prefsRepo.setHasEnteredApp(true) }
    _destination.value = AppDestination.Main
  }

  fun selectTab(tab: MainTab) {
    _activeTab.value = tab
  }

  fun openCameraCheck() {
    previousDestination = _destination.value
    _destination.value = AppDestination.CameraCheck
  }

  fun openSetupGuide() {
    previousDestination = _destination.value
    _destination.value = AppDestination.SetupGuide
  }

  fun openAdminPanel() {
    previousDestination = _destination.value
    _destination.value = AppDestination.AdminPanel
  }

  fun navigateBackFromSubscreen() {
    val current = _destination.value
    if (current == AppDestination.CameraCheck || current == AppDestination.SetupGuide || current == AppDestination.AdminPanel) {
      _destination.value = if (previousDestination == AppDestination.Welcome) {
        AppDestination.Welcome
      } else {
        AppDestination.Main
      }
      if (current == AppDestination.CameraCheck && _speakerOn.value) {
        setSpeakerMode(false)
      }
    }
  }

  fun setSpeakerMode(enabled: Boolean) {
    _speakerOn.value = enabled
    try {
      audioManager.mode = if (enabled) AudioManager.MODE_IN_COMMUNICATION else AudioManager.MODE_NORMAL
      @Suppress("DEPRECATION")
      audioManager.isSpeakerphoneOn = enabled
    } catch (_: SecurityException) {
      // Restricted by device policy
    }
  }

  fun setLanguage(language: AppLanguage) {
    viewModelScope.launch { prefsRepo.setLanguage(language) }
  }

  fun setDarkMode(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setDarkMode(enabled) }
  }

  fun saveProfile(displayName: String, uniqueUserId: String) {
    viewModelScope.launch { prefsRepo.saveProfile(displayName, uniqueUserId) }
  }

  fun savePhotoUri(uri: String) {
    viewModelScope.launch { prefsRepo.savePhotoUri(uri) }
  }

  fun setShareLastSeen(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setShareLastSeen(enabled) }
  }

  fun setSendReadReceipts(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setSendReadReceipts(enabled) }
  }

  fun setAllowStrangerCalls(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setAllowStrangerCalls(enabled) }
  }

  fun setNotifMessages(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setNotifMessages(enabled) }
  }

  fun setNotifIncomingCalls(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setNotifIncomingCalls(enabled) }
  }

  fun setNotifMissedCalls(enabled: Boolean) {
    viewModelScope.launch { prefsRepo.setNotifMissedCalls(enabled) }
  }

  fun startVoiceRecording() {
    val result = voiceRecorder.startRecording()
    if (result.isSuccess) {
      _voiceState.update { it.copy(isRecording = true, isPlaying = false, errorMessage = null) }
    } else {
      _voiceState.update {
        it.copy(
          isRecording = false,
          errorMessage = result.exceptionOrNull()?.localizedMessage ?: "Recording failed",
        )
      }
    }
  }

  fun stopVoiceRecording() {
    voiceRecorder.stopRecording()
    _voiceState.update { it.copy(isRecording = false, hasClip = voiceRecorder.hasClip(), errorMessage = null) }
  }

  fun togglePlayVoiceClip() {
    if (_voiceState.value.isPlaying) {
      voiceRecorder.stopPlaying()
      _voiceState.update { it.copy(isPlaying = false) }
      return
    }
    val result = voiceRecorder.play {
      _voiceState.update { it.copy(isPlaying = false) }
    }
    if (result.isSuccess) {
      _voiceState.update { it.copy(isPlaying = true, errorMessage = null) }
    } else {
      _voiceState.update {
        it.copy(
          isPlaying = false,
          errorMessage = result.exceptionOrNull()?.localizedMessage ?: "Playback failed",
        )
      }
    }
  }

  fun clearVoiceClip() {
    voiceRecorder.clearClip()
    _voiceState.value = VoiceTestUiState(hasClip = false)
  }

  fun resetLocalData() {
    voiceRecorder.clearClip()
    _voiceState.value = VoiceTestUiState(hasClip = false)
    viewModelScope.launch { prefsRepo.clearAll() }
  }

  override fun onCleared() {
    voiceRecorder.release()
    if (_speakerOn.value) {
      setSpeakerMode(false)
    }
    super.onCleared()
  }
}
