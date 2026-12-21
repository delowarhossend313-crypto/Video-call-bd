package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.UserPreferences
import com.example.data.stringsFor
import com.example.ui.AppDestination
import com.example.ui.MainTab
import com.example.ui.MainViewModel
import com.example.ui.VoiceTestUiState
import com.example.ui.components.LanguageSwitchPill
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.CallsTab
import com.example.ui.screens.CameraCheckScreen
import com.example.ui.screens.ChatsTab
import com.example.ui.screens.ContactsTab
import com.example.ui.screens.SettingsTab
import com.example.ui.screens.SetupGuideScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.VideoCallBdTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      VideoCallBdApp()
    }
  }
}

private data class NavTabItem(
  val tab: MainTab,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

@Composable
fun VideoCallBdApp(
  viewModel: MainViewModel = viewModel(),
) {
  val preferences by viewModel.preferences.collectAsStateWithLifecycle()
  val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
  val destination by viewModel.destination.collectAsStateWithLifecycle()
  val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
  val voiceState by viewModel.voiceState.collectAsStateWithLifecycle()
  val speakerOn by viewModel.speakerOn.collectAsStateWithLifecycle()

  val strings = remember(preferences.language) { stringsFor(preferences.language) }

  VideoCallBdTheme(
    darkTheme = preferences.darkMode,
    isBengali = preferences.language == AppLanguage.BN,
  ) {
    Crossfade(targetState = destination, label = "rootDestination") { dest ->
      when (dest) {
        AppDestination.Splash -> SplashScreen(
          strings = strings,
          onFinished = { viewModel.finishSplash(preferences.hasEnteredApp) },
        )
        AppDestination.Welcome -> WelcomeScreen(
          strings = strings,
          language = preferences.language,
          onSelectLanguage = viewModel::setLanguage,
          onOpenSetupGuide = viewModel::openSetupGuide,
          onEnterApp = viewModel::enterApp,
        )
        AppDestination.CameraCheck -> CameraCheckScreen(
          strings = strings,
          speakerOn = speakerOn,
          onToggleSpeaker = viewModel::setSpeakerMode,
          onBack = viewModel::navigateBackFromSubscreen,
        )
        AppDestination.SetupGuide -> SetupGuideScreen(
          strings = strings,
          onBack = viewModel::navigateBackFromSubscreen,
        )
        AppDestination.AdminPanel -> AdminPanelScreen(
          strings = strings,
          onBack = viewModel::navigateBackFromSubscreen,
        )
        AppDestination.Main -> MainShell(
          strings = strings,
          preferences = preferences,
          isOnline = isOnline,
          activeTab = activeTab,
          voiceState = voiceState,
          onSelectTab = viewModel::selectTab,
          onSelectLanguage = viewModel::setLanguage,
          onToggleDarkMode = viewModel::setDarkMode,
          onSaveProfile = viewModel::saveProfile,
          onSavePhotoUri = viewModel::savePhotoUri,
          onToggleLastSeen = viewModel::setShareLastSeen,
          onToggleReadReceipts = viewModel::setSendReadReceipts,
          onToggleStrangerCalls = viewModel::setAllowStrangerCalls,
          onToggleNotifMessages = viewModel::setNotifMessages,
          onToggleNotifIncomingCalls = viewModel::setNotifIncomingCalls,
          onToggleNotifMissedCalls = viewModel::setNotifMissedCalls,
          onStartRecord = viewModel::startVoiceRecording,
          onStopRecord = viewModel::stopVoiceRecording,
          onTogglePlay = viewModel::togglePlayVoiceClip,
          onClearClip = viewModel::clearVoiceClip,
          onOpenCameraCheck = viewModel::openCameraCheck,
          onOpenSetupGuide = viewModel::openSetupGuide,
          onOpenAdminPanel = viewModel::openAdminPanel,
          onResetLocalData = viewModel::resetLocalData,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainShell(
  strings: AppStrings,
  preferences: UserPreferences,
  isOnline: Boolean,
  activeTab: MainTab,
  voiceState: VoiceTestUiState,
  onSelectTab: (MainTab) -> Unit,
  onSelectLanguage: (AppLanguage) -> Unit,
  onToggleDarkMode: (Boolean) -> Unit,
  onSaveProfile: (String, String) -> Unit,
  onSavePhotoUri: (String) -> Unit,
  onToggleLastSeen: (Boolean) -> Unit,
  onToggleReadReceipts: (Boolean) -> Unit,
  onToggleStrangerCalls: (Boolean) -> Unit,
  onToggleNotifMessages: (Boolean) -> Unit,
  onToggleNotifIncomingCalls: (Boolean) -> Unit,
  onToggleNotifMissedCalls: (Boolean) -> Unit,
  onStartRecord: () -> Unit,
  onStopRecord: () -> Unit,
  onTogglePlay: () -> Unit,
  onClearClip: () -> Unit,
  onOpenCameraCheck: () -> Unit,
  onOpenSetupGuide: () -> Unit,
  onOpenAdminPanel: () -> Unit,
  onResetLocalData: () -> Unit,
) {
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val showMessage: (String) -> Unit = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }

  val navItems = remember(strings) {
    listOf(
      NavTabItem(MainTab.CHATS, strings.tabChats, Icons.Rounded.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_chats"),
      NavTabItem(MainTab.CALLS, strings.tabCalls, Icons.Rounded.Call, Icons.Outlined.Call, "nav_calls"),
      NavTabItem(MainTab.CONTACTS, strings.tabContacts, Icons.Rounded.Group, Icons.Outlined.Group, "nav_contacts"),
      NavTabItem(MainTab.SETTINGS, strings.tabSettings, Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings"),
    )
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(snackbarHostState) },
      topBar = {
        TopAppBar(
          title = {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Image(
                painter = painterResource(R.drawable.img_launcher_logo_1797851184393),
                contentDescription = strings.logoContentDesc,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .size(32.dp)
                  .clip(RoundedCornerShape(10.dp)),
              )
              Text(text = strings.appName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
          },
          actions = {
            LanguageSwitchPill(
              current = preferences.language,
              onSelect = onSelectLanguage,
              modifier = Modifier.padding(end = 12.dp),
            )
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
          ),
        )
      },
      bottomBar = {
        if (!useRail) {
          NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
            navItems.forEach { item ->
              val selected = item.tab == activeTab
              NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(item.tab) },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = item.label,
                  )
                },
                label = { Text(item.label, maxLines = 1) },
                modifier = Modifier.testTag(item.testTag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (useRail) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxHeight(),
          ) {
            Spacer(Modifier.size(8.dp))
            navItems.forEach { item ->
              val selected = item.tab == activeTab
              NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(item.tab) },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = item.label,
                  )
                },
                label = { Text(item.label, maxLines = 1) },
                modifier = Modifier.testTag(item.testTag),
              )
            }
          }
          Spacer(Modifier.width(1.dp))
        }

        Box(modifier = Modifier.weight(1f)) {
          Crossfade(targetState = activeTab, label = "tabCrossfade") { tab ->
            when (tab) {
              MainTab.CHATS -> ChatsTab(
                strings, isOnline, voiceState, onStartRecord, onStopRecord, onTogglePlay, onClearClip, onOpenSetupGuide, showMessage
              )
              MainTab.CALLS -> CallsTab(strings, isOnline, onOpenCameraCheck, onOpenSetupGuide)
              MainTab.CONTACTS -> ContactsTab(strings, isOnline, onOpenSetupGuide, showMessage)
              MainTab.SETTINGS -> SettingsTab(
                strings, preferences, onSelectLanguage, onToggleDarkMode, onSaveProfile, onSavePhotoUri,
                onToggleLastSeen, onToggleReadReceipts, onToggleStrangerCalls,
                onToggleNotifMessages, onToggleNotifIncomingCalls, onToggleNotifMissedCalls,
                onOpenSetupGuide, onOpenAdminPanel, onResetLocalData, showMessage
              )
            }
          }
        }
      }
    }
  }
}
