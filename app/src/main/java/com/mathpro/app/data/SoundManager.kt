package com.mathpro.app.data

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.sin

/**
 * 100% offline procedural sound effects synthesizer using Android AudioTrack.
 * Produces warm, gentle, kid-friendly chimes without needing any audio asset files.
 */
class SoundManager(private var isMutedProvider: () -> Boolean) {

    fun playTap() {
        if (isMutedProvider()) return
        playNotes(listOf(520.0 to 35))
    }

    fun playCorrect() {
        if (isMutedProvider()) return
        playNotes(listOf(523.25 to 85, 659.25 to 85, 783.99 to 140))
    }

    fun playWrong() {
        if (isMutedProvider()) return
        playNotes(listOf(310.0 to 120, 260.0 to 160))
    }

    fun playCelebration() {
        if (isMutedProvider()) return
        playNotes(
            listOf(
                523.25 to 90,
                659.25 to 90,
                783.99 to 90,
                1046.50 to 220
            )
        )
    }

    private fun playNotes(notes: List<Pair<Double, Int>>) {
        thread(isDaemon = true) {
            try {
                val sampleRate = 22050
                val totalSamples = notes.sumOf { (sampleRate * it.second) / 1000 }
                if (totalSamples <= 0) return@thread
                val pcm = ShortArray(totalSamples)
                var offset = 0
                for ((freq, durationMs) in notes) {
                    val count = (sampleRate * durationMs) / 1000
                    for (i in 0 until count) {
                        val env = when {
                            i < count * 0.1 -> i / (count * 0.1)
                            i > count * 0.75 -> (count - i) / (count * 0.25)
                            else -> 1.0
                        }
                        val sample = sin(2.0 * PI * freq * i / sampleRate) * env * 0.35
                        if (offset + i < pcm.size) {
                            pcm[offset + i] = (sample * Short.MAX_VALUE).toInt().toShort()
                        }
                    }
                    offset += count
                }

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
                val totalMs = notes.sumOf { it.second }.toLong() + 60L
                Thread.sleep(totalMs)
                track.stop()
                track.release()
            } catch (_: Throwable) {
                // Gracefully ignore audio errors on devices/emulators without audio output
            }
        }
    }
}
