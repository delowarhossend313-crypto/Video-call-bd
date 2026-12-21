package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.SettingsEthernet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.UserPreferences
import com.example.ui.components.LanguageSwitchPill
import com.example.ui.components.ProfileAvatar
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandRed

@Composable
fun SettingsTab(
  strings: AppStrings,
  preferences: UserPreferences,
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
  onOpenSetupGuide: () -> Unit,
  onOpenAdminPanel: () -> Unit,
  onResetLocalData: () -> Unit,
  onShowMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  var showEditDialog by remember { mutableStateOf(false) }
  var showResetDialog by remember { mutableStateOf(false) }

  var hasNotifPermission by remember {
    mutableStateOf(
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
          PackageManager.PERMISSION_GRANTED
      } else {
        true
      }
    )
  }

  val notifPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted -> hasNotifPermission = granted }

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      onSavePhotoUri(uri.toString())
      onShowMessage(strings.photoUpdatedSnack)
    }
  }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 600.dp),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        SectionHeader(strings.profileSectionTitle)
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              ProfileAvatar(
                photoUri = preferences.photoUri,
                displayName = preferences.displayName,
                contentDescription = strings.profileAvatarContentDesc,
                size = 64.dp,
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = preferences.displayName.ifBlank { strings.notSetYet },
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                  fontWeight = FontWeight.Bold,
                )
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text(
                    text = if (preferences.uniqueUserId.isNotBlank()) {
                      "@${preferences.uniqueUserId}"
                    } else {
                      "${strings.uniqueIdLabel}: ${strings.notSetYet}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  if (preferences.uniqueUserId.isNotBlank()) {
                    IconButton(
                      onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("user_id", preferences.uniqueUserId))
                        onShowMessage(strings.idCopiedSnack)
                      },
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = strings.copyIdButton,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                      )
                    }
                  }
                }
              }
            }
            Text(
              text = strings.localProfileNote,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Button(
                onClick = { showEditDialog = true },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue, contentColor = Color.White),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("edit_profile_button"),
              ) {
                Icon(imageVector = Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text(strings.editProfile, maxLines = 1)
              }
              OutlinedButton(
                onClick = {
                  photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                  )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("change_photo_button"),
              ) {
                Text(strings.changePhoto, maxLines = 1)
              }
            }
          }
        }
      }

      item {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Icon(imageVector = Icons.Rounded.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(text = strings.languageTitle, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
              }
              LanguageSwitchPill(current = preferences.language, onSelect = onSelectLanguage)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SettingsSwitchRow(
              icon = Icons.Rounded.DarkMode,
              title = strings.darkModeTitle,
              subtitle = strings.darkModeSubtitle,
              checked = preferences.darkMode,
              onCheckedChange = onToggleDarkMode,
              testTag = "dark_mode_switch",
            )
          }
        }
      }

      item {
        SectionHeader(strings.privacySectionTitle)
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column {
            SimpleSwitchRow(strings.privacyLastSeen, preferences.shareLastSeen, onToggleLastSeen, "privacy_last_seen_switch")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SimpleSwitchRow(strings.privacyReadReceipts, preferences.sendReadReceipts, onToggleReadReceipts, "privacy_read_receipts_switch")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SimpleSwitchRow(strings.privacyAllowStrangerCalls, preferences.allowStrangerCalls, onToggleStrangerCalls, "privacy_stranger_calls_switch")
          }
        }
      }

      item {
        SectionHeader(strings.notificationsSectionTitle)
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = !hasNotifPermission) {
                  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                  }
                }
                .padding(horizontal = 16.dp, vertical = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
              ) {
                Icon(
                  imageVector = Icons.Rounded.NotificationsActive,
                  contentDescription = null,
                  tint = if (hasNotifPermission) BrandGreen else MaterialTheme.colorScheme.primary,
                )
                Text(text = strings.notifSystemPermission, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
              }
              Text(
                text = if (hasNotifPermission) strings.notifGranted else strings.notifNotGranted,
                style = MaterialTheme.typography.labelMedium,
                color = if (hasNotifPermission) BrandGreen else MaterialTheme.colorScheme.primary,
              )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SimpleSwitchRow(strings.notifMessages, preferences.notifMessages, onToggleNotifMessages, "notif_messages_switch")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SimpleSwitchRow(strings.notifIncomingCalls, preferences.notifIncomingCalls, onToggleNotifIncomingCalls, "notif_calls_switch")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SimpleSwitchRow(strings.notifMissedCalls, preferences.notifMissedCalls, onToggleNotifMissedCalls, "notif_missed_switch")
          }
        }
      }

      item {
        SectionHeader(strings.securitySectionTitle)
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column {
            NavigationRow(Icons.Rounded.Block, strings.blockedUsersTitle, strings.blockedUsersEmpty, { onShowMessage(strings.blockedUsersEmpty) }, "blocked_users_row")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            NavigationRow(Icons.Rounded.SettingsEthernet, strings.setupScreenTitle, strings.statusNotConfigured, onOpenSetupGuide, "settings_setup_guide_row")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            NavigationRow(Icons.Rounded.AdminPanelSettings, strings.adminPanelTitle, strings.adminPanelSubtitle, onOpenAdminPanel, "settings_admin_panel_row")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            NavigationRow(Icons.Rounded.DeleteForever, strings.deleteLocalDataTitle, strings.deleteLocalDataSubtitle, { showResetDialog = true }, "reset_local_data_row", BrandRed)
          }
        }
      }

      item {
        Text(
          text = strings.appVersionLabel,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        )
      }
    }
  }

  if (showEditDialog) {
    EditProfileDialog(
      strings = strings,
      initialName = preferences.displayName,
      initialUniqueId = preferences.uniqueUserId,
      onDismiss = { showEditDialog = false },
      onSave = { name, uid ->
        onSaveProfile(name, uid)
        showEditDialog = false
        onShowMessage(strings.profileSavedSnack)
      },
    )
  }

  if (showResetDialog) {
    AlertDialog(
      onDismissRequest = { showResetDialog = false },
      title = { Text(strings.deleteLocalDataTitle) },
      text = { Text(strings.deleteConfirmMessage) },
      confirmButton = {
        Button(
          onClick = {
            onResetLocalData()
            showResetDialog = false
            onShowMessage(strings.resetDoneSnack)
          },
          colors = ButtonDefaults.buttonColors(containerColor = BrandRed),
          modifier = Modifier.testTag("confirm_reset_button"),
        ) {
          Text(strings.confirmReset, color = Color.White)
        }
      },
      dismissButton = {
        TextButton(onClick = { showResetDialog = false }) { Text(strings.cancelLabel) }
      },
    )
  }
}

@Composable
private fun SettingsSwitchRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onCheckedChange(!checked) }
      .padding(horizontal = 16.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
    Column(modifier = Modifier.weight(1f)) {
      Text(text = title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
      Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Switch(checked = checked, onCheckedChange = onCheckedChange, modifier = Modifier.testTag(testTag))
  }
}

@Composable
private fun SimpleSwitchRow(
  title: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onCheckedChange(!checked) }
      .padding(horizontal = 16.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(text = title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
    Switch(checked = checked, onCheckedChange = onCheckedChange, modifier = Modifier.testTag(testTag))
  }
}

@Composable
private fun NavigationRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  testTag: String,
  iconTint: Color = MaterialTheme.colorScheme.primary,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onClick() }
      .padding(horizontal = 16.dp, vertical = 14.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Icon(imageVector = icon, contentDescription = null, tint = iconTint)
    Column(modifier = Modifier.weight(1f)) {
      Text(text = title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
      Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Icon(imageVector = Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
  }
}

@Composable
private fun EditProfileDialog(
  strings: AppStrings,
  initialName: String,
  initialUniqueId: String,
  onDismiss: () -> Unit,
  onSave: (String, String) -> Unit,
) {
  var name by remember { mutableStateOf(initialName) }
  var uniqueId by remember { mutableStateOf(initialUniqueId) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(strings.editProfile) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it.take(40) },
          label = { Text(strings.displayNameLabel) },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_name_input"),
        )
        OutlinedTextField(
          value = uniqueId,
          onValueChange = { uniqueId = it.take(24) },
          label = { Text(strings.uniqueIdLabel) },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_uid_input"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(name, uniqueId) },
        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
        modifier = Modifier.testTag("save_profile_button"),
      ) {
        Text(strings.saveLabel, color = Color.White)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(strings.cancelLabel) }
    },
  )
}
