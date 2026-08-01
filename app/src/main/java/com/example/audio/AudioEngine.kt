package com.example.audio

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
import kotlin.math.sin
import kotlin.random.Random

class AudioEngine {

    private val sampleRate = 22050
    private var isSoundEnabled = true
    private var isAmbientEnabled = true

    private var ambientTrack: AudioTrack? = null
    private var ambientJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    fun setSoundEnabled(enabled: Boolean) {
        isSoundEnabled = enabled
    }

    fun setAmbientEnabled(enabled: Boolean) {
        isAmbientEnabled = enabled
        if (!enabled) {
            stopAmbience()
        } else {
            startAmbience()
        }
    }

    fun startAmbience() {
        if (!isAmbientEnabled || ambientJob != null) return

        ambientJob = scope.launch {
            try {
                val minBufferSize = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )

                ambientTrack = AudioTrack.Builder()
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
                    .setBufferSizeInBytes(minBufferSize * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                ambientTrack?.play()

                val buffer = ShortArray(1024)
                var phase = 0.0
                var phase2 = 0.0
                var lfoPhase = 0.0

                while (isActive && isAmbientEnabled) {
                    val lfo = (sin(lfoPhase) + 1.0) * 0.5 // 0.0 .. 1.0
                    lfoPhase += 0.0005
                    if (lfoPhase > 2 * PI) lfoPhase -= 2 * PI

                    val baseFreq = 55.0 + (lfo * 10.0) // Deep resonant cave drone
                    val droneFreq2 = 110.0 + (lfo * 5.0)

                    for (i in buffer.indices) {
                        phase += 2.0 * PI * baseFreq / sampleRate
                        phase2 += 2.0 * PI * droneFreq2 / sampleRate
                        if (phase > 2 * PI) phase -= 2 * PI
                        if (phase2 > 2 * PI) phase2 -= 2 * PI

                        val noise = (Random.nextFloat() * 2f - 1f) * 0.05f // soft wind breath
                        val wave = (sin(phase) * 0.25) + (sin(phase2) * 0.12) + noise
                        buffer[i] = (wave * 32767 * 0.35).toInt().coerceIn(-32768, 32767).toShort()
                    }

                    ambientTrack?.write(buffer, 0, buffer.size)
                    delay(10)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun stopAmbience() {
        ambientJob?.cancel()
        ambientJob = null
        try {
            ambientTrack?.stop()
            ambientTrack?.release()
        } catch (_: Exception) {}
        ambientTrack = null
    }

    // --- SFX GENERATORS ---

    fun playMineClink() {
        if (!isSoundEnabled) return
        scope.launch {
            playTone(frequency = 1200.0, durationMs = 40, attack = 0.01f, decay = 0.03f, noiseMix = 0.3f)
        }
    }

    fun playBlockPlace() {
        if (!isSoundEnabled) return
        scope.launch {
            playTone(frequency = 180.0, durationMs = 60, attack = 0.01f, decay = 0.05f, noiseMix = 0.6f)
        }
    }

    fun playJumpSwoosh() {
        if (!isSoundEnabled) return
        scope.launch {
            playFrequencySlide(startFreq = 200.0, endFreq = 450.0, durationMs = 80)
        }
    }

    fun playSwordSlash() {
        if (!isSoundEnabled) return
        scope.launch {
            playFrequencySlide(startFreq = 600.0, endFreq = 150.0, durationMs = 70, noise = 0.5f)
        }
    }

    fun playHitImpact() {
        if (!isSoundEnabled) return
        scope.launch {
            playTone(frequency = 110.0, durationMs = 90, attack = 0.005f, decay = 0.08f, noiseMix = 0.8f)
        }
    }

    fun playItemCollect() {
        if (!isSoundEnabled) return
        scope.launch {
            playTone(frequency = 659.25, durationMs = 50, attack = 0.01f, decay = 0.04f) // E5
            delay(40)
            playTone(frequency = 987.77, durationMs = 90, attack = 0.01f, decay = 0.08f) // B5
        }
    }

    fun playTorchIgnite() {
        if (!isSoundEnabled) return
        scope.launch {
            playTone(frequency = 400.0, durationMs = 120, attack = 0.02f, decay = 0.1f, noiseMix = 0.7f)
        }
    }

    fun playLevelUp() {
        if (!isSoundEnabled) return
        scope.launch {
            playTone(frequency = 523.25, durationMs = 80, attack = 0.01f, decay = 0.07f) // C5
            delay(70)
            playTone(frequency = 659.25, durationMs = 80, attack = 0.01f, decay = 0.07f) // E5
            delay(70)
            playTone(frequency = 783.99, durationMs = 80, attack = 0.01f, decay = 0.07f) // G5
            delay(70)
            playTone(frequency = 1046.50, durationMs = 220, attack = 0.01f, decay = 0.2f) // C6
        }
    }

    // --- ANIMAL SOUND EFFECTS ---
    fun playAnimalChicken() {
        if (!isSoundEnabled) return
        scope.launch {
            playFrequencySlide(startFreq = 480.0, endFreq = 680.0, durationMs = 60, noise = 0.1f)
            delay(50)
            playFrequencySlide(startFreq = 620.0, endFreq = 380.0, durationMs = 70, noise = 0.15f)
        }
    }

    fun playAnimalCow() {
        if (!isSoundEnabled) return
        scope.launch {
            playFrequencySlide(startFreq = 160.0, endFreq = 120.0, durationMs = 380, noise = 0.05f)
        }
    }

    fun playAnimalBoar() {
        if (!isSoundEnabled) return
        scope.launch {
            playTone(frequency = 95.0, durationMs = 110, attack = 0.01f, decay = 0.08f, noiseMix = 0.65f)
        }
    }

    fun playAnimalSheep() {
        if (!isSoundEnabled) return
        scope.launch {
            playFrequencySlide(startFreq = 340.0, endFreq = 270.0, durationMs = 260, noise = 0.15f)
        }
    }

    private var sfxTrack: AudioTrack? = null

    @Synchronized
    private fun getSfxTrack(): AudioTrack? {
        if (sfxTrack == null) {
            try {
                val minBuffer = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                sfxTrack = AudioTrack.Builder()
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
                    .setBufferSizeInBytes(minBuffer * 4)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                sfxTrack?.play()
            } catch (_: Exception) {}
        }
        return sfxTrack
    }

    private fun playTone(
        frequency: Double,
        durationMs: Int,
        attack: Float = 0.01f,
        decay: Float = 0.05f,
        noiseMix: Float = 0f
    ) {
        try {
            val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
            val buffer = ShortArray(numSamples)
            var phase = 0.0

            val attackSamples = (numSamples * attack).toInt().coerceAtLeast(1)
            val decaySamples = (numSamples * decay).toInt().coerceAtLeast(1)

            for (i in 0 until numSamples) {
                phase += 2.0 * PI * frequency / sampleRate
                if (phase > 2 * PI) phase -= 2 * PI

                // Envelope calculation
                val env = when {
                    i < attackSamples -> i.toFloat() / attackSamples
                    i > numSamples - decaySamples -> (numSamples - i).toFloat() / decaySamples
                    else -> 1.0f
                }

                val sine = sin(phase)
                val noise = Random.nextFloat() * 2f - 1f
                val sample = (sine * (1f - noiseMix) + noise * noiseMix) * env

                buffer[i] = (sample * 24000).toInt().coerceIn(-32768, 32767).toShort()
            }

            getSfxTrack()?.write(buffer, 0, buffer.size)
        } catch (_: Exception) {}
    }

    private fun playFrequencySlide(
        startFreq: Double,
        endFreq: Double,
        durationMs: Int,
        noise: Float = 0.2f
    ) {
        try {
            val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
            val buffer = ShortArray(numSamples)
            var phase = 0.0

            for (i in 0 until numSamples) {
                val progress = i.toDouble() / numSamples
                val currentFreq = startFreq + (endFreq - startFreq) * progress

                phase += 2.0 * PI * currentFreq / sampleRate
                if (phase > 2 * PI) phase -= 2 * PI

                val env = sin(progress * PI).toFloat()
                val sine = sin(phase)
                val n = Random.nextFloat() * 2f - 1f
                val valSample = (sine * (1f - noise) + n * noise) * env

                buffer[i] = (valSample * 22000).toInt().coerceIn(-32768, 32767).toShort()
            }

            getSfxTrack()?.write(buffer, 0, buffer.size)
        } catch (_: Exception) {}
    }
}
