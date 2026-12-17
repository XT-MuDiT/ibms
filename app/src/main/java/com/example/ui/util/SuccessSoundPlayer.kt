package com.example.ui.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Synthesizes a clean, pleasant GPay-style dual-harmonic confirmation chime
 * and fast POS scan beep via Android's built-in AudioTrack with zero external assets.
 */
object SuccessSoundPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun playSuccessChime() {
        scope.launch {
            runCatching {
                val sampleRate = 44100
                val durationSec = 0.44
                val numSamples = (sampleRate * durationSec).toInt()
                val samples = ShortArray(numSamples)

                val note1Start = 0.0
                val note2Start = 0.085
                val note3Start = 0.175

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    var value = 0.0

                    if (t >= note1Start) {
                        val dt = t - note1Start
                        val env = exp(-dt * 11.5) * (1.0 - exp(-dt * 160.0))
                        value += sin(2.0 * PI * 523.25 * dt) * env * 0.42
                        value += sin(2.0 * PI * 1046.50 * dt) * env * 0.14
                    }
                    if (t >= note2Start) {
                        val dt = t - note2Start
                        val env = exp(-dt * 10.0) * (1.0 - exp(-dt * 160.0))
                        value += sin(2.0 * PI * 659.25 * dt) * env * 0.44
                        value += sin(2.0 * PI * 1318.50 * dt) * env * 0.14
                    }
                    if (t >= note3Start) {
                        val dt = t - note3Start
                        val env = exp(-dt * 8.5) * (1.0 - exp(-dt * 150.0))
                        value += sin(2.0 * PI * 1046.50 * dt) * env * 0.46
                        value += sin(2.0 * PI * 1567.98 * dt) * env * 0.16
                    }

                    val clamped = (value * 0.55).coerceIn(-0.98, 0.98)
                    samples[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
                }

                playPcmMono16(samples = samples, sampleRate = sampleRate, holdMs = 520L)
            }
        }
    }

    /**
     * Short, crisp 110ms POS supermarket scanner beep for high-speed counter item additions.
     */
    fun playScanBeep() {
        scope.launch {
            runCatching {
                val sampleRate = 44100
                val durationSec = 0.11
                val numSamples = (sampleRate * durationSec).toInt()
                val samples = ShortArray(numSamples)

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val env = exp(-t * 18.0) * (1.0 - exp(-t * 450.0))
                    val tone = sin(2.0 * PI * 1860.0 * t) * 0.65 + sin(2.0 * PI * 2790.0 * t) * 0.25
                    val clamped = (tone * env * 0.50).coerceIn(-0.98, 0.98)
                    samples[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
                }

                playPcmMono16(samples = samples, sampleRate = sampleRate, holdMs = 160L)
            }
        }
    }

    private suspend fun playPcmMono16(samples: ShortArray, sampleRate: Int, holdMs: Long) {
        val pcmEncoding = AudioFormat.ENCODING_PCM_16BIT
        val channelMask = AudioFormat.CHANNEL_OUT_MONO
        val bufferBytes = samples.size * 2
        val minBuf = AudioTrack.getMinBufferSize(sampleRate, channelMask, pcmEncoding).coerceAtLeast(bufferBytes)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(pcmEncoding)
                    .setSampleRate(sampleRate)
                    .setChannelMask(channelMask)
                    .build()
            )
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(samples, 0, samples.size)
        track.play()
        delay(holdMs)
        runCatching {
            track.stop()
            track.release()
        }
    }
}
