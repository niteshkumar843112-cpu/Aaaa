package com.example.media

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import java.io.File

class VoiceAudioHelper(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private var currentOutputFile: File? = null
    private var startTimeMs: Long = 0L

    fun startRecording(): String? {
        stopRecording()
        val file = File(context.filesDir, "voice_${System.currentTimeMillis()}.m4a")
        currentOutputFile = file
        startTimeMs = System.currentTimeMillis()
        return try {
            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mr.setAudioSource(MediaRecorder.AudioSource.MIC)
            mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            mr.setOutputFile(file.absolutePath)
            mr.prepare()
            mr.start()
            recorder = mr
            file.absolutePath
        } catch (e: Exception) {
            Log.w("VoiceAudioHelper", "Recorder start failed (emulator/mic unavailable)", e)
            recorder = null
            file.absolutePath
        }
    }

    fun stopRecording(): Pair<String?, Int> {
        val elapsedSec = (((System.currentTimeMillis() - startTimeMs) / 1000L).toInt()).coerceAtLeast(1)
        try {
            recorder?.apply {
                stop()
                release()
            }
        } catch (e: Exception) {
            Log.w("VoiceAudioHelper", "Recorder stop failed", e)
        } finally {
            recorder = null
        }
        return Pair(currentOutputFile?.absolutePath, elapsedSec)
    }

    fun playOrStop(filePath: String?, onComplete: () -> Unit) {
        if (player != null) {
            stopPlayback()
            onComplete()
            return
        }
        if (filePath.isNullOrBlank() || !File(filePath).exists()) {
            onComplete()
            return
        }
        try {
            player = MediaPlayer().apply {
                setDataSource(filePath)
                prepare()
                setOnCompletionListener {
                    stopPlayback()
                    onComplete()
                }
                start()
            }
        } catch (e: Exception) {
            Log.w("VoiceAudioHelper", "Playback failed", e)
            stopPlayback()
            onComplete()
        }
    }

    fun stopPlayback() {
        try {
            player?.apply {
                if (isPlaying) stop()
                release()
            }
        } catch (_: Exception) {
        } finally {
            player = null
        }
    }

    fun release() {
        stopRecording()
        stopPlayback()
    }
}
