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
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

class MusicPlayer {
    private var playerJob: Job? = null
    private var isPlaying = false

    fun playSong(styles: String, seed: Long, onTick: () -> Unit = {}) {
        stop()
        isPlaying = true
        val isSad = styles.contains("sad", true) || styles.contains("piano", true) || styles.contains("minor", true)
        val isBeat = styles.contains("dj", true) || styles.contains("beat", true) || styles.contains("remix", true)
        
        val sampleRate = 22050
        val notes = if (isSad) {
            intArrayOf(220, 246, 261, 329, 349, 440)
        } else {
            intArrayOf(261, 293, 329, 392, 440, 523)
        }

        playerJob = CoroutineScope(Dispatchers.IO).launch {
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
                .setBufferSizeInBytes(sampleRate * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            audioTrack.play()
            var step = 0

            while (isActive && isPlaying) {
                val freq = notes[((seed + step * 3) % notes.size).toInt()].toDouble()
                val durationSec = 0.4
                val numSamples = (sampleRate * durationSec).toInt()
                val buffer = ShortArray(numSamples)

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    // Sine wave with exponential envelope decay
                    val envelope = exp(-((t * 3.0) % 1.0) * 3.5)
                    val sampleVal = sin(2.0 * PI * freq * t) * envelope * 0.25
                    
                    // Add beat kick if applicable
                    var kick = 0.0
                    if (isBeat && step % 2 == 0 && i < sampleRate * 0.15) {
                        val kt = i.toDouble() / sampleRate
                        val kFreq = 125.0 * exp(-kt * 15.0) + 42.0
                        kick = sin(2.0 * PI * kFreq * kt) * exp(-kt * 20.0) * 0.35
                    }

                    val combined = sampleVal + kick
                    buffer[i] = (max(-1.0, min(1.0, combined)) * 32767.0).toInt().toShort()
                }

                audioTrack.write(buffer, 0, numSamples)
                step++
                delay(if (isBeat) 260L else 380L)
            }
            audioTrack.stop()
            audioTrack.release()
        }
    }

    fun stop() {
        isPlaying = false
        playerJob?.cancel()
        playerJob = null
    }

    fun generateWavBytes(title: String, styles: String, seed: Long): ByteArray {
        val sampleRate = 22050
        val durationSec = 6
        val numSamples = sampleRate * durationSec
        val pcmBuffer = ShortArray(numSamples)
        val f = intArrayOf(261, 329, 392, 493)

        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val freq = f[((seed + (t * 3).toInt()) % f.size).toInt()].toDouble()
            val env = exp(-((t * 3.0) % 1.0) * 3.5)
            val sample = sin(2.0 * PI * freq * t) * env * 0.25
            pcmBuffer[i] = (max(-1.0, min(1.0, sample)) * 32767.0).toInt().toShort()
        }

        val byteData = ByteArray(44 + numSamples * 2)
        val view = java.nio.ByteBuffer.wrap(byteData).order(java.nio.ByteOrder.LITTLE_ENDIAN)

        // RIFF header
        view.put('R'.code.toByte())
        view.put('I'.code.toByte())
        view.put('F'.code.toByte())
        view.put('F'.code.toByte())
        view.putInt(36 + numSamples * 2)
        view.put('W'.code.toByte())
        view.put('A'.code.toByte())
        view.put('V'.code.toByte())
        view.put('E'.code.toByte())

        // fmt chunk
        view.put('f'.code.toByte())
        view.put('m'.code.toByte())
        view.put('t'.code.toByte())
        view.put(' '.code.toByte())
        view.putInt(16) // SubChunk1Size (16 for PCM)
        view.putShort(1) // AudioFormat (1 for PCM)
        view.putShort(1) // NumChannels (Mono)
        view.putInt(sampleRate) // SampleRate
        view.putInt(sampleRate * 2) // ByteRate
        view.putShort(2) // BlockAlign
        view.putShort(16) // BitsPerSample

        // data chunk
        view.put('d'.code.toByte())
        view.put('a'.code.toByte())
        view.put('t'.code.toByte())
        view.put('a'.code.toByte())
        view.putInt(numSamples * 2)

        for (s in pcmBuffer) {
            view.putShort(s)
        }

        return byteData
    }
}
