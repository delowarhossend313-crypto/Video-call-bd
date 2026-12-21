package com.example.data

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import java.io.File

class VoiceTestRecorder(private val context: Context) {
  private var recorder: MediaRecorder? = null
  private var player: MediaPlayer? = null
  private val clipFile: File
    get() = File(context.cacheDir, "voice_test_clip.m4a")

  fun hasClip(): Boolean = clipFile.exists() && clipFile.length() > 0L

  fun startRecording(): Result<Unit> = runCatching {
    stopPlaying()
    stopRecording()
    val newRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      MediaRecorder(context)
    } else {
      @Suppress("DEPRECATION")
      MediaRecorder()
    }
    newRecorder.apply {
      setAudioSource(MediaRecorder.AudioSource.MIC)
      setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
      setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
      setAudioEncodingBitRate(64000)
      setAudioSamplingRate(22050)
      setOutputFile(clipFile.absolutePath)
      prepare()
      start()
    }
    recorder = newRecorder
  }

  fun stopRecording(): Result<Unit> = runCatching {
    recorder?.apply {
      try {
        stop()
      } catch (_: RuntimeException) {
        clipFile.delete()
      }
      release()
    }
    recorder = null
  }

  fun play(onComplete: () -> Unit): Result<Unit> = runCatching {
    check(hasClip()) { "No recorded audio clip found" }
    stopPlaying()
    player = MediaPlayer().apply {
      setDataSource(clipFile.absolutePath)
      setOnCompletionListener {
        stopPlaying()
        onComplete()
      }
      prepare()
      start()
    }
  }

  fun stopPlaying() {
    player?.apply {
      if (isPlaying) {
        stop()
      }
      release()
    }
    player = null
  }

  fun clearClip() {
    stopPlaying()
    stopRecording()
    if (clipFile.exists()) {
      clipFile.delete()
    }
  }

  fun release() {
    stopPlaying()
    stopRecording()
  }
}
