package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SettingsEthernet
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueDark
import com.example.ui.theme.BrandRed

@Composable
fun StatusPillBanner(
  isOnline: Boolean,
  strings: AppStrings,
  modifier: Modifier = Modifier,
) {
  val containerColor = if (isOnline) {
    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
  } else {
    BrandRed.copy(alpha = 0.12f)
  }
  val contentColor = if (isOnline) {
    MaterialTheme.colorScheme.onPrimaryContainer
  } else {
    BrandRed
  }
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    color = containerColor,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = if (isOnline) Icons.Rounded.CloudOff else Icons.Rounded.WifiOff,
        contentDescription = null,
        tint = contentColor,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = if (isOnline) strings.onlineDeviceBanner else strings.offlineBanner,
        style = MaterialTheme.typography.labelMedium,
        color = contentColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun BackendNoticeCard(
  strings: AppStrings,
  onOpenSetupGuide: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier
        .background(Brush.linearGradient(listOf(BrandBlue.copy(alpha = 0.08f), Color.Transparent)))
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(BrandAmber.copy(alpha = 0.16f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.SettingsEthernet,
            contentDescription = null,
            tint = BrandAmber,
            modifier = Modifier.size(20.dp),
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = strings.backendDisconnectedBadge,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
          )
          Text(
            text = strings.statusNotConfigured,
            style = MaterialTheme.typography.labelSmall,
            color = BrandAmber,
          )
        }
      }
      Text(
        text = strings.backendRequiredBody,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Button(
        onClick = onOpenSetupGuide,
        modifier = Modifier
          .height(48.dp)
          .testTag("open_setup_guide_button"),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = BrandBlue,
          contentColor = Color.White,
        ),
      ) {
        Text(text = strings.setupGuideButton, style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}

@Composable
fun ProfileAvatar(
  photoUri: String,
  displayName: String,
  contentDescription: String,
  size: Dp = 56.dp,
  modifier: Modifier = Modifier,
) {
  val initial = displayName.trim().firstOrNull()?.uppercaseChar()?.toString()
  Box(
    modifier = modifier
      .size(size)
      .clip(CircleShape)
      .background(Brush.linearGradient(listOf(BrandBlue, BrandBlueDark)))
      .border(2.dp, MaterialTheme.colorScheme.primaryContainer, CircleShape),
    contentAlignment = Alignment.Center,
  ) {
    if (photoUri.isNotBlank()) {
      AsyncImage(
        model = photoUri,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    } else if (initial != null) {
      Text(
        text = initial,
        style = MaterialTheme.typography.titleLarge,
        color = Color.White,
        fontWeight = FontWeight.Bold,
      )
    } else {
      Icon(
        imageVector = Icons.Rounded.Person,
        contentDescription = contentDescription,
        tint = Color.White,
        modifier = Modifier.size(size * 0.5f),
      )
    }
  }
}

@Composable
fun LanguageSwitchPill(
  current: AppLanguage,
  onSelect: (AppLanguage) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(999.dp),
    color = MaterialTheme.colorScheme.surfaceVariant,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.padding(4.dp),
      horizontalArrangement = Arrangement.spacedBy(2.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      AppLanguage.entries.forEach { lang ->
        val selected = lang == current
        val bg by animateColorAsState(
          targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
          label = "langBg",
        )
        val fg by animateColorAsState(
          targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
          label = "langFg",
        )
        Box(
          modifier = Modifier
            .height(40.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .clickable(role = Role.RadioButton) { onSelect(lang) }
            .padding(horizontal = 12.dp)
            .testTag("lang_${lang.code}_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = if (lang == AppLanguage.EN) "EN" else "বাংলা",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = fg,
          )
        }
      }
    }
  }
}

@Composable
fun SectionHeader(
  title: String,
  modifier: Modifier = Modifier,
) {
  Text(
    text = title,
    style = MaterialTheme.typography.labelLarge,
    color = MaterialTheme.colorScheme.primary,
    modifier = modifier.padding(horizontal = 4.dp, vertical = 4.dp),
  )
}
