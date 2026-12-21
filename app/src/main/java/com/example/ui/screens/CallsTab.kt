package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.AppStrings
import com.example.ui.components.BackendNoticeCard
import com.example.ui.components.StatusPillBanner
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueDark
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandRed

@Composable
fun CallsTab(
  strings: AppStrings,
  isOnline: Boolean,
  onOpenCameraCheck: () -> Unit,
  onOpenSetupGuide: () -> Unit,
) {
  var showMissedOnly by remember { mutableStateOf(false) }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 600.dp),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item { StatusPillBanner(isOnline = isOnline, strings = strings) }

      item {
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = Color.Transparent,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier
              .background(Brush.linearGradient(listOf(BrandBlue, BrandBlueDark)))
              .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(48.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Videocam,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(26.dp),
                )
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = strings.cameraCheckCardTitle,
                  style = MaterialTheme.typography.titleMedium,
                  color = Color.White,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = strings.statusReadyOnDevice,
                  style = MaterialTheme.typography.labelSmall,
                  color = Color(0xFFB3F4D4),
                )
              }
            }
            Text(
              text = strings.cameraCheckCardBody,
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.9f),
            )
            Button(
              onClick = onOpenCameraCheck,
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = BrandBlueDark,
              ),
              modifier = Modifier
                .height(48.dp)
                .testTag("open_camera_check_button"),
            ) {
              Icon(imageVector = Icons.Rounded.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.size(8.dp))
              Text(text = strings.openCameraCheck, style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }

      item {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(
            selected = !showMissedOnly,
            onClick = { showMissedOnly = false },
            label = { Text(strings.callsAllFilter) },
            modifier = Modifier.testTag("calls_filter_all"),
          )
          FilterChip(
            selected = showMissedOnly,
            onClick = { showMissedOnly = true },
            label = { Text(strings.callsMissedFilter) },
            modifier = Modifier.testTag("calls_filter_missed"),
          )
        }
      }

      item {
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = if (showMissedOnly) Icons.Rounded.PhoneInTalk else Icons.Rounded.Call,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(30.dp),
              )
            }
            Text(
              text = strings.callsEmptyTitle,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = strings.callsEmptyBody,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
          }
        }
      }

      item { BackendNoticeCard(strings = strings, onOpenSetupGuide = onOpenSetupGuide) }
    }
  }
}

@Composable
fun CameraCheckScreen(
  strings: AppStrings,
  speakerOn: Boolean,
  onToggleSpeaker: (Boolean) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler { onBack() }

  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current

  var hasCameraPermission by remember {
    mutableStateOf(
      ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    )
  }
  var hasMicPermission by remember {
    mutableStateOf(
      ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
    )
  }
  var useFrontCamera by remember { mutableStateOf(true) }
  var cameraEnabled by remember { mutableStateOf(true) }
  var micMuted by remember { mutableStateOf(false) }

  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestMultiplePermissions(),
  ) { results ->
    hasCameraPermission = results[Manifest.permission.CAMERA] == true ||
      ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    hasMicPermission = results[Manifest.permission.RECORD_AUDIO] == true ||
      ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
  }

  val previewView = remember { PreviewView(context) }

  DisposableEffect(hasCameraPermission, cameraEnabled, useFrontCamera, lifecycleOwner) {
    val providerFuture = ProcessCameraProvider.getInstance(context)
    var cameraProvider: ProcessCameraProvider? = null
    if (hasCameraPermission && cameraEnabled) {
      providerFuture.addListener({
        try {
          val provider = providerFuture.get()
          cameraProvider = provider
          val preview = Preview.Builder().build().also {
            it.surfaceProvider = previewView.surfaceProvider
          }
          val selector = if (useFrontCamera) {
            CameraSelector.DEFAULT_FRONT_CAMERA
          } else {
            CameraSelector.DEFAULT_BACK_CAMERA
          }
          provider.unbindAll()
          provider.bindToLifecycle(lifecycleOwner, selector, preview)
        } catch (_: Exception) {
          // Device may lack requested camera lens
        }
      }, ContextCompat.getMainExecutor(context))
    }
    onDispose {
      try {
        cameraProvider?.unbindAll()
      } catch (_: Exception) {
        // Ignore cleanup failure
      }
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xFF0A1424))
      .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 8.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onBack, modifier = Modifier.testTag("camera_check_back_button")) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = strings.backContentDesc,
          tint = Color.White,
        )
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = strings.cameraCheckTitle,
          style = MaterialTheme.typography.titleMedium,
          color = Color.White,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = if (cameraEnabled && hasCameraPermission) strings.cameraStatusLive else strings.cameraOff,
          style = MaterialTheme.typography.labelSmall,
          color = if (cameraEnabled && hasCameraPermission) BrandGreen else Color(0xFFA0B3CC),
        )
      }
    }

    Surface(
      shape = RoundedCornerShape(14.dp),
      color = BrandAmber.copy(alpha = 0.2f),
      border = BorderStroke(1.dp, BrandAmber.copy(alpha = 0.5f)),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp),
    ) {
      Text(
        text = strings.cameraCheckBanner,
        style = MaterialTheme.typography.bodySmall,
        color = Color(0xFFFFE6A8),
        modifier = Modifier.padding(12.dp),
      )
    }

    Box(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .padding(16.dp)
        .clip(RoundedCornerShape(24.dp))
        .background(Color(0xFF132238)),
      contentAlignment = Alignment.Center,
    ) {
      when {
        !hasCameraPermission -> {
          Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Videocam,
              contentDescription = null,
              tint = Color(0xFF5FA8FF),
              modifier = Modifier.size(48.dp),
            )
            Text(
              text = strings.cameraPermissionNeeded,
              style = MaterialTheme.typography.bodyMedium,
              color = Color.White,
              textAlign = TextAlign.Center,
            )
            Button(
              onClick = {
                permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
              },
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
              modifier = Modifier
                .height(48.dp)
                .testTag("grant_camera_permission_button"),
            ) {
              Text(strings.grantCameraPermission, color = Color.White)
            }
          }
        }
        !cameraEnabled -> {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.VideocamOff,
              contentDescription = null,
              tint = Color(0xFF8CA5C5),
              modifier = Modifier.size(52.dp),
            )
            Text(text = strings.cameraOff, style = MaterialTheme.typography.titleMedium, color = Color(0xFFCBD8EA))
          }
        }
        else -> {
          AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
        }
      }

      if (hasMicPermission) {
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = Color.Black.copy(alpha = 0.55f),
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(12.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = if (micMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
              contentDescription = null,
              tint = if (micMuted) BrandRed else BrandGreen,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = if (micMuted) strings.micMuted else strings.micActive,
              style = MaterialTheme.typography.labelSmall,
              color = Color.White,
            )
          }
        }
      }
    }

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 16.dp),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      HardwareControlButton(
        icon = if (micMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
        label = if (micMuted) strings.micMuted else strings.micActive,
        active = !micMuted,
        onClick = { micMuted = !micMuted },
        testTag = "toggle_mic_button",
      )
      HardwareControlButton(
        icon = if (cameraEnabled) Icons.Rounded.Videocam else Icons.Rounded.VideocamOff,
        label = if (cameraEnabled) strings.cameraOn else strings.cameraOff,
        active = cameraEnabled,
        onClick = { cameraEnabled = !cameraEnabled },
        testTag = "toggle_camera_button",
      )
      HardwareControlButton(
        icon = Icons.Rounded.Cameraswitch,
        label = strings.switchCamera,
        active = true,
        onClick = { useFrontCamera = !useFrontCamera },
        testTag = "switch_camera_button",
      )
      HardwareControlButton(
        icon = Icons.AutoMirrored.Rounded.VolumeUp,
        label = if (speakerOn) strings.speakerOn else strings.speakerOff,
        active = speakerOn,
        onClick = { onToggleSpeaker(!speakerOn) },
        testTag = "toggle_speaker_button",
      )
    }
  }
}

@Composable
private fun HardwareControlButton(
  icon: ImageVector,
  label: String,
  active: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Surface(
      onClick = onClick,
      shape = CircleShape,
      color = if (active) BrandBlue else Color(0xFF23324A),
      modifier = Modifier
        .size(56.dp)
        .testTag(testTag),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(imageVector = icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(24.dp))
      }
    }
    Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color(0xFFCBD8EA), maxLines = 1)
  }
}
