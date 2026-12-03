package com.example.data.audio

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.sqrt

/**
 * Manages real Android voice-call audio routing (AudioManager) and live microphone
 * amplitude capture (AudioRecord) for Host and ON_AIR audio-call participants.
 */
class LiveAudioCallEngine(context: Context) {
    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var captureJob: Job? = null
    private var previousAudioMode: Int = AudioManager.MODE_NORMAL
    private var modeConfigured = false

    private val _micLevel = MutableStateFlow(0f)
    val micLevel: StateFlow<Float> = _micLevel.asStateFlow()

    private val _isCapturing = MutableStateFlow(false)
    val isCapturing: StateFlow<Boolean> = _isCapturing.asStateFlow()

    private val _speakerphoneEnabled = MutableStateFlow(true)
    val speakerphoneEnabled: StateFlow<Boolean> = _speakerphoneEnabled.asStateFlow()

    fun setSpeakerphone(enabled: Boolean) {
        _speakerphoneEnabled.value = enabled
        runCatching {
            audioManager?.let { am ->
                @Suppress("DEPRECATION")
                am.isSpeakerphoneOn = enabled
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun updateCallAudioState(inActiveVoiceCall: Boolean, micOpen: Boolean) {
        if (!inActiveVoiceCall) {
            stopMicCapture()
            restoreAudioRouting()
            return
        }

        configureVoiceRouting()

        val hasAudioPerm = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (micOpen && hasAudioPerm) {
            startMicCapture()
        } else {
            stopMicCapture()
        }
    }

    private fun configureVoiceRouting() {
        if (modeConfigured) return
        runCatching {
            audioManager?.let { am ->
                previousAudioMode = am.mode
                am.mode = AudioManager.MODE_IN_COMMUNICATION
                @Suppress("DEPRECATION")
                am.isSpeakerphoneOn = _speakerphoneEnabled.value
                modeConfigured = true
            }
        }
    }

    private fun restoreAudioRouting() {
        if (!modeConfigured) return
        runCatching {
            audioManager?.let { am ->
                am.mode = previousAudioMode
                modeConfigured = false
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun startMicCapture() {
        if (captureJob?.isActive == true) return
        captureJob = scope.launch {
            val sampleRate = 16000
            val channelConfig = AudioFormat.CHANNEL_IN_MONO
            val audioFormat = AudioFormat.ENCODING_PCM_16BIT
            val minBuf = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)
            if (minBuf <= 0) {
                _isCapturing.value = false
                return@launch
            }
            val bufferSize = (minBuf * 2).coerceAtLeast(2048)
            var recorder: AudioRecord? = null
            try {
                recorder = AudioRecord(
                    MediaRecorder.AudioSource.VOICE_COMMUNICATION,
                    sampleRate,
                    channelConfig,
                    audioFormat,
                    bufferSize
                )
                if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                    recorder.release()
                    _isCapturing.value = false
                    return@launch
                }
                recorder.startRecording()
                _isCapturing.value = true
                val buffer = ShortArray(bufferSize / 2)
                while (isActive) {
                    val read = recorder.read(buffer, 0, buffer.size)
                    if (read > 0) {
                        var sumSquares = 0.0
                        for (i in 0 until read) {
                            val sample = buffer[i].toDouble()
                            sumSquares += sample * sample
                        }
                        val rms = sqrt(sumSquares / read)
                        val normalized = (rms / 6500.0).toFloat().coerceIn(0f, 1f)
                        _micLevel.value = normalized
                    }
                    delay(80L)
                }
            } catch (_: SecurityException) {
                _micLevel.value = 0f
            } catch (_: Exception) {
                _micLevel.value = 0f
            } finally {
                _isCapturing.value = false
                _micLevel.value = 0f
                runCatching { recorder?.stop() }
                runCatching { recorder?.release() }
            }
        }
    }

    private fun stopMicCapture() {
        captureJob?.cancel()
        captureJob = null
        _isCapturing.value = false
        _micLevel.value = 0f
    }

    fun release() {
        stopMicCapture()
        restoreAudioRouting()
        scope.cancel()
    }
}
