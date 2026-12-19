package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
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

class MusicPlayer(private val context: Context) {
    private var playerJob: Job? = null
    private var isPlaying = false

    fun playSong(title: String, lyrics: String, styles: String, seed: Long) {
        stop()
        isPlaying = true

        val isSad = styles.contains("sad", true) || styles.contains("piano", true) || styles.contains("minor", true)
        val isBeat = styles.contains("dj", true) || styles.contains("beat", true) || styles.contains("remix", true) || styles.contains("pop", true)

        val sampleRate = 22050
        // Professional chord frequencies (Hz) for C major / A minor professional progressions
        val chordRoot = if (isSad) 220.0 else 261.63 // A3 or C4
        val chordFrequencies = if (isSad) {
            doubleArrayOf(220.0, 261.63, 329.63, 349.23) // Am, C, E, F
        } else {
            doubleArrayOf(261.63, 329.63, 392.00, 440.00) // C, E, G, A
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
                .setBufferSizeInBytes(sampleRate * 4)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            try {
                audioTrack.play()
                var beatStep = 0

                while (isActive && isPlaying) {
                    val bpm = if (isBeat) 120.0 else 96.0
                    val beatIntervalMs = (60000.0 / bpm).toLong()
                    val numSamples = (sampleRate * (60.0 / bpm)).toInt()
                    val buffer = ShortArray(numSamples)

                    val chordFreq = chordFrequencies[((seed + (beatStep / 4)) % chordFrequencies.size).toInt()]
                    val melodyNote = chordFreq * (1.0 + (((seed + beatStep) % 5) * 0.12))

                    for (i in 0 until numSamples) {
                        val t = i.toDouble() / sampleRate
                        
                        // 1. Warm Synth Lead
                        val leadEnv = exp(-(t * 4.0))
                        val lead = sin(2.0 * PI * melodyNote * t) * leadEnv * 0.18

                        // 2. Chord Pad Harmony
                        val pad = (sin(2.0 * PI * chordFreq * t) + sin(2.0 * PI * (chordFreq * 1.5) * t)) * 0.08

                        // 3. Professional Bassline
                        val bassFreq = chordFreq / 2.0
                        val bassEnv = exp(-(t * 8.0))
                        val bass = sin(2.0 * PI * bassFreq * t) * bassEnv * 0.22

                        // 4. Professional Drum Beats (Kick & Snare)
                        var drum = 0.0
                        val subBeat = beatStep % 4
                        if (subBeat == 0 && i < sampleRate * 0.12) { // Kick on beat 1
                            val kt = i.toDouble() / sampleRate
                            val kFreq = 140.0 * exp(-kt * 25.0) + 45.0
                            drum += sin(2.0 * PI * kFreq * kt) * exp(-kt * 18.0) * 0.35
                        } else if (subBeat == 2 && i < sampleRate * 0.1) { // Snare on beat 3
                            val st = i.toDouble() / sampleRate
                            val noise = (Math.random() * 2.0 - 1.0) * exp(-st * 30.0) * 0.2
                            drum += noise
                        }

                        val mixed = lead + pad + bass + drum
                        buffer[i] = (max(-1.0, min(1.0, mixed)) * 32767.0).toInt().toShort()
                    }

                    audioTrack.write(buffer, 0, numSamples)
                    beatStep++
                    delay(beatIntervalMs / 2)
                }
            } catch (e: Exception) {
                Log.e("MusicPlayer", "Audio track error", e)
            } finally {
                try {
                    audioTrack.stop()
                    audioTrack.release()
                } catch (_: Exception) {}
            }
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
        val chordFreq = 261.63

        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val sample = sin(2.0 * PI * chordFreq * t) * exp(-(t * 2.0)) * 0.25
            pcmBuffer[i] = (max(-1.0, min(1.0, sample)) * 32767.0).toInt().toShort()
        }

        val byteData = ByteArray(44 + numSamples * 2)
        val view = java.nio.ByteBuffer.wrap(byteData).order(java.nio.ByteOrder.LITTLE_ENDIAN)

        view.put('R'.code.toByte())
        view.put('I'.code.toByte())
        view.put('F'.code.toByte())
        view.put('F'.code.toByte())
        view.putInt(36 + numSamples * 2)
        view.put('W'.code.toByte())
        view.put('A'.code.toByte())
        view.put('V'.code.toByte())
        view.put('E'.code.toByte())

        view.put('f'.code.toByte())
        view.put('m'.code.toByte())
        view.put('t'.code.toByte())
        view.put(' '.code.toByte())
        view.putInt(16)
        view.putShort(1)
        view.putShort(1)
        view.putInt(sampleRate)
        view.putInt(sampleRate * 2)
        view.putShort(2)
        view.putShort(16)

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
