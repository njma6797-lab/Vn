package com.example.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Zero-permission synthesized stereo cinematic "ta-dum" sting rendered in memory via AudioTrack.
 * Safely catches device audio exceptions so it never blocks or crashes the splash screen.
 */
object VnIntroAudio {
    fun playCinematicSting(): () -> Unit {
        var track: AudioTrack? = null
        val thread = Thread {
            runCatching {
                val sampleRate = 44100
                val durationSec = 2.15
                val totalSamples = (sampleRate * durationSec).toInt()
                val pcm = ShortArray(totalSamples)

                for (i in 0 until totalSamples) {
                    val t = i.toDouble() / sampleRate
                    var sample = 0.0

                    // Initial deep bass pulse ("Ta")
                    if (t in 0.04..0.58) {
                        val lt = t - 0.04
                        val env = (1.0 - exp(-lt * 26.0)) * exp(-lt * 5.0)
                        val freq = 65.41 - (lt * 24.0).coerceAtMost(14.0)
                        sample += sin(2.0 * PI * freq * lt) * env * 0.45
                    }

                    // Collision impact + warm cinematic chord ("DUM!")
                    if (t >= 0.48) {
                        val lt = t - 0.48
                        val env = (1.0 - exp(-lt * 28.0)) * exp(-lt * 2.05)
                        val freqs = doubleArrayOf(98.0, 146.83, 196.0, 293.66, 440.0)
                        val amps = doubleArrayOf(0.28, 0.24, 0.16, 0.12, 0.07)
                        for (k in freqs.indices) {
                            val glide = freqs[k] * (1.0 - 0.03 * exp(-lt * 16.0))
                            sample += sin(2.0 * PI * glide * lt) * amps[k]
                        }
                        sample *= env
                    }

                    val clamped = (sample * 0.82).coerceIn(-0.98, 0.98)
                    pcm[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
                }

                val byteSize = pcm.size * 2
                val audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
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
                    .setBufferSizeInBytes(byteSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track = audioTrack
                audioTrack.write(pcm, 0, pcm.size)
                audioTrack.play()
                Thread.sleep((durationSec * 1000).toLong())
            }
        }
        thread.isDaemon = true
        thread.start()

        return {
            runCatching {
                track?.stop()
                track?.release()
            }
            track = null
        }
    }
}
