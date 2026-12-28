package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Synthesizes soft, subtle, indie-game chime effects completely offline with zero permissions.
 */
class SoundManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    @Volatile
    var enabled: Boolean = true

    fun playTap() {
        if (!enabled) return
        playNotes(listOf(Note(freqHz = 520.0, durationMs = 55, gain = 0.12f)))
    }

    fun playMemoryTile(index: Int) {
        if (!enabled) return
        val scale = doubleArrayOf(392.0, 440.0, 523.25, 587.33, 659.25, 783.99)
        val freq = scale[index.coerceIn(0, scale.lastIndex)]
        playNotes(listOf(Note(freqHz = freq, durationMs = 170, gain = 0.22f)))
    }

    fun playCorrect() {
        if (!enabled) return
        playNotes(
            listOf(
                Note(freqHz = 523.25, durationMs = 100, gain = 0.22f),
                Note(freqHz = 659.25, durationMs = 120, gain = 0.22f, delayMs = 70),
                Note(freqHz = 783.99, durationMs = 200, gain = 0.24f, delayMs = 140)
            )
        )
    }

    fun playWrong() {
        if (!enabled) return
        playNotes(
            listOf(
                Note(freqHz = 280.0, durationMs = 130, gain = 0.20f),
                Note(freqHz = 220.0, durationMs = 180, gain = 0.18f, delayMs = 90)
            )
        )
    }

    fun playRuleShift() {
        if (!enabled) return
        playNotes(
            listOf(
                Note(freqHz = 440.0, durationMs = 110, gain = 0.18f),
                Note(freqHz = 554.37, durationMs = 110, gain = 0.18f, delayMs = 75),
                Note(freqHz = 880.0, durationMs = 240, gain = 0.22f, delayMs = 150)
            )
        )
    }

    fun playLevelComplete() {
        if (!enabled) return
        playNotes(
            listOf(
                Note(freqHz = 523.25, durationMs = 120, gain = 0.22f),
                Note(freqHz = 659.25, durationMs = 120, gain = 0.22f, delayMs = 90),
                Note(freqHz = 783.99, durationMs = 140, gain = 0.22f, delayMs = 180),
                Note(freqHz = 1046.50, durationMs = 340, gain = 0.26f, delayMs = 270)
            )
        )
    }

    private data class Note(
        val freqHz: Double,
        val durationMs: Int,
        val gain: Float,
        val delayMs: Int = 0
    )

    private fun playNotes(notes: List<Note>) {
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val totalDurationMs = notes.maxOfOrNull { it.delayMs + it.durationMs } ?: 0
                if (totalDurationMs <= 0) return@launch
                val totalSamples = (sampleRate * totalDurationMs) / 1000
                val mix = FloatArray(totalSamples)

                for (note in notes) {
                    val startSample = (sampleRate * note.delayMs) / 1000
                    val count = (sampleRate * note.durationMs) / 1000
                    for (i in 0 until count) {
                        val idx = startSample + i
                        if (idx >= totalSamples) break
                        val t = i.toDouble() / sampleRate
                        val norm = i.toDouble() / count
                        val attack = (norm * 18.0).coerceAtMost(1.0)
                        val decay = exp(-3.6 * norm)
                        val wave = sin(2.0 * PI * note.freqHz * t) +
                            0.25 * sin(4.0 * PI * note.freqHz * t)
                        mix[idx] += (wave * attack * decay * note.gain).toFloat()
                    }
                }

                val pcm = ShortArray(totalSamples) { i ->
                    (mix[i].coerceIn(-0.95f, 0.95f) * Short.MAX_VALUE).toInt().toShort()
                }

                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(pcm.size * 2)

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
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                Thread.sleep((totalDurationMs + 80).toLong())
                track.stop()
                track.release()
            }
        }
    }
}
