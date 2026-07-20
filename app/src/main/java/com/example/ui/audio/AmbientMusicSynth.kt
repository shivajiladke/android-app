package com.example.ui.audio

import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.sin

class AmbientMusicSynth {
    private val TAG = "AmbientMusicSynth"
    private var audioTrack: AudioTrack? = null
    private var synthJob: Job? = null
    private val sampleRate = 22050
    private var isPlaying = false
    private var frequency1 = 130.81f // C3
    private var frequency2 = 164.81f // E3
    private var frequency3 = 196.00f // G3
    private var volume = 0.15f

    /**
     * Set the mood of the synthesizer
     */
    fun setMood(mood: String) {
        when (mood.lowercase()) {
            "energetic", "promotional" -> {
                frequency1 = 146.83f // D3
                frequency2 = 185.00f // F#3
                frequency3 = 220.00f // A3
                volume = 0.22f
            }
            "suspenseful", "documentary" -> {
                frequency1 = 110.00f // A2
                frequency2 = 130.81f // C3
                frequency3 = 155.56f // D#3
                volume = 0.12f
            }
            "cinematic", "epic" -> {
                frequency1 = 110.00f // A2
                frequency2 = 164.81f // E3
                frequency3 = 220.00f // A3
                volume = 0.20f
            }
            else -> { // Calm / Ambient
                frequency1 = 130.81f // C3
                frequency2 = 164.81f // E3
                frequency3 = 196.00f // G3
                volume = 0.15f
            }
        }
        Log.d(TAG, "Mood updated: $mood -> Freqs ($frequency1, $frequency2, $frequency3)")
    }

    /**
     * Start the real-time background audio synthesis thread.
     */
    fun start() {
        if (isPlaying) return
        isPlaying = true

        val bufferSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )

        try {
            audioTrack = AudioTrack(
                AudioManager.STREAM_MUSIC,
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufferSize,
                AudioTrack.MODE_STREAM
            )

            audioTrack?.play()

            synthJob = CoroutineScope(Dispatchers.Default).launch {
                val buffer = ShortArray(bufferSize)
                var phase1 = 0.0
                var phase2 = 0.0
                var phase3 = 0.0

                while (isPlaying) {
                    for (i in buffer.indices) {
                        // Generate overlapping sine waves for a rich chord pad
                        val val1 = sin(phase1)
                        val val2 = sin(phase2)
                        val val3 = sin(phase3)

                        // Mix waves and scale to 16-bit PCM range
                        val mixed = ((val1 + val2 * 0.7 + val3 * 0.5) / 2.2) * Short.MAX_VALUE * volume
                        buffer[i] = mixed.toInt().toShort()

                        // Advance phases
                        phase1 += 2 * Math.PI * frequency1 / sampleRate
                        phase2 += 2 * Math.PI * frequency2 / sampleRate
                        phase3 += 2 * Math.PI * frequency3 / sampleRate

                        // Prevent numeric overflow by keeping phases within bounds
                        if (phase1 > 2 * Math.PI) phase1 -= 2 * Math.PI
                        if (phase2 > 2 * Math.PI) phase2 -= 2 * Math.PI
                        if (phase3 > 2 * Math.PI) phase3 -= 2 * Math.PI
                    }

                    // Write samples to audio track
                    audioTrack?.write(buffer, 0, buffer.size)
                }
            }
            Log.d(TAG, "Procedural background audio synth started.")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start AudioTrack synthesizer", e)
        }
    }

    fun stop() {
        isPlaying = false
        synthJob?.cancel()
        synthJob = null
        try {
            audioTrack?.stop()
            audioTrack?.release()
        } catch (e: Exception) {
            // Silently close
        }
        audioTrack = null
        Log.d(TAG, "Procedural background audio synth stopped.")
    }
}
