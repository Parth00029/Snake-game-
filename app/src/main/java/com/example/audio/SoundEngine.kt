package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/**
 * Pure Kotlin procedural retro-arcade audio engine.
 * Generates 100% original crisp sound effects and an ambient looping chiptune melody
 * with zero external asset licensing issues and zero runtime memory leaks.
 */
class SoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050

    @Volatile private var sfxVolume: Float = 0.8f
    @Volatile private var musicVolume: Float = 0.35f
    @Volatile private var muted: Boolean = false
    @Volatile private var moveSoundEnabled: Boolean = false
    @Volatile private var appInForeground: Boolean = true

    private var musicJob: Job? = null
    private var musicTrack: AudioTrack? = null

    fun updatePreferences(
        musicVol: Float,
        sfxVol: Float,
        isMuted: Boolean,
        moveSound: Boolean,
    ) {
        musicVolume = musicVol.coerceIn(0f, 1f)
        sfxVolume = sfxVol.coerceIn(0f, 1f)
        muted = isMuted
        moveSoundEnabled = moveSound
        if (muted || musicVolume <= 0.01f) {
            stopMusic()
        } else if (appInForeground) {
            startMusicIfNeeded()
        }
    }

    fun onForegroundChanged(inForeground: Boolean) {
        appInForeground = inForeground
        if (inForeground && !muted && musicVolume > 0.01f) {
            startMusicIfNeeded()
        } else {
            stopMusic()
        }
    }

    fun playClick() = playToneSequence(listOf(Tone(680.0, 28, Wave.SQUARE, 0.22f)))

    fun playMove() {
        if (!moveSoundEnabled) return
        playToneSequence(listOf(Tone(190.0, 18, Wave.TRIANGLE, 0.12f)))
    }

    fun playEat() = playToneSequence(
        listOf(
            Tone(520.0, 42, Wave.SQUARE, 0.28f),
            Tone(780.0, 58, Wave.SQUARE, 0.28f),
        )
    )

    fun playCoin() = playToneSequence(
        listOf(
            Tone(988.0, 45, Wave.SINE, 0.32f),
            Tone(1319.0, 90, Wave.SINE, 0.30f),
        )
    )

    fun playPurchase() = playToneSequence(
        listOf(
            Tone(523.25, 55, Wave.TRIANGLE, 0.34f),
            Tone(659.25, 55, Wave.TRIANGLE, 0.34f),
            Tone(783.99, 65, Wave.TRIANGLE, 0.36f),
            Tone(1046.5, 110, Wave.SINE, 0.38f),
        )
    )

    fun playUnlock() = playToneSequence(
        listOf(
            Tone(440.0, 60, Wave.SQUARE, 0.24f),
            Tone(659.25, 60, Wave.SQUARE, 0.26f),
            Tone(880.0, 120, Wave.SINE, 0.34f),
        )
    )

    fun playLevelUp() = playToneSequence(
        listOf(
            Tone(523.25, 60, Wave.SQUARE, 0.24f),
            Tone(659.25, 60, Wave.SQUARE, 0.24f),
            Tone(783.99, 60, Wave.SQUARE, 0.26f),
            Tone(1046.5, 130, Wave.SQUARE, 0.28f),
        )
    )

    fun playGameOver() = playToneSequence(
        listOf(
            Tone(420.0, 110, Wave.SQUARE, 0.28f),
            Tone(330.0, 120, Wave.SQUARE, 0.26f),
            Tone(240.0, 140, Wave.SQUARE, 0.24f),
            Tone(165.0, 240, Wave.TRIANGLE, 0.28f),
        )
    )

    private fun startMusicIfNeeded() {
        if (musicJob?.isActive == true) return
        musicJob = scope.launch {
            val melody = listOf(
                261.63, 329.63, 392.00, 329.63,
                293.66, 349.23, 440.00, 349.23,
                329.63, 392.00, 523.25, 392.00,
                293.66, 392.00, 329.63, 246.94,
            )
            val noteMs = 260
            val noteSamples = (sampleRate * noteMs) / 1000
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(noteSamples * 2)

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            musicTrack = track
            runCatching { track.play() }

            var idx = 0
            val pcm = ShortArray(noteSamples)
            while (isActive && !muted && musicVolume > 0.01f && appInForeground) {
                val freq = melody[idx % melody.size]
                val bassFreq = freq * 0.5
                val amp = (musicVolume * 0.12f * Short.MAX_VALUE)
                for (i in 0 until noteSamples) {
                    val t = i.toDouble() / sampleRate
                    val env = when {
                        i < 300 -> i / 300.0
                        i > noteSamples - 1200 -> (noteSamples - i).coerceAtLeast(0) / 1200.0
                        else -> 0.85
                    }
                    val lead = sin(2.0 * PI * freq * t)
                    val tri = (2.0 / PI) * kotlin.math.asin(sin(2.0 * PI * bassFreq * t))
                    pcm[i] = ((lead * 0.6 + tri * 0.4) * env * amp).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                val written = runCatching { track.write(pcm, 0, pcm.size) }.getOrDefault(-1)
                if (written <= 0) break
                idx++
            }
            runCatching {
                track.stop()
                track.release()
            }
            if (musicTrack === track) musicTrack = null
        }
    }

    private fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
        musicTrack?.let {
            runCatching {
                it.pause()
                it.flush()
                it.release()
            }
        }
        musicTrack = null
    }

    private fun playToneSequence(tones: List<Tone>) {
        if (muted || sfxVolume <= 0.01f) return
        val vol = sfxVolume
        scope.launch {
            val totalSamples = tones.sumOf { (sampleRate * it.durationMs) / 1000 }
            if (totalSamples <= 0) return@launch
            val pcm = ShortArray(totalSamples)
            var offset = 0
            for (tone in tones) {
                val count = (sampleRate * tone.durationMs) / 1000
                val maxAmp = vol * tone.gain * Short.MAX_VALUE
                for (i in 0 until count) {
                    val t = i.toDouble() / sampleRate
                    val raw = when (tone.wave) {
                        Wave.SINE -> sin(2.0 * PI * tone.freqHz * t)
                        Wave.SQUARE -> if (sin(2.0 * PI * tone.freqHz * t) >= 0.0) 1.0 else -1.0
                        Wave.TRIANGLE -> (2.0 / PI) * kotlin.math.asin(sin(2.0 * PI * tone.freqHz * t))
                    }
                    val env = if (i > count - 120) (count - i) / 120.0 else 1.0
                    pcm[offset + i] = (raw * env * maxAmp).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                offset += count
            }

            runCatching {
                val track = AudioTrack.Builder()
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
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                val sleepMs = tones.sumOf { it.durationMs }.toLong() + 40L
                kotlinx.coroutines.delay(sleepMs)
                track.stop()
                track.release()
            }
        }
    }

    fun release() {
        stopMusic()
        scope.cancel()
    }

    private enum class Wave { SINE, SQUARE, TRIANGLE }
    private data class Tone(val freqHz: Double, val durationMs: Int, val wave: Wave, val gain: Float)
}
