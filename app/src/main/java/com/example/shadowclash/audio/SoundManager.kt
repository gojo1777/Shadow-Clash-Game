package com.example.shadowclash.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundManager {
    var isSfxEnabled: Boolean = true
    var isMusicEnabled: Boolean = true

    private val audioScope = CoroutineScope(Dispatchers.Default)
    private var musicJob: Job? = null
    private val sampleRate = 22050

    fun playLightSlash() {
        if (!isSfxEnabled) return
        audioScope.launch {
            // High frequency swift sweep (1200Hz -> 300Hz in 80ms)
            generateFrequencySweep(1400f, 400f, 0.08f, 0.6f)
        }
    }

    fun playHeavySlash() {
        if (!isSfxEnabled) return
        audioScope.launch {
            // Deep resonant swoosh + low impact
            generateFrequencySweep(600f, 120f, 0.22f, 0.8f)
        }
    }

    fun playParryClash() {
        if (!isSfxEnabled) return
        audioScope.launch {
            // Sharp metallic chime ring (dual tones 2400Hz & 3100Hz with slow exponential decay)
            generateMetallicClash(2600f, 3300f, 0.35f, 0.9f)
        }
    }

    fun playBlockHit() {
        if (!isSfxEnabled) return
        audioScope.launch {
            generateNoiseBurst(180f, 0.12f, 0.5f)
        }
    }

    fun playShadowDash() {
        if (!isSfxEnabled) return
        audioScope.launch {
            // Ethereal pitch slide up & down
            generateFrequencySweep(250f, 850f, 0.14f, 0.7f)
        }
    }

    fun playEclipseUltimate() {
        if (!isSfxEnabled) return
        audioScope.launch {
            // Cinematic sub-bass rumble + high shimmer
            generateNoiseBurst(80f, 0.6f, 0.9f)
            delay(100)
            generateFrequencySweep(1800f, 220f, 0.45f, 0.85f)
        }
    }

    fun playEnemyHurt() {
        if (!isSfxEnabled) return
        audioScope.launch {
            generateFrequencySweep(320f, 100f, 0.1f, 0.5f)
        }
    }

    fun playVictory() {
        if (!isSfxEnabled) return
        audioScope.launch {
            val notes = listOf(523.25f, 659.25f, 783.99f, 1046.50f)
            for (note in notes) {
                playTone(note, 0.15f, 0.7f)
                delay(120)
            }
        }
    }

    fun playDefeat() {
        if (!isSfxEnabled) return
        audioScope.launch {
            val notes = listOf(440f, 370f, 311f, 220f)
            for (note in notes) {
                playTone(note, 0.22f, 0.6f)
                delay(180)
            }
        }
    }

    fun startCombatMusic() {
        if (musicJob != null || !isMusicEnabled) return
        musicJob = audioScope.launch {
            val bpm = 125
            val beatMs = (60_000 / bpm).toLong()
            var step = 0
            while (isActive) {
                if (isMusicEnabled) {
                    val rootFreq = 110f // A2 bass
                    val kick = step % 4 == 0
                    val snare = step % 4 == 2
                    val bassNote = if (step % 8 < 4) rootFreq else rootFreq * 1.2f

                    if (kick) {
                        playTone(75f, 0.08f, 0.4f)
                    } else if (snare) {
                        generateNoiseBurst(400f, 0.06f, 0.3f)
                    } else {
                        playTone(bassNote, 0.05f, 0.2f)
                    }
                }
                step = (step + 1) % 16
                delay(beatMs / 2)
            }
        }
    }

    fun stopCombatMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    private fun playTone(freq: Float, durationSec: Float, volume: Float) {
        try {
            val numSamples = (sampleRate * durationSec).toInt()
            val buffer = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val angle = 2.0 * PI * freq * t
                val env = exp(-3.0 * (i.toDouble() / numSamples))
                val sample = (sin(angle) * Short.MAX_VALUE * volume * env).toInt().toShort()
                buffer[i] = sample
            }
            writeAndPlay(buffer)
        } catch (_: Exception) {}
    }

    private fun generateFrequencySweep(startFreq: Float, endFreq: Float, durationSec: Float, volume: Float) {
        try {
            val numSamples = (sampleRate * durationSec).toInt()
            val buffer = ShortArray(numSamples)
            var phase = 0.0
            for (i in 0 until numSamples) {
                val progress = i.toDouble() / numSamples
                val currentFreq = startFreq + (endFreq - startFreq) * progress
                phase += 2.0 * PI * currentFreq / sampleRate
                val env = (1.0 - progress) * (if (progress < 0.1) progress * 10 else 1.0)
                val sample = (sin(phase) * Short.MAX_VALUE * volume * env).toInt().toShort()
                buffer[i] = sample
            }
            writeAndPlay(buffer)
        } catch (_: Exception) {}
    }

    private fun generateMetallicClash(f1: Float, f2: Float, durationSec: Float, volume: Float) {
        try {
            val numSamples = (sampleRate * durationSec).toInt()
            val buffer = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val progress = i.toDouble() / numSamples
                val env = exp(-6.0 * progress)
                val s1 = sin(2.0 * PI * f1 * t)
                val s2 = sin(2.0 * PI * f2 * t)
                val s3 = sin(2.0 * PI * (f1 * 1.5f) * t) * 0.4
                val sample = ((s1 + s2 + s3) / 2.4 * Short.MAX_VALUE * volume * env).toInt().toShort()
                buffer[i] = sample
            }
            writeAndPlay(buffer)
        } catch (_: Exception) {}
    }

    private fun generateNoiseBurst(centerFreq: Float, durationSec: Float, volume: Float) {
        try {
            val numSamples = (sampleRate * durationSec).toInt()
            val buffer = ShortArray(numSamples)
            var lastSample = 0.0
            for (i in 0 until numSamples) {
                val progress = i.toDouble() / numSamples
                val env = exp(-8.0 * progress)
                val whiteNoise = (Math.random() * 2.0 - 1.0)
                val lowPass = lastSample + (whiteNoise - lastSample) * (centerFreq / sampleRate).coerceIn(0.01f, 0.99f)
                lastSample = lowPass
                val sample = (lowPass * Short.MAX_VALUE * volume * env).toInt().toShort()
                buffer[i] = sample
            }
            writeAndPlay(buffer)
        } catch (_: Exception) {}
    }

    private fun writeAndPlay(buffer: ShortArray) {
        val audioTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(buffer.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        audioTrack.write(buffer, 0, buffer.size)
        audioTrack.play()
        audioTrack.setNotificationMarkerPosition(buffer.size)
        audioTrack.setPlaybackPositionUpdateListener(object : AudioTrack.OnPlaybackPositionUpdateListener {
            override fun onMarkerReached(track: AudioTrack?) {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Exception) {}
            }
            override fun onPeriodicNotification(track: AudioTrack?) {}
        })
    }
}
