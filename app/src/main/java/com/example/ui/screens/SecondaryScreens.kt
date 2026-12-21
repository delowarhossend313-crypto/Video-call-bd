package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Report
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppStrings
import com.example.ui.theme.BrandAmber

private data class SetupStepItem(
  val icon: ImageVector,
  val title: String,
  val body: String,
  val statusLabel: String,
)

@Composable
fun SetupGuideScreen(
  strings: AppStrings,
  onBack: () -> Unit,
) {
  BackHandler { onBack() }

  val steps = listOf(
    SetupStepItem(Icons.Rounded.PhoneAndroid, strings.setupStepAuthTitle, strings.setupStepAuthBody, strings.statusNotConfigured),
    SetupStepItem(Icons.Rounded.Security, strings.setupStepFirestoreTitle, strings.setupStepFirestoreBody, strings.statusNotConfigured),
    SetupStepItem(Icons.Rounded.CloudUpload, strings.setupStepStorageTitle, strings.setupStepStorageBody, strings.statusNotConfigured),
    SetupStepItem(Icons.Rounded.NotificationsActive, strings.setupStepFcmTitle, strings.setupStepFcmBody, strings.statusNotConfigured),
    SetupStepItem(Icons.Rounded.VideoCall, strings.setupStepWebRtcTitle, strings.setupStepWebRtcBody, strings.statusNotConfigured),
    SetupStepItem(Icons.Rounded.AdminPanelSettings, strings.setupStepAdminTitle, strings.setupStepAdminBody, strings.statusNotConfigured),
  )

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 8.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onBack, modifier = Modifier.testTag("setup_guide_back_button")) {
        Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.backContentDesc)
      }
      Text(text = strings.setupScreenTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 600.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          Text(
            text = strings.setupIntro,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        items(steps) { step ->
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Box(
                  modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(imageVector = step.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(text = step.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                  Text(text = step.statusLabel, style = MaterialTheme.typography.labelSmall, color = BrandAmber)
                }
              }
              Text(text = step.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
        }
      }
    }
  }
}

@Composable
fun AdminPanelScreen(
  strings: AppStrings,
  onBack: () -> Unit,
) {
  BackHandler { onBack() }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 8.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onBack, modifier = Modifier.testTag("admin_panel_back_button")) {
        Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.backContentDesc)
      }
      Text(text = strings.adminScreenTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 600.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = BrandAmber.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, BrandAmber.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(16.dp),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Icon(imageVector = Icons.Rounded.Lock, contentDescription = null, tint = BrandAmber, modifier = Modifier.size(22.dp))
              Text(text = strings.adminScreenNotice, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            }
          }
        }
        item { RequirementCard(Icons.Rounded.Security, strings.adminRequirementAuth) }
        item { RequirementCard(Icons.Rounded.Report, strings.adminRequirementReports) }
        item { RequirementCard(Icons.Rounded.BarChart, strings.adminRequirementStats) }
      }
    }
  }
}

@Composable
private fun RequirementCard(
  icon: ImageVector,
  body: String,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(16.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
      Text(text = body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}
