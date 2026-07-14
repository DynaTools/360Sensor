package com.dynatools.sensor360.data

import android.Manifest
import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.annotation.RequiresPermission
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.isActive
import kotlin.math.log10
import kotlin.math.sqrt

/**
 * Turns raw PCM amplitude from [AudioRecord] into a sound-pressure level in dB.
 *
 * There is no ready-made "noise sensor" on Android — we read 16-bit PCM samples,
 * compute the RMS of each buffer and convert to a decibel value relative to full
 * scale (dBFS). The result is a relative meter, not a calibrated SPL meter, but it
 * tracks loudness faithfully for instrumentation purposes.
 */
class AudioNoiseMeter {

    private val sampleRate = 44_100
    private val channelConfig = AudioFormat.CHANNEL_IN_MONO
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT

    @SuppressLint("MissingPermission")
    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    fun levels(): Flow<Double> = callbackFlow {
        val minBuffer = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)
        val bufferSize = if (minBuffer > 0) minBuffer else sampleRate * 2

        val recorder = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            channelConfig,
            audioFormat,
            bufferSize,
        )

        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            close(IllegalStateException("AudioRecord não inicializou"))
            return@callbackFlow
        }

        val buffer = ShortArray(bufferSize)
        recorder.startRecording()

        val worker = Thread {
            while (isActive && !Thread.currentThread().isInterrupted) {
                val read = recorder.read(buffer, 0, buffer.size)
                if (read > 0) {
                    trySend(rmsToDb(buffer, read))
                }
            }
        }.apply { start() }

        awaitClose {
            worker.interrupt()
            try {
                recorder.stop()
            } catch (_: IllegalStateException) {
                // already stopped
            }
            recorder.release()
        }
    }

    /** RMS of the buffer converted to dBFS. Full-scale 16-bit = 32767. */
    private fun rmsToDb(buffer: ShortArray, length: Int): Double {
        var sumSquares = 0.0
        for (i in 0 until length) {
            val sample = buffer[i].toDouble()
            sumSquares += sample * sample
        }
        val rms = sqrt(sumSquares / length)
        if (rms <= 0.0) return -160.0
        return 20.0 * log10(rms / 32767.0)
    }
}
